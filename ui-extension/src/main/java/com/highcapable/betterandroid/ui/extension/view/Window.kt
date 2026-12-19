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
 * This file is created by fankes on 2023/10/26.
 */
@file:Suppress("unused")
@file:JvmName("WindowUtils")

package com.highcapable.betterandroid.ui.extension.view

import android.view.Window
import android.view.WindowManager

/**
 * Updates window's attributes.
 * @receiver the current window.
 * @param body the [WindowManager.LayoutParams] builder body.
 */
inline fun Window.updateLayoutParams(body: WindowManager.LayoutParams.() -> Unit) {
    val params = attributes

    body(params)
    attributes = params
}

/**
 * Updates the [WindowManager.LayoutParams.screenBrightness].
 * @receiver the current window.
 * @param progress the brightness, must between 0..100.
 */
fun Window.updateScreenBrightness(progress: Int) = updateLayoutParams { screenBrightness = progress.coerceIn(0, 100) / 100f }

/**
 * Updates the [WindowManager.LayoutParams.screenBrightness].
 * @receiver the current window.
 * @param progress the brightness, must between 0f and 1f.
 */
fun Window.updateScreenBrightness(progress: Float) = updateLayoutParams { screenBrightness = progress.coerceIn(0f, 1f) }

/**
 * Clears the [WindowManager.LayoutParams.screenBrightness].
 *
 * Clears the set value and uses the system screen brightness.
 * @receiver the current window.
 */
fun Window.clearScreenBrightness() = updateLayoutParams { screenBrightness = -1f }