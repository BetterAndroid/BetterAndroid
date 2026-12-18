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
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.CoreGraphics.CGFloatVar
import platform.UIKit.UIColor

/**
 * Convert [Color] to an sRGB [UIColor].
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
 * Convert [UIColor] to [Color].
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

/**
 * Determine whether the current color is a light tone in sRGB.
 *
 * - Note: If [UIColor.getRed] returns false, false will be returned.
 * @receiver the current color.
 * @return [Boolean]
 */
@Stable
val UIColor.isLight get() = toComposeColor().isLight

/**
 * Convert [UIColor] to an uppercase sRGB hex string.
 *
 * - Note: If [UIColor.getRed] returns false, the hex string of transparent black will be returned.
 * @receiver the current color.
 * @param includeAlpha whether to output `#AARRGGBB` instead of `#RRGGBB`, default is true.
 * @return [String]
 */
@Stable
fun UIColor.toHexString(includeAlpha: Boolean = true) = toComposeColor().toHexString(includeAlpha)

/**
 * Composites [this] color on top of [background] using the Porter-Duff 'source over' mode.
 * @see Color.compositeOver
 * @receiver the foreground color.
 * @param background the background color.
 * @return [UIColor]
 */
@Stable
fun UIColor.compositeOver(background: UIColor) = toComposeColor().compositeOver(background.toComposeColor()).toUIColor()

/**
 * Returns the relative luminance of this color.
 * @see Color.luminance
 * @receiver the current color.
 * @return [Float]
 */
@Stable
fun UIColor.luminance() = toComposeColor().luminance()

/**
 * Return the contrast ratio between the current color and [background].
 * @see Color.calculateContrast
 * @receiver the foreground color.
 * @param background the opaque background color.
 * @return [Float] contrast ratio.
 * @throws IllegalArgumentException if [background] is not opaque after conversion.
 */
@Stable
fun UIColor.calculateContrast(background: UIColor) = toComposeColor().calculateContrast(background.toComposeColor())

/**
 * Return the minimum alpha needed to reach [minContrastRatio] against [background].
 * @see Color.minimumAlpha
 * @receiver the foreground color.
 * @param background the opaque background color.
 * @param minContrastRatio the minimum contrast ratio.
 * @return [Float] alpha from 0 to 1, or -1f if the contrast ratio cannot be reached.
 * @throws IllegalArgumentException if [background] is not opaque after conversion.
 */
@Stable
fun UIColor.minimumAlpha(background: UIColor, minContrastRatio: Float) =
    toComposeColor().minimumAlpha(background.toComposeColor(), minContrastRatio)

/**
 * Extract HSL components from the current color.
 * @see Color.toHsl
 * @receiver the current color.
 * @return [FloatArray] containing hue, saturation and lightness, in order.
 * @throws IllegalArgumentException if [UIColor.getRed] returns false.
 */
@Stable
fun UIColor.toHsl() = toComposeColor().toHsl()

/**
 * Extract HSV components from the current color.
 * @see Color.toHsv
 * @receiver the current color.
 * @return [FloatArray] containing hue, saturation and value, in order.
 * @throws IllegalArgumentException if [UIColor.getRed] returns false.
 */
@Stable
fun UIColor.toHsv() = toComposeColor().toHsv()

/**
 * Linear interpolate between two colors.
 * @see lerp
 * @param start the starting color.
 * @param stop the ending color.
 * @param fraction the interpolation fraction.
 * @return [UIColor]
 */
@Stable
fun lerp(start: UIColor, stop: UIColor, fraction: Float) = lerp(start.toComposeColor(), stop.toComposeColor(), fraction).toUIColor()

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
 * @return [UIColor] blended color.
 */
@Stable
fun blendArgb(color1: UIColor, color2: UIColor, ratio: Float = 0.5f) =
    blendArgb(color1.toComposeColor(), color2.toComposeColor(), ratio).toUIColor()

/** Default platform color. */
private val DefaultPlatformColor = UIColor(red = 0.0, green = 0.0, blue = 0.0, alpha = 0.0)

// region Deprecated properties and functions for backward compatibility

/**
 * Convert [Color] to [UIColor].
 *
 * - Use [toUIColor] instead.
 */
@Deprecated(message = "Use toUIColor instead.", replaceWith = ReplaceWith("toUIColor()"))
@Stable
fun Color.toPlatformColor() = toUIColor()

/**
 * Determine whether the current color is a bright tone.
 *
 * - Use [isLight] instead.
 */
@Deprecated(message = "Use isLight instead.", replaceWith = ReplaceWith("isLight"))
@Stable
val UIColor.isBrightColor get() = isLight

/**
 * Convert [UIColor] to hex string.
 *
 * - Use [toHexString] instead.
 */
@Deprecated(message = "Use toHexString instead.", replaceWith = ReplaceWith("toHexString()"))
@Stable
fun UIColor.toHexColor() = toHexString()

/**
 * Mix two colors.
 *
 * - Use [blendArgb] instead.
 */
@Deprecated(message = "Use blendArgb instead.", replaceWith = ReplaceWith("blendArgb(color1, color2, ratio)"))
@Stable
fun mixColorOf(color1: UIColor, color2: UIColor, ratio: Float = 0.5f) = blendArgb(color1, color2, ratio)

// endregion