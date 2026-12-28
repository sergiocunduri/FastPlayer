package com.sergiocunduri.fastplayer.core.ui.theme

import com.sergiocunduri.fastplayer.core.ui.design.AppSpacing
import com.sergiocunduri.fastplayer.core.ui.design.LocalAppSpacing

typealias Spacing = AppSpacing

val LocalSpacing = LocalAppSpacing

fun defaultSpacing(): Spacing = AppSpacing()
