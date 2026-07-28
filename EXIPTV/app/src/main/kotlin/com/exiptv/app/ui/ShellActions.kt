package com.exiptv.app.ui

import com.exiptv.core.model.UiModeOverride

data class ShellActions(
    val onOverride: (UiModeOverride) -> Unit,
    val onRefresh: () -> Unit,
)
