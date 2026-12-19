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
 * This file is created by fankes on 2023/12/8.
 */
@file:Suppress("unused")

package com.highcapable.betterandroid.compose.extension.ui

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.toArgb
import java.awt.Color as AwtColor

/**
 * Converts [Color] to an sRGB [AwtColor].
 *
 * - Note: [Color.Unspecified] is represented as transparent black.
 * @see Color.toArgb
 * @receiver the current color.
 * @return [AwtColor]
 */
@Stable
fun Color.toAwtColor() = AwtColor(if (isSpecified) toArgb() else 0, true)

/**
 * Converts [AwtColor] to [Color].
 * @receiver the current color.
 * @return [Color]
 */
@Stable
fun AwtColor.toComposeColor() = Color(
    red = red / 255f,
    green = green / 255f,
    blue = blue / 255f,
    alpha = alpha / 255f
)

// region Deprecated properties and functions for backward compatibility

/**
 * Converts [Color] to [AwtColor].
 *
 * - Use [toAwtColor] instead.
 */
@Deprecated(message = "Use toAwtColor instead.", replaceWith = ReplaceWith("toAwtColor()"))
@Stable
fun Color.toPlatformColor() = toAwtColor()

/**
 * Determines whether the current color is a bright tone.
 *
 * - Use [Color.isLight] instead.
 */
@Deprecated(message = "Use isLight instead.", replaceWith = ReplaceWith("toComposeColor().isLight"))
@Stable
val AwtColor.isBrightColor get() = toComposeColor().isLight

/**
 * Converts [AwtColor] to hex string.
 *
 * - Use [Color.toHexString] instead.
 */
@Deprecated(message = "Use toHexString instead.", replaceWith = ReplaceWith("toComposeColor().toHexString()"))
@Stable
fun AwtColor.toHexColor() = toComposeColor().toHexString()

/**
 * Mixes two colors.
 *
 * - Use [blendArgb] instead.
 */
@Deprecated(
    message = "Use blendArgb instead.",
    replaceWith = ReplaceWith("blendArgb(color1.toComposeColor(), color2.toComposeColor(), ratio).toAwtColor()")
)
@Stable
fun mixColorOf(color1: AwtColor, color2: AwtColor, ratio: Float = 0.5f) =
    blendArgb(color1.toComposeColor(), color2.toComposeColor(), ratio).toAwtColor()

// endregion