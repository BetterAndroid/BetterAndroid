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
 * This file is created by fankes on 2022/10/22.
 */
@file:Suppress("unused")
@file:JvmName("ColorUtils")

package com.highcapable.betterandroid.ui.extension.graphics

import android.content.res.ColorStateList
import android.graphics.Color
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import com.highcapable.betterandroid.system.extension.utils.AndroidVersion
import kotlin.math.roundToInt
import android.R as Android_R

/**
 * Determines whether the current color is a light tone.
 * @see Int.luminanceCompat
 * @receiver the current color.
 * @return [Boolean]
 */
val @receiver:ColorInt Int.isLightColor get() = luminanceCompat > 0.5f

/**
 * Returns the relative luminance of the current color (compat).
 *
 * - Note: The alpha component is ignored.
 * @see Color.luminance
 * @see ColorUtils.calculateLuminance
 * @receiver the current color.
 * @return [Float] relative luminance from 0 to 1.
 */
val @receiver:ColorInt Int.luminanceCompat
    get() = if (AndroidVersion.isAtLeast(AndroidVersion.N))
        Color.luminance(this)
    else ColorUtils.calculateLuminance(this).toFloat()

/**
 * Converts integer color to an uppercase hex string.
 * @receiver the current color.
 * @param includeAlpha whether to output `#AARRGGBB` instead of `#RRGGBB`, default is true.
 * @return [String]
 */
@JvmOverloads
fun @receiver:ColorInt Int.toHexColorString(includeAlpha: Boolean = true): String {
    val value = if (includeAlpha) this else this and 0x00ffffff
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
 * Modifies color transparency using a normalized alpha value.
 *
 * - Note: The value is clamped to 0.0f–1.0f and rounded to the nearest integer alpha.
 *   NaN and negative infinity produce alpha 0. Positive infinity produces alpha 255.
 *   Use 1f for full opacity. The integer overload treats 1 as alpha 1 out of 255.
 * @see ColorUtils.setAlphaComponent
 * @receiver the current color.
 * @param alpha the transparency (0.0f–1.0f).
 * @return [Int] modified color.
 */
@ColorInt
fun @receiver:ColorInt Int.withAlphaColor(alpha: Float) =
    withAlphaColor(if (alpha.isNaN()) 0 else (alpha.coerceIn(0f, 1f) * 255).roundToInt())

/**
 * Modifies color transparency using an integer alpha value.
 *
 * - Note: The value is clamped to 0–255. Use 255 for full opacity, or 1f with the float overload.
 * @see ColorUtils.setAlphaComponent
 * @receiver the current color.
 * @param alpha the transparency (0–255).
 * @return [Int] modified color.
 */
@ColorInt
fun @receiver:ColorInt Int.withAlphaColor(alpha: Int) = ColorUtils.setAlphaComponent(this, alpha.coerceIn(0, 255))

/**
 * Composites the current color over [background].
 * @see ColorUtils.compositeColors
 * @receiver the foreground color.
 * @param background the background color.
 * @return [Int] composited color.
 */
@ColorInt
fun @receiver:ColorInt Int.compositeColorOver(@ColorInt background: Int) = ColorUtils.compositeColors(this, background)

/**
 * Returns the contrast ratio between the current color and [background].
 * @see ColorUtils.calculateContrast
 * @receiver the foreground color.
 * @param background the opaque background color.
 * @return [Double] contrast ratio.
 * @throws IllegalArgumentException if [background] is not opaque.
 */
fun @receiver:ColorInt Int.calculateColorContrast(@ColorInt background: Int) = ColorUtils.calculateContrast(this, background)

/**
 * Converts the current color to HSL components.
 *
 * - Note: The alpha component is ignored.
 * @see ColorUtils.colorToHSL
 * @receiver the current color.
 * @return [FloatArray] containing hue (0–360), saturation (0–1) and lightness (0–1), in order.
 */
fun @receiver:ColorInt Int.toHslColor() = FloatArray(3).also { ColorUtils.colorToHSL(this, it) }

/**
 * Converts the current color to HSV components.
 *
 * - Note: The alpha component is ignored.
 * @see Color.colorToHSV
 * @receiver the current color.
 * @return [FloatArray] containing hue (0–360), saturation (0–1) and value (0–1), in order.
 */
fun @receiver:ColorInt Int.toHsvColor() = FloatArray(3).also { Color.colorToHSV(this, it) }

/**
 * Calculates the minimum alpha needed to reach [minContrastRatio] against [background].
 * @see ColorUtils.calculateMinimumAlpha
 * @receiver the foreground color.
 * @param background the opaque background color.
 * @param minContrastRatio the minimum contrast ratio.
 * @return [Int] alpha from 0 to 255, or -1 if the contrast ratio cannot be reached.
 * @throws IllegalArgumentException if [background] is not opaque.
 */
fun @receiver:ColorInt Int.minimumColorAlpha(@ColorInt background: Int, minContrastRatio: Float) =
    ColorUtils.calculateMinimumAlpha(this, background, minContrastRatio)

/**
 * Converts integer color to a [ColorStateList] with a single default color.
 * @see ColorStateList.valueOf
 * @receiver the current color.
 * @return [ColorStateList]
 */
fun @receiver:ColorInt Int.toColorStateList() = ColorStateList.valueOf(this)

/**
 * Blends between two ARGB colors using the given ratio.
 *
 * A blend ratio of 0.0f will result in [color1], 0.5f will give an even blend,
 * 1.0f will result in [color2].
 *
 * - Note: The ratio is clamped to 0.0f–1.0f.
 * @see ColorUtils.blendARGB
 * @param color1 the first ARGB color.
 * @param color2 the second ARGB color.
 * @param ratio the blend ratio of [color1] to [color2], default is 0.5f.
 * @return [Int] blended color.
 */
@ColorInt
@JvmOverloads
fun blendArgb(@ColorInt color1: Int, @ColorInt color2: Int, ratio: Float = 0.5f) = ColorUtils.blendARGB(color1, color2, ratio.coerceIn(0f, 1f))

/**
 * Creates an opaque color from normalized RGB components (compat).
 *
 * - Note: The result is undefined if components are outside 0–1.
 * @see Color.rgb
 * @param red the red component (0–1).
 * @param green the green component (0–1).
 * @param blue the blue component (0–1).
 * @return [Int] color.
 */
@ColorInt
fun rgbCompat(red: Float, green: Float, blue: Float) =
    if (AndroidVersion.isAtLeast(AndroidVersion.O))
        Color.rgb(red, green, blue)
    else Color.rgb((red * 255f + 0.5f).toInt(), (green * 255f + 0.5f).toInt(), (blue * 255f + 0.5f).toInt())

/**
 * Creates a color from normalized ARGB components (compat).
 *
 * - Note: The result is undefined if components are outside 0–1.
 * @see Color.argb
 * @param alpha the alpha component (0–1).
 * @param red the red component (0–1).
 * @param green the green component (0–1).
 * @param blue the blue component (0–1).
 * @return [Int] color.
 */
@ColorInt
fun argbCompat(alpha: Float, red: Float, green: Float, blue: Float) =
    if (!AndroidVersion.isAtLeast(AndroidVersion.O))
        Color.argb(
            (alpha * 255f + 0.5f).toInt(),
            (red * 255f + 0.5f).toInt(),
            (green * 255f + 0.5f).toInt(),
            (blue * 255f + 0.5f).toInt()
        )
    else Color.argb(alpha, red, green, blue)

/**
 * Creates a color from HSL components.
 * @see Int.withAlphaColor
 * @see ColorUtils.HSLToColor
 * @param hue the hue (0–360).
 * @param saturation the saturation (0–1).
 * @param lightness the lightness (0–1).
 * @param alpha the transparency (0–1), default is 1f.
 * @return [Int] color.
 */
@ColorInt
@JvmOverloads
fun hslColor(hue: Float, saturation: Float, lightness: Float, alpha: Float = 1f) =
    ColorUtils.HSLToColor(floatArrayOf(hue, saturation, lightness)).withAlphaColor(alpha)

/**
 * Creates a color from HSV components.
 * @see Int.withAlphaColor
 * @see Color.HSVToColor
 * @param hue the hue (0–360).
 * @param saturation the saturation (0–1).
 * @param value the value (0–1).
 * @param alpha the transparency (0–1), default is 1f.
 * @return [Int] color.
 */
@ColorInt
@JvmOverloads
fun hsvColor(hue: Float, saturation: Float, value: Float, alpha: Float = 1f) =
    Color.HSVToColor(floatArrayOf(hue, saturation, value)).withAlphaColor(alpha)

/**
 * Creates a [ColorStateList] from ordered state specifications.
 *
 * - Note: Each state array may contain multiple attributes. A negative attribute represents an
 *   absent state. An empty array matches any state. The first matching specification wins.
 * @see ColorStateList
 * @param statesAndColors the ordered state specifications and colors.
 * @param defaultColor an optional default color appended after the supplied specifications.
 * @return [ColorStateList]
 */
@JvmOverloads
fun colorStateListOf(vararg statesAndColors: Pair<IntArray, Int>, @ColorInt defaultColor: Int? = null): ColorStateList {
    val entries = if (defaultColor != null)
        statesAndColors.toList() + (intArrayOf() to defaultColor)
    else statesAndColors.toList()

    return ColorStateList(entries.map { it.first }.toTypedArray(), entries.map { it.second }.toIntArray())
}

// region Deprecated properties, functions and classes for backward compatibility

/**
 * Determines whether the current color is a bright tone.
 *
 * - Use [isLightColor] instead.
 */
@Deprecated(message = "Use isLightColor instead.", replaceWith = ReplaceWith("isLightColor"))
val @receiver:ColorInt Int.isBrightColor get() = isLightColor

/**
 * Converts integer color to hex string.
 *
 * - Use [toHexColorString] instead. Pass `includeAlpha = false` to retain RGB output.
 */
@Deprecated(message = "Use toHexColorString instead.", replaceWith = ReplaceWith("toHexColorString(includeAlpha = false)"))
@JvmName("convertToHexColor")
fun @receiver:ColorInt Int.toHexColor() = toHexColorString(includeAlpha = false)

/**
 * Modifies color transparency using a value from 0.0f to 1.0f.
 *
 * - Use [withAlphaColor] instead.
 */
@Deprecated(message = "Use withAlphaColor instead.", replaceWith = ReplaceWith("withAlphaColor(value)"))
@JvmName("convertToAlphaColor")
fun @receiver:ColorInt Int.toAlphaColor(value: Float) = withAlphaColor(value)

/**
 * Modifies color transparency using a value from 0 to 255.
 *
 * - Use [withAlphaColor] instead.
 */
@Deprecated(message = "Use withAlphaColor instead.", replaceWith = ReplaceWith("withAlphaColor(value)"))
@JvmName("convertToAlphaColor")
fun @receiver:ColorInt Int.toAlphaColor(value: Int) = withAlphaColor(value)

/**
 * Converts integer color to a default [ColorStateList].
 *
 * - Use [toColorStateList] instead.
 */
@Deprecated(message = "Use toColorStateList instead.", replaceWith = ReplaceWith("toColorStateList()"))
@JvmName("convertToNormalColorStateList")
fun @receiver:ColorInt Int.toNormalColorStateList() = toColorStateList()

/**
 * Converts integer color to a default [ColorStateList].
 *
 * - Use [takeIf] with [toColorStateList] instead. Filter only [Color.TRANSPARENT].
 */
@Deprecated(
    message = "Use takeIf and toColorStateList instead.",
    replaceWith = ReplaceWith(
        expression = "takeIf { it != Color.TRANSPARENT }?.toColorStateList()",
        imports = ["android.graphics.Color"]
    )
)
@JvmName("convertToNullableColorStateList")
fun @receiver:ColorInt Int.toNullableColorStateList() = takeIf { it != Color.TRANSPARENT }?.toColorStateList()

/**
 * Mixes two colors.
 *
 * - Use [blendArgb] instead.
 */
@Deprecated(message = "Use blendArgb instead.", replaceWith = ReplaceWith("blendArgb(color1, color2, ratio)"))
@JvmOverloads
fun mixColorOf(@ColorInt color1: Int, @ColorInt color2: Int, ratio: Float = 0.5f): Int = blendArgb(color1, color2, ratio)

/**
 * Event state attribute ID list definition.
 *
 * - Use platform state attributes instead. The default state is an empty [IntArray].
 */
@Deprecated(message = "Use android.R.attr.state_* instead.")
object AttrState {

    @Deprecated(message = "Use an empty IntArray instead.")
    const val NORMAL = 0x0

    @Deprecated(
        message = "Use android.R.attr.state_checked instead.",
        replaceWith = ReplaceWith("android.R.attr.state_checked")
    )
    const val CHECKED = Android_R.attr.state_checked

    @Deprecated(
        message = "Use android.R.attr.state_enabled instead.",
        replaceWith = ReplaceWith("android.R.attr.state_enabled")
    )
    const val ENABLED = Android_R.attr.state_enabled

    @Deprecated(
        message = "Use android.R.attr.state_pressed instead.",
        replaceWith = ReplaceWith("android.R.attr.state_pressed")
    )
    const val PRESSED = Android_R.attr.state_pressed

    @Deprecated(
        message = "Use android.R.attr.state_focused instead.",
        replaceWith = ReplaceWith("android.R.attr.state_focused")
    )
    const val FOCUSED = Android_R.attr.state_focused

    @Deprecated(
        message = "Use android.R.attr.state_above_anchor instead.",
        replaceWith = ReplaceWith("android.R.attr.state_above_anchor")
    )
    const val ABOVE_ANCHOR = Android_R.attr.state_above_anchor

    @Deprecated(
        message = "Use android.R.attr.state_accelerated instead.",
        replaceWith = ReplaceWith("android.R.attr.state_accelerated")
    )
    const val ACCELERATED = Android_R.attr.state_accelerated

    @Deprecated(
        message = "Use android.R.attr.state_activated instead.",
        replaceWith = ReplaceWith("android.R.attr.state_activated")
    )
    const val ACTIVATED = Android_R.attr.state_activated

    @Deprecated(
        message = "Use android.R.attr.state_active instead.",
        replaceWith = ReplaceWith("android.R.attr.state_active")
    )
    const val ACTIVE = Android_R.attr.state_active

    @Deprecated(
        message = "Use android.R.attr.state_checkable instead.",
        replaceWith = ReplaceWith("android.R.attr.state_checkable")
    )
    const val CHECKABLE = Android_R.attr.state_checkable

    @Deprecated(
        message = "Use android.R.attr.state_drag_can_accept instead.",
        replaceWith = ReplaceWith("android.R.attr.state_drag_can_accept")
    )
    const val DRAG_CAN_ACCEPT = Android_R.attr.state_drag_can_accept

    @Deprecated(
        message = "Use android.R.attr.state_drag_hovered instead.",
        replaceWith = ReplaceWith("android.R.attr.state_drag_hovered")
    )
    const val DRAG_HOVERED = Android_R.attr.state_drag_hovered

    @Deprecated(
        message = "Use android.R.attr.state_empty instead.",
        replaceWith = ReplaceWith("android.R.attr.state_empty")
    )
    const val EMPTY = Android_R.attr.state_empty

    @Deprecated(
        message = "Use android.R.attr.state_expanded instead.",
        replaceWith = ReplaceWith("android.R.attr.state_expanded")
    )
    const val EXPANDED = Android_R.attr.state_expanded

    @Deprecated(
        message = "Use android.R.attr.state_first instead.",
        replaceWith = ReplaceWith("android.R.attr.state_first")
    )
    const val FIRST = Android_R.attr.state_first

    @Deprecated(
        message = "Use android.R.attr.state_hovered instead.",
        replaceWith = ReplaceWith("android.R.attr.state_hovered")
    )
    const val HOVERED = Android_R.attr.state_hovered

    @Deprecated(
        message = "Use android.R.attr.state_last instead.",
        replaceWith = ReplaceWith("android.R.attr.state_last")
    )
    const val LAST = Android_R.attr.state_last

    @Deprecated(
        message = "Use android.R.attr.state_middle instead.",
        replaceWith = ReplaceWith("android.R.attr.state_middle")
    )
    const val MIDDLE = Android_R.attr.state_middle

    @Deprecated(
        message = "Use android.R.attr.state_multiline instead.",
        replaceWith = ReplaceWith("android.R.attr.state_multiline")
    )
    const val MULTILINE = Android_R.attr.state_multiline

    @Deprecated(
        message = "Use android.R.attr.state_selected instead.",
        replaceWith = ReplaceWith("android.R.attr.state_selected")
    )
    const val SELECTED = Android_R.attr.state_selected

    @Deprecated(
        message = "Use android.R.attr.state_single instead.",
        replaceWith = ReplaceWith("android.R.attr.state_single")
    )
    const val SINGLE = Android_R.attr.state_single

    @Deprecated(
        message = "Use android.R.attr.state_window_focused instead.",
        replaceWith = ReplaceWith("android.R.attr.state_window_focused")
    )
    const val WINDOW_FOCUSED = Android_R.attr.state_window_focused

    @Suppress("DEPRECATION")
    @Deprecated(
        message = "Use android.R.attr.state_long_pressable instead.",
        replaceWith = ReplaceWith("android.R.attr.state_long_pressable")
    )
    const val LONG_PRESSABLE = Android_R.attr.state_long_pressable
}

/**
 * Creates a new [ColorStateList].
 *
 * - Use [colorStateListOf] with state arrays instead. Replace [AttrState.NORMAL] with an empty array.
 */
@Deprecated(
    message = "Use colorStateListOf instead.",
    replaceWith = ReplaceWith(
        "colorStateListOf(*statesAndColors.map { [state, color] -> (if (state == 0) intArrayOf() else intArrayOf(state)) to color }.toTypedArray())"
    )
)
@JvmName("createColorStateList")
fun ColorStateList(vararg statesAndColors: Pair<Int, Int>) = colorStateListOf(*statesAndColors.map { [state, color] ->
    (if (state == 0) intArrayOf() else intArrayOf(state)) to color
}.toTypedArray())

// endregion