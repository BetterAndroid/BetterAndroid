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
 * This file is created by fankes on 2023/12/7.
 */
@file:Suppress("unused")

package com.highcapable.betterandroid.compose.extension.ui

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.isSpecified
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.CoreGraphics.CGFloatVar
import platform.UIKit.UIColor

/**
 * Converts [Color] to an sRGB [UIColor].
 *
 * - Note: [Color.Unspecified] is represented as transparent black.
 * @see Color.convert
 * @receiver the current color.
 * @return [UIColor]
 */
@Stable
fun Color.toUIColor() = if (isSpecified) convert(ColorSpaces.Srgb).run {
    UIColor(
        red = red.toDouble(),
        green = green.toDouble(),
        blue = blue.toDouble(),
        alpha = alpha.toDouble()
    )
} else DefaultPlatformColor

/**
 * Converts [UIColor] to [Color].
 *
 * - Note: If [UIColor.getRed] returns false, [Color.Unspecified] will be returned.
 * @see UIColor.getRed
 * @receiver the current color.
 * @return [Color]
 */
@Stable
fun UIColor.toComposeColor() = memScoped {
    val red = alloc<CGFloatVar>()
    val green = alloc<CGFloatVar>()
    val blue = alloc<CGFloatVar>()
    val alpha = alloc<CGFloatVar>()

    if (getRed(red.ptr, green.ptr, blue.ptr, alpha.ptr)) Color(
        red = red.value.toFloat(),
        green = green.value.toFloat(),
        blue = blue.value.toFloat(),
        alpha = alpha.value.toFloat()
    ) else Color.Unspecified
}

/** Default platform color. */
private val DefaultPlatformColor = UIColor(red = 0.0, green = 0.0, blue = 0.0, alpha = 0.0)

// region Deprecated properties and functions for backward compatibility

/**
 * Converts [Color] to [UIColor].
 *
 * - Use [toUIColor] instead.
 */
@Deprecated(message = "Use toUIColor instead.", replaceWith = ReplaceWith("toUIColor()"))
@Stable
fun Color.toPlatformColor() = toUIColor()

/**
 * Determines whether the current color is a bright tone.
 *
 * - Use [Color.isLight] instead.
 */
@Deprecated(message = "Use isLight instead.", replaceWith = ReplaceWith("toComposeColor().isLight"))
@Stable
val UIColor.isBrightColor get() = toComposeColor().isLight

/**
 * Converts [UIColor] to hex string.
 *
 * - Use [Color.toHexString] instead.
 */
@Deprecated(message = "Use toHexString instead.", replaceWith = ReplaceWith("toComposeColor().toHexString()"))
@Stable
fun UIColor.toHexColor() = toComposeColor().toHexString()

/**
 * Mixes two colors.
 *
 * - Use [blendArgb] instead.
 */
@Deprecated(
    message = "Use blendArgb instead.",
    replaceWith = ReplaceWith("blendArgb(color1.toComposeColor(), color2.toComposeColor(), ratio).toUIColor()")
)
@Stable
fun mixColorOf(color1: UIColor, color2: UIColor, ratio: Float = 0.5f) =
    blendArgb(color1.toComposeColor(), color2.toComposeColor(), ratio).toUIColor()

// endregion