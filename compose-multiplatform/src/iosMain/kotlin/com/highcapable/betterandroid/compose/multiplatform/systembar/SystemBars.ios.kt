/*
 * Better Android - Create more useful tool extensions for Android.
 * Copyright (C) 2019 HighCapable
 * https://github.com/BetterAndroid/BetterAndroid
 *
 * Apache License Version 2.0
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * This file is created by fankes on 2023/12/5.
 */
@file:Suppress("unused")

package com.highcapable.betterandroid.compose.multiplatform.systembar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.uikit.LocalUIViewController
import com.highcapable.betterandroid.compose.extension.ui.toComposeColor
import com.highcapable.betterandroid.compose.extension.ui.toUIColor
import com.highcapable.betterandroid.compose.multiplatform.platform.systembar.SystemBarsController
import com.highcapable.betterandroid.compose.multiplatform.platform.systembar.style.SystemBarStyle
import com.highcapable.betterandroid.compose.multiplatform.platform.systembar.type.SystemBarBehavior
import com.highcapable.betterandroid.compose.multiplatform.platform.systembar.type.SystemBars
import com.highcapable.betterandroid.compose.multiplatform.platform.uiviewcontroller.AppComponentUIViewController
import platform.UIKit.UIViewController
import platform.UIKit.childViewControllers

/**
 * Native system bars controller for each platform.
 */
actual typealias NativeSystemBarsController = SystemBarsController

/**
 * Platform system bars controller.
 *
 * Supports Android and iOS.
 *
 * This is a controller with the ability to globally manage system bars of each platform.
 * @param actual the native controller.
 */
@Stable
actual class PlatformSystemBarsController internal actual constructor(internal actual val actual: NativeSystemBarsController?) {

    /**
     * Gets or sets the behavior of system bars.
     *
     * The default behavior type is [PlatformSystemBarBehavior.Immersive].
     * @return [PlatformSystemBarBehavior]
     */
    actual var behavior: PlatformSystemBarBehavior
        get() = nativeController?.behavior?.toPlatformExpect() ?: DefaultPlatformSystemBarBehavior
        set(value) {
            nativeController?.behavior = value.toPlatformActual()
        }

    /**
     * Shows system bars.
     * @param type the system bars type.
     */
    actual fun show(type: PlatformSystemBars) {
        nativeController?.show(type.toPlatformActual())
    }

    /**
     * Hides system bars.
     * @param type the system bars type.
     */
    actual fun hide(type: PlatformSystemBars) {
        nativeController?.hide(type.toPlatformActual())
    }

    /**
     * Gets or sets the style of status bars.
     * @see PlatformSystemBarStyle
     * @see setStyle
     * @return [PlatformSystemBarStyle]
     */
    actual var statusBarStyle: PlatformSystemBarStyle
        get() = nativeController?.statusBarStyle?.toPlatformExpect() ?: DefaultPlatformSystemBarStyle
        set(value) {
            nativeController?.statusBarStyle = value.toPlatformActual()
        }

    /**
     * Gets or sets the style of navigation bars.
     *
     * - Note: The [PlatformSystemBarStyle.darkContent] will no-op for iOS.
     * @see PlatformSystemBarStyle
     * @see setStyle
     * @return [PlatformSystemBarStyle]
     */
    actual var navigationBarStyle: PlatformSystemBarStyle
        get() = nativeController?.homeIndicatorStyle?.toPlatformExpect() ?: DefaultPlatformSystemBarStyle
        set(value) {
            nativeController?.homeIndicatorStyle = value.toPlatformActual()
        }
}

/**
 * Creates and remembers a [PlatformSystemBarsController].
 *
 * Please visit the [compose-multiplatform](https://betterandroid.github.io/BetterAndroid/en/library/compose-multiplatform#system-bars-status-bars-navigation-bars-home-indicator-etc)
 * documentation for usage.
 * @return [PlatformSystemBarsController]
 */
@Composable
actual fun rememberSystemBarsController(): PlatformSystemBarsController {
    val controller = LocalUIViewController.current
    var systemBars by remember { mutableStateOf(DefaultPlatformSystemBarsController) }

    if (systemBars.actual == null) {
        val nativeSystemBars = controller.resolveSystemBarsController()

        SideEffect {
            // If the controller is not initialized, initialize it.
            if (nativeSystemBars?.isDestroyed == true) nativeSystemBars.init()
        }

        systemBars = PlatformSystemBarsController(nativeSystemBars)
    }

    return systemBars
}

/**
 * Resolves the [NativeSystemBarsController].
 *
 * If the [NativeSystemBarsController] is destroyed or null, this will return null.
 * @receiver [PlatformSystemBarsController]
 * @return [NativeSystemBarsController] or null.
 */
actual val PlatformSystemBarsController.nativeController get() = if (actual?.isDestroyed == false) actual else null

/**
 * Resolves the [SystemBarsController] from [UIViewController].
 * @receiver the current UI view controller.
 * @return [SystemBarsController] or null.
 */
private fun UIViewController.resolveSystemBarsController() = resolveAppComponentUIViewController()?.systemBars ?: run {
    val invalidMessage = "You need to use AppComponentUIViewController to use the system bars related functions of composables.\n" +
        "Please visit https://github.com/BetterAndroid/BetterAndroid for more help."
    println("BetterAndroid: $invalidMessage")

    null
}

/**
 * Resolves the [AppComponentUIViewController].
 * @receiver the current UI view controller.
 * @return [AppComponentUIViewController] or null.
 */
private fun UIViewController.resolveAppComponentUIViewController() =
    this as? AppComponentUIViewController?
        ?: this.parentViewController as? AppComponentUIViewController?
        ?: this.childViewControllers.firstOrNull() as? AppComponentUIViewController?

/**
 * Converts [PlatformSystemBars] to [SystemBars].
 * @receiver [PlatformSystemBars]
 * @return [SystemBars]
 */
private fun PlatformSystemBars.toPlatformActual() = when (this) {
    PlatformSystemBars.All -> SystemBars.ALL
    PlatformSystemBars.StatusBars -> SystemBars.STATUS_BARS
    PlatformSystemBars.NavigationBars -> SystemBars.HOME_INDICATOR
}

/**
 * Converts [PlatformSystemBars] to [SystemBarBehavior].
 * @receiver [PlatformSystemBarBehavior]
 * @return [SystemBarBehavior]
 */
private fun PlatformSystemBarBehavior.toPlatformActual() = when (this) {
    PlatformSystemBarBehavior.Default -> SystemBarBehavior.DEFAULT
    PlatformSystemBarBehavior.Immersive -> SystemBarBehavior.SCREEN_EDGES_DEFERRING_SYSTEM_GESTURES
}

/**
 * Converts [SystemBarBehavior] to [PlatformSystemBarBehavior].
 * @receiver [SystemBarBehavior]
 * @return [PlatformSystemBarBehavior]
 */
private fun SystemBarBehavior.toPlatformExpect() = when (this) {
    SystemBarBehavior.DEFAULT -> PlatformSystemBarBehavior.Default
    SystemBarBehavior.SCREEN_EDGES_DEFERRING_SYSTEM_GESTURES -> PlatformSystemBarBehavior.Immersive
}

/**
 * Converts [PlatformSystemBarStyle] to [SystemBarStyle].
 * @receiver [PlatformSystemBarStyle]
 * @return [SystemBarStyle]
 */
private fun PlatformSystemBarStyle.toPlatformActual() = SystemBarStyle(color.toUIColor(), darkContent)

/**
 * Converts [SystemBarStyle] to [PlatformSystemBarStyle].
 * @receiver [SystemBarStyle]
 * @return [PlatformSystemBarStyle]
 */
private fun SystemBarStyle.toPlatformExpect() = PlatformSystemBarStyle(color?.toComposeColor() ?: Color.Unspecified, darkContent)