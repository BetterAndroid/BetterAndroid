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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import java.awt.Color as AwtColor

/**
 * Convert [Color] to an sRGB [AwtColor].
 *
 * - Note: [Color.Unspecified] is represented as transparent black.
 * @see Color.toArgb
 * @receiver the current color.
 * @return [AwtColor]
 */
@Stable
fun Color.toAwtColor() = AwtColor(if (isSpecified) toArgb() else 0, true)

/**
 * Convert [AwtColor] to [Color].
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

/**
 * Determine whether the current color is a light tone in sRGB.
 * @receiver the current color.
 * @return [Boolean]
 */
@Stable
val AwtColor.isLight get() = toComposeColor().isLight

/**
 * Convert [AwtColor] to an uppercase sRGB hex string.
 * @receiver the current color.
 * @param includeAlpha whether to output `#AARRGGBB` instead of `#RRGGBB`, default is true.
 * @return [String]
 */
@Stable
fun AwtColor.toHexString(includeAlpha: Boolean = true) = toComposeColor().toHexString(includeAlpha)

/**
 * Composites [this] color on top of [background] using the Porter-Duff 'source over' mode.
 * @see Color.compositeOver
 * @receiver the foreground color.
 * @param background the background color.
 * @return [AwtColor]
 */
@Stable
fun AwtColor.compositeOver(background: AwtColor) = toComposeColor().compositeOver(background.toComposeColor()).toAwtColor()

/**
 * Returns the relative luminance of this color.
 * @see Color.luminance
 * @receiver the current color.
 * @return [Float]
 */
@Stable
fun AwtColor.luminance() = toComposeColor().luminance()

/**
 * Return the contrast ratio between the current color and [background].
 * @see Color.calculateContrast
 * @receiver the foreground color.
 * @param background the opaque background color.
 * @return [Float] contrast ratio.
 * @throws IllegalArgumentException if [background] is not opaque.
 */
@Stable
fun AwtColor.calculateContrast(background: AwtColor) = toComposeColor().calculateContrast(background.toComposeColor())

/**
 * Return the minimum alpha needed to reach [minContrastRatio] against [background].
 * @see Color.minimumAlpha
 * @receiver the foreground color.
 * @param background the opaque background color.
 * @param minContrastRatio the minimum contrast ratio.
 * @return [Float] alpha from 0 to 1, or -1f if the contrast ratio cannot be reached.
 * @throws IllegalArgumentException if [background] is not opaque.
 */
@Stable
fun AwtColor.minimumAlpha(background: AwtColor, minContrastRatio: Float) =
    toComposeColor().minimumAlpha(background.toComposeColor(), minContrastRatio)

/**
 * Extract HSL components from the current color.
 * @see Color.toHsl
 * @receiver the current color.
 * @return [FloatArray] containing hue, saturation and lightness, in order.
 */
@Stable
fun AwtColor.toHsl() = toComposeColor().toHsl()

/**
 * Extract HSV components from the current color.
 * @see Color.toHsv
 * @receiver the current color.
 * @return [FloatArray] containing hue, saturation and value, in order.
 */
@Stable
fun AwtColor.toHsv() = toComposeColor().toHsv()

/**
 * Linear interpolate between two colors.
 * @see lerp
 * @param start the starting color.
 * @param stop the ending color.
 * @param fraction the interpolation fraction.
 * @return [AwtColor]
 */
@Stable
fun lerp(start: AwtColor, stop: AwtColor, fraction: Float) = lerp(start.toComposeColor(), stop.toComposeColor(), fraction).toAwtColor()

/**
 * Blend between two ARGB colors using the given ratio.
 *
 * A blend ratio of 0.0f will result in [color1], 0.5f will give an even blend,
 * 1.0f will result in [color2].
 *
 * - Note: Colors are converted to 8-bit sRGB ARGB before blending. The result is in sRGB.
 *   The ratio is clamped to 0.0f–1.0f.
 * @see blendArgb
 * @param color1 the first ARGB color.
 * @param color2 the second ARGB color.
 * @param ratio the blend ratio of [color1] to [color2], default is 0.5f.
 * @return [AwtColor] blended color.
 */
@Stable
fun blendArgb(color1: AwtColor, color2: AwtColor, ratio: Float = 0.5f) =
    blendArgb(color1.toComposeColor(), color2.toComposeColor(), ratio).toAwtColor()

// region Deprecated properties and functions for backward compatibility

/**
 * Convert [Color] to [AwtColor].
 *
 * - Use [toAwtColor] instead.
 */
@Deprecated(message = "Use toAwtColor instead.", replaceWith = ReplaceWith("toAwtColor()"))
@Stable
fun Color.toPlatformColor() = toAwtColor()

/**
 * Determine whether the current color is a bright tone.
 *
 * - Use [isLight] instead.
 */
@Deprecated(message = "Use isLight instead.", replaceWith = ReplaceWith("isLight"))
@Stable
val AwtColor.isBrightColor get() = isLight

/**
 * Convert [AwtColor] to hex string.
 *
 * - Use [toHexString] instead.
 */
@Deprecated(message = "Use toHexString instead.", replaceWith = ReplaceWith("toHexString()"))
@Stable
fun AwtColor.toHexColor() = toHexString()

/**
 * Mix two colors.
 *
 * - Use [blendArgb] instead.
 */
@Deprecated(message = "Use blendArgb instead.", replaceWith = ReplaceWith("blendArgb(color1, color2, ratio)"))
@Stable
fun mixColorOf(color1: AwtColor, color2: AwtColor, ratio: Float = 0.5f) = blendArgb(color1, color2, ratio)

// endregion