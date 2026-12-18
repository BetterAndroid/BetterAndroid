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
 * This file is created by fankes on 2023/12/4.
 */
@file:Suppress("unused")

package com.highcapable.betterandroid.compose.extension.ui

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.util.lerp

/**
 * Determine whether the current color is a light tone after conversion to sRGB.
 *
 * - Note: [Color.Unspecified] returns false. Alpha is ignored.
 * @see Color.luminance
 * @receiver the current color.
 * @return [Boolean]
 */
@Stable
val Color.isLight get() = isSpecified && convert(ColorSpaces.Srgb).luminance() > 0.5f

/**
 * Convert [Color] to an uppercase sRGB hex string.
 *
 * - Note: [Color.Unspecified] is represented as transparent black.
 * @see Color.toArgb
 * @receiver the current color.
 * @param includeAlpha whether to output `#AARRGGBB` instead of `#RRGGBB`, default is true.
 * @return [String]
 */
@Stable
fun Color.toHexString(includeAlpha: Boolean = true): String {
    val argb = if (isUnspecified) 0 else toArgb()
    val value = if (includeAlpha) argb else argb and 0x00FFFFFF

    return value.toHexString(HexFormat {
        upperCase = true
        number {
            prefix = "#"
            removeLeadingZeros = true
            minLength = if (includeAlpha) 8 else 6
        }
    })
}

/**
 * [Color] extension, if [Color] is not specified, return null.
 * @receiver the current color.
 * @return [Color] or null.
 */
@Stable
fun Color.takeOrNull() = if (isSpecified) this else null

/**
 * Blend between two ARGB colors using the given ratio.
 *
 * A blend ratio of 0.0f will result in [color1], 0.5f will give an even blend,
 * 1.0f will result in [color2].
 *
 * - Note: Colors are converted to 8-bit sRGB ARGB before blending. The result is in sRGB.
 *   The ratio is clamped to 0.0f–1.0f.
 * @see Color.toArgb
 * @param color1 the first ARGB color.
 * @param color2 the second ARGB color.
 * @param ratio the blend ratio of [color1] to [color2], default is 0.5f.
 * @return [Color] blended color.
 */
@Stable
fun blendArgb(color1: Color, color2: Color, ratio: Float = 0.5f): Color {
    val argb1 = color1.toArgb()
    val argb2 = color2.toArgb()
    val fraction = ratio.coerceIn(0f, 1f)

    fun channel(shift: Int) = lerp(
        ((argb1 ushr shift) and 0xff).toFloat(),
        ((argb2 ushr shift) and 0xff).toFloat(),
        fraction
    ).toInt()

    return Color(red = channel(16), green = channel(8), blue = channel(0), alpha = channel(24))
}

// region Deprecated properties and functions for backward compatibility

/**
 * Determine whether the current color is a bright tone.
 *
 * - Use [isLight] instead.
 */
@Deprecated(message = "Use isLight instead.", replaceWith = ReplaceWith("isLight"))
@Stable
val Color.isBrightColor get() = isLight

/**
 * Convert [Color] to hex string.
 *
 * - Use [toHexString] instead.
 */
@Deprecated(message = "Use toHexString instead.", replaceWith = ReplaceWith("toHexString()"))
@Stable
fun Color.toHexColor() = toHexString()

/**
 * Mix two colors.
 *
 * - Use [blendArgb] instead.
 */
@Deprecated(message = "Use blendArgb instead.", replaceWith = ReplaceWith("blendArgb(color1, color2, ratio)"))
@Stable
fun mixColorOf(color1: Color, color2: Color, ratio: Float = 0.5f) = blendArgb(color1, color2, ratio)

/**
 * [Color] extension, if [Color] is not specified, return null.
 *
 * - Use [takeOrNull] instead.
 */
@Deprecated(message = "Use takeOrNull instead.", replaceWith = ReplaceWith("takeOrNull()"))
@Stable
fun Color.orNull() = takeOrNull()

// endregion