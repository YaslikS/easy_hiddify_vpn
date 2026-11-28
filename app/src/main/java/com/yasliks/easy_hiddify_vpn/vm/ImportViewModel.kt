package com.yasliks.easy_hiddify_vpn.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yas.database.repo.ServerRepo
import com.yasliks.easy_hiddify_vpn.data.ImportError
import com.yasliks.easy_hiddify_vpn.data.ImportKind
import com.yasliks.easy_hiddify_vpn.data.ImportState
import com.yasliks.easy_hiddify_vpn.utils.ImportParser
import com.yasliks.easy_hiddify_vpn.utils.SubscriptionDownload
import com.yasliks.hiddify_library_lib.EasyHiddify
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import java.net.SocketTimeoutException
import javax.inject.Inject

@HiltViewModel
class ImportViewModel @Inject constructor(
    private val servers: ServerRepo,
    private val hiddify: EasyHiddify,
) : ViewModel() {
    private val _state = MutableStateFlow<ImportState?>(null)
    private var operation: Job? = null
    internal val state = _state.asStateFlow()
    internal val subscriptions = servers.subscriptions()

    internal fun open(
        input: String = "",
        kind: ImportKind = ImportKind.AUTO,
    ) {
        if (_state.value?.busy != true) {
            _state.value = ImportState(
                input = input,
                kind = kind,
            )
        }
    }

    internal fun close() {
        if (_state.value?.busy != true) _state.value = null
    }

    internal fun preview() {
        val current = _state.value ?: return
        val isSubscription = current.kind == ImportKind.SUBSCRIPTION ||
            (current.kind == ImportKind.AUTO && current.input.trim().startsWith(prefix = "https://", ignoreCase = true))
        perform(canCancel = isSubscription) { draft ->
            val content = if (isSubscription) {
                SubscriptionDownload.fetch(source = SubscriptionDownload.parseUrl(input = draft.input))
            } else null
            val preview = withContext(context = Dispatchers.Default) {
                ImportParser.parse(input = content?.text ?: draft.input)
            }
            require(preview.servers.isNotEmpty())
            require(draft.kind != ImportKind.SERVER || (preview.servers.size == 1 && preview.skipped == 0))
            draft.copy(
                subscription = content?.subscription,
                preview = preview,
            )
        }
    }

    internal fun cancelPreview() {
        val current = _state.value ?: return
        if (!current.canCancel) return
        operation?.cancel()
        _state.value = current.copy(
            busy = false,
            canCancel = false,
        )
    }

    internal fun save() = perform { current ->
        servers.saveImport(
            items = requireNotNull(current.preview).servers,
            subscription = current.subscription,
        )
        null
    }

    internal fun deleteSubscription(url: String) = perform { current ->
        removeSubscription(url = url)
        current.copy(busy = false)
    }

    internal fun refreshSubscription(url: String) {
        if (_state.value?.busy == true) return
        open(
            input = url,
            kind = ImportKind.SUBSCRIPTION,
        )
        preview()
    }

    internal fun deleteSubscriptionFromMain(
        url: String,
        onError: () -> Unit,
    ) {
        viewModelScope.launch {
            try {
                removeSubscription(url = url)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                onError()
            }
        }
    }

    private suspend fun removeSubscription(url: String) {
        if (servers.getBySource(subscriptionUrl = url).any { it.id == hiddify.state.activeServerId.value }) {
            hiddify.stopVpn()
        }
        servers.deleteSubscription(url = url)
    }

    private fun perform(
        canCancel: Boolean = false,
        action: suspend (ImportState) -> ImportState?,
    ) {
        val current = _state.value ?: return
        if (current.busy) return
        val draft = current.copy(error = ImportError.NONE)
        _state.value = draft.copy(
            busy = true,
            canCancel = canCancel,
        )
        operation = viewModelScope.launch(start = CoroutineStart.LAZY) {
            try {
                val result = action(draft)
                ensureActive()
                _state.value = result
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: SocketTimeoutException) {
                ensureActive()
                _state.value = draft.copy(error = ImportError.TIMEOUT)
            } catch (_: Exception) {
                ensureActive()
                _state.value = draft.copy(error = ImportError.FAILED)
            } finally {
                if (operation == coroutineContext.job) operation = null
            }
        }
        operation?.start()
    }
}
