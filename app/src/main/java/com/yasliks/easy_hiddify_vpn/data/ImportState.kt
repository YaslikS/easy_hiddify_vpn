package com.yasliks.easy_hiddify_vpn.data

import com.yas.database.data.SubscriptionDTO

internal data class ImportState(
    val input: String = "",
    val kind: ImportKind = ImportKind.AUTO,
    val busy: Boolean = false,
    val canCancel: Boolean = false,
    val error: ImportError = ImportError.NONE,
    val subscription: SubscriptionDTO? = null,
    val preview: ImportPreview? = null,
)
