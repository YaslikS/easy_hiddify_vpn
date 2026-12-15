package com.yasliks.easy_hiddify_vpn.data.settings

import com.yasliks.business.routing.RoutingAction
import com.yasliks.business.routing.BuiltInRoutingRule
import com.yasliks.business.routing.RoutingRuleEntry
import com.yasliks.business.routing.RoutingRegion
import com.yasliks.business.routing.RoutingMatch
import com.yasliks.business.routing.RoutingRule
import com.yasliks.business.routing.RoutingRulesRepository
import com.yasliks.hiddify_library_lib.EasyHiddify
import com.yasliks.hiddify_library_lib.model.BuiltInRoutingRule as SdkBuiltInRoutingRule
import com.yasliks.hiddify_library_lib.model.RoutingRegion as SdkRoutingRegion
import com.yasliks.hiddify_library_lib.model.RoutingAction as SdkRoutingAction
import com.yasliks.hiddify_library_lib.model.RoutingMatch as SdkRoutingMatch
import com.yasliks.hiddify_library_lib.model.RoutingRule as SdkRoutingRule
import com.yasliks.hiddify_library_lib.utils.RoutingRuleValue
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

internal class SdkRoutingRulesRepository @Inject constructor(hiddify: EasyHiddify) : RoutingRulesRepository {
    private val settings = hiddify.settings
    override val region = settings.routingRegion.map { RoutingRegion.valueOf(it.name) }

    override fun setRegion(region: RoutingRegion) {
        settings.setRoutingRegion(region = SdkRoutingRegion.valueOf(region.name))
    }

    override val rules = merge(
        settings.routingRules,
        settings.routingOrder,
        settings.bypassLan,
        settings.enableAdBlock,
        settings.customDirectDomains,
        settings.directDomainsEnabled,
        settings.androidServices,
        settings.routingRegion,
        settings.bypassRegion,
    ).map {
        val custom = settings.routingRules.value.associateBy { it.id }
        val builtIn = SdkBuiltInRoutingRule.entries.associateBy { it.id }
        settings.orderedRoutingIds().mapNotNull { id ->
            when (builtIn[id]) {
                SdkBuiltInRoutingRule.AD_BLOCK -> RoutingRuleEntry.BuiltIn(
                    id = id,
                    kind = BuiltInRoutingRule.AD_BLOCK,
                    enabled = settings.enableAdBlock.value,
                )
                SdkBuiltInRoutingRule.BYPASS_LAN -> RoutingRuleEntry.BuiltIn(
                    id = id,
                    kind = BuiltInRoutingRule.BYPASS_LAN,
                    enabled = settings.bypassLan.value,
                )
                SdkBuiltInRoutingRule.ANDROID_SERVICES -> RoutingRuleEntry.BuiltIn(
                    id = id,
                    kind = BuiltInRoutingRule.ANDROID_SERVICES,
                    enabled = settings.androidServices.value,
                )
                SdkBuiltInRoutingRule.BYPASS_REGION -> if (settings.routingRegion.value == SdkRoutingRegion.NONE) {
                    null
                } else {
                    RoutingRuleEntry.BuiltIn(
                        id = id,
                        kind = BuiltInRoutingRule.BYPASS_REGION,
                        enabled = settings.bypassRegion.value,
                    )
                }
                SdkBuiltInRoutingRule.DIRECT_DOMAINS -> if (settings.customDirectDomains.value.isBlank()) {
                    null
                } else {
                    RoutingRuleEntry.BuiltIn(
                        id = id,
                        kind = BuiltInRoutingRule.DIRECT_DOMAINS,
                        enabled = settings.directDomainsEnabled.value,
                    )
                }
                null -> custom[id]?.let { RoutingRuleEntry.Custom(rule = it.toBusinessRule()) }
            }
        }.toImmutableList()
    }.distinctUntilChanged()

    override fun move(
        id: String,
        earlier: Boolean,
    ) = settings.moveRoutingRule(
        id = id,
        earlier = earlier,
    )

    override fun setBuiltInEnabled(
        rule: BuiltInRoutingRule,
        enabled: Boolean,
    ) {
        when (rule) {
            BuiltInRoutingRule.AD_BLOCK -> settings.setEnableAdBlock(enable = enabled)
            BuiltInRoutingRule.BYPASS_LAN -> settings.setBypassLan(bypass = enabled)
            BuiltInRoutingRule.DIRECT_DOMAINS -> settings.setDirectDomainsEnabled(enabled = enabled)
            BuiltInRoutingRule.ANDROID_SERVICES -> settings.setAndroidServices(enabled = enabled)
            BuiltInRoutingRule.BYPASS_REGION -> settings.setBypassRegion(enabled = enabled)
        }
    }

    override fun normalize(
        match: RoutingMatch,
        value: String,
    ): String? = RoutingRuleValue.normalize(
        match = SdkRoutingMatch.valueOf(match.name),
        input = value,
    )

    override fun update(transform: (List<RoutingRule>) -> List<RoutingRule>): Boolean =
        settings.updateRoutingRules { rules ->
            transform(rules.map { it.toBusinessRule() }).map {
                SdkRoutingRule(
                    id = it.id,
                    match = SdkRoutingMatch.valueOf(it.match.name),
                    value = it.value,
                    action = SdkRoutingAction.valueOf(it.action.name),
                    enabled = it.enabled,
                )
            }
        }

    private fun SdkRoutingRule.toBusinessRule() = RoutingRule(
        id = id,
        match = RoutingMatch.valueOf(match.name),
        value = value,
        action = RoutingAction.valueOf(action.name),
        enabled = enabled,
    )
}
