package com.yasliks.easy_hiddify_vpn.ui.screens.routing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yasliks.business.routing.RoutingRule
import com.yasliks.business.routing.RoutingRulesRepository
import com.yasliks.easy_hiddify_vpn.ui.screens.routing.model.RoutingRuleDraft
import com.yasliks.easy_hiddify_vpn.ui.screens.routing.model.RoutingRulesEvent
import com.yasliks.easy_hiddify_vpn.ui.screens.routing.model.RoutingRulesState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
internal class RoutingRulesViewModel @Inject constructor(
    private val repository: RoutingRulesRepository,
) : ViewModel() {
    private val draft = MutableStateFlow<RoutingRuleDraft?>(null)
    private val error = MutableStateFlow(false)

    val state = combine(repository.rules, draft, error, repository.region) { rules, editor, failed, region ->
        RoutingRulesState(
            rules = rules,
            draft = editor,
            error = failed,
            region = region,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = RoutingRulesState(),
    )

    fun onEvent(event: RoutingRulesEvent) {
        error.value = false
        when (event) {
            is RoutingRulesEvent.Edit -> draft.value = event.rule?.let {
                RoutingRuleDraft(
                    id = it.id,
                    match = it.match,
                    value = it.value,
                    action = it.action,
                )
            } ?: RoutingRuleDraft()
            is RoutingRulesEvent.ChangeDraft -> draft.value = event.draft
            is RoutingRulesEvent.Delete -> updateRules { rules -> rules.filterNot { it.id == event.id } }
            is RoutingRulesEvent.Move -> repository.move(
                id = event.id,
                earlier = event.earlier,
            )
            is RoutingRulesEvent.ToggleBuiltIn -> repository.setBuiltInEnabled(
                rule = event.rule,
                enabled = event.enabled,
            )
            is RoutingRulesEvent.SetRegion -> repository.setRegion(region = event.region)
            is RoutingRulesEvent.ToggleCustom -> updateRules { rules ->
                rules.map { if (it.id == event.id) it.copy(enabled = event.enabled) else it }
            }
            RoutingRulesEvent.Save -> save()
            RoutingRulesEvent.CloseEditor -> draft.value = null
        }
    }

    private fun save() {
        val current = draft.value ?: return
        val value = repository.normalize(
            match = current.match,
            value = current.value,
        )
        if (value == null) {
            error.value = true
            return
        }
        val rule = RoutingRule(
            id = current.id ?: UUID.randomUUID().toString(),
            match = current.match,
            value = value,
            action = current.action,
        )
        if (updateRules { rules ->
                if (current.id == null) {
                    rules + rule
                } else {
                    rules.map { if (it.id == current.id) rule.copy(enabled = it.enabled) else it }
                }
            }
        ) draft.value = null
    }

    private fun updateRules(transform: (List<RoutingRule>) -> List<RoutingRule>): Boolean {
        val saved = repository.update(transform = transform)
        error.value = !saved
        return saved
    }
}
