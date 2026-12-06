package com.yasliks.easy_hiddify_vpn.ui.screens.subscriptionimport.model

import com.yasliks.business.subscriptions.domain.ImportPreview
import com.yasliks.business.subscriptions.domain.ImportRequest

internal data class ImportState(
    val request: ImportRequest,
    val busy: Boolean = false,
    val canCancel: Boolean = false,
    val error: ImportError = ImportError.NONE,
    val preview: ImportPreview? = null,
)
