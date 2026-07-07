package com.example.dailylife.util

import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/** Evaluate the current window size class. */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun rememberWindowSizeClass(): WindowSizeClass {
    val config = LocalConfiguration.current
    return remember(config) {
        WindowSizeClass.calculateFromSize(
            DpSize(config.screenWidthDp.dp, config.screenHeightDp.dp)
        )
    }
}

/** True when the width is Compact (phone portrait). */
@Composable
fun isCompactWidth(): Boolean =
    rememberWindowSizeClass().widthSizeClass == WindowWidthSizeClass.Compact

/** True when the width is Expanded (tablet landscape). */
@Composable
fun isExpandedWidth(): Boolean =
    rememberWindowSizeClass().widthSizeClass == WindowWidthSizeClass.Expanded

/** True when the width is Medium (phone landscape / small tablet). */
@Composable
fun isMediumWidth(): Boolean =
    rememberWindowSizeClass().widthSizeClass == WindowWidthSizeClass.Medium

/** True for any non-compact width (tablet / landscape / foldable unfolded). */
@Composable
fun isWideLayout(): Boolean =
    rememberWindowSizeClass().widthSizeClass != WindowWidthSizeClass.Compact

/** True when height is Compact (landscape phone). */
@Composable
fun isCompactHeight(): Boolean =
    rememberWindowSizeClass().heightSizeClass == WindowHeightSizeClass.Compact
