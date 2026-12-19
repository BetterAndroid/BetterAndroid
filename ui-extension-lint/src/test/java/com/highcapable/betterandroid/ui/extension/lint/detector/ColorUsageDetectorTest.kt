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
 * This file is created by fankes on 2026/12/19.
 */
package com.highcapable.betterandroid.ui.extension.lint.detector

import com.android.tools.lint.checks.infrastructure.TestFile
import com.android.tools.lint.checks.infrastructure.TestFiles
import com.android.tools.lint.checks.infrastructure.TestLintTask
import com.android.tools.lint.checks.infrastructure.TestMode
import com.android.tools.lint.detector.api.Severity
import com.highcapable.betterandroid.ui.extension.lint.DeclaredSymbol
import org.junit.Test

/**
 * Checks color usage suggestions, complete fixes and behavior-preserving exclusions.
 */
class ColorUsageDetectorTest {

    companion object {

        private val colorUtils = TestFiles.java(
            """
            package androidx.core.graphics;

            import android.graphics.Color;

            public class ColorUtils {
                public static int compositeColors(int foreground, int background) { return foreground; }
                public static Color compositeColors(Color foreground, Color background) { return foreground; }
                public static double calculateContrast(int foreground, int background) { return 1.0; }
                public static int calculateMinimumAlpha(int foreground, int background, float minContrastRatio) { return -1; }
                public static double calculateLuminance(int color) { return 0.0; }
                public static int setAlphaComponent(int color, int alpha) { return color; }
                public static int blendARGB(int color1, int color2, float ratio) { return color1; }
                public static int HSLToColor(float[] hsl) { return 0; }
                public static void colorToHSL(int color, float[] hsl) {}
                public static void RGBToHSL(int red, int green, int blue, float[] hsl) {}
            }
            """
        ).indented()

        private val extensions = TestFiles.kotlin(
            "src/com/highcapable/betterandroid/ui/extension/graphics/ColorExtensions.kt",
            """
            @file:JvmName("ColorUtils")
            package com.highcapable.betterandroid.ui.extension.graphics

            import android.content.res.ColorStateList

            fun Int.toColorStateList(): ColorStateList = TODO()
            fun Int.compositeColorOver(background: Int): Int = this
            fun Int.calculateColorContrast(background: Int): Double = 1.0
            fun Int.minimumColorAlpha(background: Int, minContrastRatio: Float): Int = -1
            val Int.luminanceCompat: Float get() = 0f
            fun rgbCompat(red: Float, green: Float, blue: Float): Int = 0
            fun argbCompat(alpha: Float, red: Float, green: Float, blue: Float): Int = 0
            fun Int.withAlphaColor(alpha: Int): Int = this
            fun Int.withAlphaColor(alpha: Float): Int = this
            fun blendArgb(color1: Int, color2: Int, ratio: Float = 0.5f): Int = color1
            fun hslColor(hue: Float, saturation: Float, lightness: Float, alpha: Float = 1f): Int = 0
            fun hsvColor(hue: Float, saturation: Float, value: Float, alpha: Float = 1f): Int = 0
            fun Int.toHslColor(): FloatArray = floatArrayOf(0f, 0f, 0f)
            fun Int.toHsvColor(): FloatArray = floatArrayOf(0f, 0f, 0f)
            """
        ).indented()
    }

    @Test
    fun transparentColorStateList() = checkCall(
        "android.content.res.ColorStateList.valueOf(0)",
        "0.toColorStateList()",
        "toColorStateList"
    )

    @Test
    fun compositeDirectionAndEvaluationOrder() = checkCall(
        "ColorUtils.compositeColors(nextColor(), nextBackground())",
        "nextColor().compositeColorOver(nextBackground())",
        "compositeColorOver"
    )

    @Test
    fun contrastDoesNotRequireOpaqueBackground() = checkCall(
        "ColorUtils.calculateContrast(color, background)",
        "color.calculateColorContrast(background)",
        "calculateColorContrast"
    )

    @Test
    fun minimumAlphaPreservesExplicitRatioAndIntResult() = checkCall(
        "ColorUtils.calculateMinimumAlpha(color, background, ratio)",
        "color.minimumColorAlpha(background, ratio)",
        "minimumColorAlpha"
    )

    @Test
    fun platformLuminance() = checkCall(
        "Color.luminance(color)",
        "color.luminanceCompat",
        "luminanceCompat"
    )

    @Test
    fun floatRgbPreservesComponents() = checkCall(
        "Color.rgb(nextFloat(), nextFloat(), nextFloat())",
        "rgbCompat(nextFloat(), nextFloat(), nextFloat())",
        "rgbCompat"
    )

    @Test
    fun floatArgbPreservesAlphaFirst() = checkCall(
        "Color.argb(nextFloat(), nextFloat(), nextFloat(), nextFloat())",
        "argbCompat(nextFloat(), nextFloat(), nextFloat(), nextFloat())",
        "argbCompat"
    )

    @Test
    fun alphaConstantExpression() = checkCall(
        "ColorUtils.setAlphaComponent(color, (1 shl 7) - 1)",
        "color.withAlphaColor((1 shl 7) - 1)",
        "withAlphaColor"
    )

    @Test
    fun alphaConstantReference() = checkCall(
        "ColorUtils.setAlphaComponent(color, MAX_ALPHA)",
        "color.withAlphaColor(MAX_ALPHA)",
        "withAlphaColor"
    )

    @Test
    fun alphaStandardLibraryCoercion() = checkCall(
        "ColorUtils.setAlphaComponent(nextColor(), alpha.coerceIn(0, 255))",
        "nextColor().withAlphaColor(alpha.coerceIn(0, 255))",
        "withAlphaColor"
    )

    @Test
    fun blendPreservesExplicitDefaultRatio() = checkCall(
        "ColorUtils.blendARGB(nextColor(), nextBackground(), 0.5f)",
        "blendArgb(nextColor(), nextBackground(), 0.5f)",
        "blendArgb"
    )

    @Test
    fun blendConstantExpression() = checkCall(
        "ColorUtils.blendARGB(color, background, HALF / 2f)",
        "blendArgb(color, background, HALF / 2f)",
        "blendArgb"
    )

    @Test
    fun safeRangeEndpoints() {
        listOf(0, 255).forEach { alpha ->
            checkCall("ColorUtils.setAlphaComponent(color, $alpha)", "color.withAlphaColor($alpha)", "withAlphaColor")
        }
        listOf("0f", "1f").forEach { ratio ->
            checkCall("ColorUtils.blendARGB(color, background, $ratio)", "blendArgb(color, background, $ratio)", "blendArgb")
        }
    }

    @Test
    fun hslArrayConstructorPreservesOrder() = checkCall(
        "ColorUtils.HSLToColor(floatArrayOf(nextFloat(), nextFloat(), nextFloat()))",
        "hslColor(nextFloat(), nextFloat(), nextFloat())",
        "hslColor"
    )

    @Test
    fun hsvArrayConstructorPreservesOrder() = checkCall(
        "Color.HSVToColor(floatArrayOf(nextFloat(), nextFloat(), nextFloat()))",
        "hsvColor(nextFloat(), nextFloat(), nextFloat())",
        "hsvColor"
    )

    @Test
    fun nestedArrayTrailingCommasProduceOneTrailingComma() = checkCall(
        "ColorUtils.HSLToColor(floatArrayOf(0f, 1f, .5f,),)",
        "hslColor(0f, 1f, .5f,)",
        "hslColor"
    )

    @Test
    fun multilineReceiverStaysWithReturnAndPreservesComment() {
        colorLint(
            TestFiles.kotlin(
                "src/test/Example.kt",
                """
                package test

                import android.content.res.ColorStateList

                fun example(color: Int): ColorStateList {
                    return ColorStateList.valueOf(
                        /* selected color */ color
                    )
                }
                """
            ).indented()
        ).run().expectCount(1, Severity.INFORMATIONAL)
            .expectFixDiffs(
                """
                Fix for src/test/Example.kt line 6: Replace with 'toColorStateList':
                @@ -3,0 +4 @@
                +import com.highcapable.betterandroid.ui.extension.graphics.toColorStateList
                @@ -6 +7 @@
                -    return ColorStateList.valueOf(
                +    return (
                @@ -8 +9 @@
                -    )
                +    ).toColorStateList()
                """
            )
    }

    @Test
    fun inheritedSymbolFromAnotherFilePreventsConflictingFix() {
        colorLint(
            TestFiles.kotlin(
                "src/other/Base.kt",
                """
                package other

                open class Base {
                    fun rgbCompat(red: Float, green: Float, blue: Float): Int = 42
                }
                """
            ).indented(),
            TestFiles.kotlin(
                "src/test/Derived.kt",
                """
                package test

                import android.graphics.Color
                import other.Base

                class Derived : Base() {
                    fun example(): Int = Color.rgb(0f, 1f, 0.5f)
                }
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun complexReceivers() {
        listOf(
            "color.takeIf { it != 0 } ?: background" to "(color.takeIf { it != 0 } ?: background)",
            "if (alpha > 0) color else background" to "(if (alpha > 0) color else background)",
            "when (alpha) { 0 -> color else -> background }" to "(when (alpha) { 0 -> color else -> background })",
            "-color" to "(-color)",
            "color or background" to "(color or background)",
            "nextColor().plus(1)" to "nextColor().plus(1)"
        ).forEach { [expression, receiver] ->
            checkCall(
                "ColorUtils.compositeColors($expression, nextBackground())",
                "$receiver.compositeColorOver(nextBackground())",
                "compositeColorOver"
            )
        }
    }

    @Test
    fun fullyQualifiedCallReplacesEntireQualifier() = checkCall(
        "androidx.core.graphics.ColorUtils.compositeColors(color, background)",
        "color.compositeColorOver(background)",
        "compositeColorOver"
    )

    @Test
    fun unknownAlphaAndRatioOnlyExplainBehaviorDifference() {
        colorLint(
            TestFiles.kotlin(
                """
                package test

                import androidx.core.graphics.ColorUtils

                fun example(color: Int, background: Int, alpha: Int, ratio: Float) {
                    ColorUtils.setAlphaComponent(color, alpha)
                    ColorUtils.blendARGB(color, background, ratio)
                    ColorUtils.blendARGB(color, background, ratio.coerceIn(0f, 1f))
                }
                """
            ).indented()
        ).run()
            .expectCount(3, Severity.INFORMATIONAL)
            .expectContains("withAlphaColor clamps alpha to 0–255, while setAlphaComponent throws for out-of-range values. Review the range before migrating.")
            .expectContains("blendArgb clamps ratio to 0–1, while blendARGB does not clamp it. Review the range before migrating.")
            .expectFixDiffs("")
    }

    @Test
    fun sideEffectsInvalidateMutableRangeAssumptions() {
        colorLint(
            TestFiles.kotlin(
                """
                package test

                import androidx.core.graphics.ColorUtils

                fun alphaExample() {
                    var alpha = 128
                    val color = { alpha = 999; 0 }
                    ColorUtils.setAlphaComponent(color(), alpha)
                }

                fun ratioExample() {
                    var ratio = 0.5f
                    val color = { ratio = 2f; 0 }
                    ColorUtils.blendARGB(color(), 0, ratio)
                }
                """
            ).indented()
        ).run().expectCount(2, Severity.INFORMATIONAL).expectFixDiffs("")
    }

    @Test
    fun rangeAnnotationsAndCustomCoercionDoNotProveSafety() {
        colorLint(
            TestFiles.java(
                """
                package androidx.annotation;

                public @interface IntRange {
                    long from();
                    long to();
                }
                """
            ).indented(),
            TestFiles.kotlin(
                """
                package test

                import androidx.annotation.IntRange
                import androidx.core.graphics.ColorUtils

                fun Int.coerceIn(minimum: Int, maximum: Int): Int = this
                fun example(color: Int, @IntRange(from = 0, to = 255) alpha: Int) {
                    ColorUtils.setAlphaComponent(color, alpha)
                    ColorUtils.setAlphaComponent(color, alpha.coerceIn(0, 255))
                }
                """
            ).indented()
        ).run().expectCount(2, Severity.INFORMATIONAL)
            .expectContains("withAlphaColor clamps alpha to 0–255, while setAlphaComponent throws for out-of-range values. Review the range before migrating.")
            .expectFixDiffs("")
    }

    @Test
    fun knownInvalidRangesAreNotSuggested() {
        colorLint(
            TestFiles.kotlin(
                """
                package test

                import androidx.core.graphics.ColorUtils

                const val INVALID_ALPHA = 256
                const val INVALID_RATIO = 2f

                fun example(color: Int, background: Int) {
                    ColorUtils.setAlphaComponent(color, -1)
                    ColorUtils.setAlphaComponent(color, INVALID_ALPHA)
                    ColorUtils.blendARGB(color, background, -0.1f)
                    ColorUtils.blendARGB(color, background, INVALID_RATIO)
                    ColorUtils.blendARGB(color, background, Float.NaN)
                    ColorUtils.blendARGB(color, background, Float.POSITIVE_INFINITY)
                    ColorUtils.blendARGB(color, background, Float.NEGATIVE_INFINITY)
                    ColorUtils.blendARGB(color, background, 0f / 0f)
                }
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun aliasesAndStaticImportsResolveOwners() {
        colorLint(
            TestFiles.kotlin(
                "src/test/Example.kt",
                """
                package test

                import androidx.core.graphics.ColorUtils as CoreColor
                import androidx.core.graphics.ColorUtils.calculateContrast as contrast
                import android.graphics.Color.luminance

                fun example(color: Int, background: Int) {
                    CoreColor.compositeColors(color, background)
                    contrast(color, background)
                    luminance(color)
                }
                """
            ).indented()
        ).run()
            .expectCount(3, Severity.INFORMATIONAL)
            .expectFixDiffs(
                """
                Fix for src/test/Example.kt line 8: Replace with 'compositeColorOver':
                @@ -4 +4
                + import com.highcapable.betterandroid.ui.extension.graphics.compositeColorOver
                @@ -8 +9
                -     CoreColor.compositeColors(color, background)
                +     color.compositeColorOver(background)
                Fix for src/test/Example.kt line 9: Replace with 'calculateColorContrast':
                @@ -4 +4
                + import com.highcapable.betterandroid.ui.extension.graphics.calculateColorContrast
                @@ -9 +10
                -     contrast(color, background)
                +     color.calculateColorContrast(background)
                Fix for src/test/Example.kt line 10: Replace with 'luminanceCompat':
                @@ -4 +4
                + import com.highcapable.betterandroid.ui.extension.graphics.luminanceCompat
                @@ -10 +11
                -     luminance(color)
                +     color.luminanceCompat
                """
            )
    }

    @Test
    fun adjacentLocalArrayInitializations() {
        colorLint(
            TestFiles.kotlin(
                "src/test/Example.kt",
                """
                package test

                import android.graphics.Color
                import androidx.core.graphics.ColorUtils

                fun example(color: Int): Float {
                    val hsl: FloatArray = FloatArray(3)
                    ColorUtils.colorToHSL(color, hsl)
                    val hsv = FloatArray(3)
                    Color.colorToHSV(color, hsv)
                    return hsl[0] + hsv[2]
                }
                """
            ).indented()
        ).run()
            .expectCount(2, Severity.INFORMATIONAL)
            .expectFixDiffs(
                """
                Fix for src/test/Example.kt line 7: Replace with 'toHslColor':
                @@ -5 +5
                + import com.highcapable.betterandroid.ui.extension.graphics.toHslColor
                @@ -7 +8
                -     val hsl: FloatArray = FloatArray(3)
                -     ColorUtils.colorToHSL(color, hsl)
                +     val hsl: FloatArray = color.toHslColor()
                Fix for src/test/Example.kt line 9: Replace with 'toHsvColor':
                @@ -5 +5
                + import com.highcapable.betterandroid.ui.extension.graphics.toHsvColor
                @@ -9 +10
                -     val hsv = FloatArray(3)
                -     Color.colorToHSV(color, hsv)
                +     val hsv = color.toHsvColor()
                """
            )
    }

    @Test
    fun adjacentArrayInitializationRetainsCommentsAndSideEffects() {
        colorLint(
            TestFiles.kotlin(
                "src/test/Example.kt",
                """
                package test

                import androidx.core.graphics.ColorUtils

                fun nextColor(): Int = 0
                fun example(): FloatArray {
                    val components = FloatArray(3)
                    // Components for the selected color
                    ColorUtils.colorToHSL(nextColor(), components)
                    return components
                }
                """
            ).indented()
        ).run().expectCount(1, Severity.INFORMATIONAL)
            .expectFixDiffs(
                """
                Fix for src/test/Example.kt line 7: Replace with 'toHslColor':
                @@ -3,0 +4 @@
                +import com.highcapable.betterandroid.ui.extension.graphics.toHslColor
                @@ -7 +8 @@
                -    val components = FloatArray(3)
                +    val components = nextColor().toHslColor()
                @@ -9 +9,0 @@
                -    ColorUtils.colorToHSL(nextColor(), components)
                """
            )
    }

    @Test
    fun reorderedNamedArgumentsDoNotChangeEvaluationOrder() {
        TestLintTask.lint().issues(ColorUsageDetector.ISSUE).files(
            extensions,
            TestFiles.kotlin(
                """
                package androidx.core.graphics

                object ColorUtils {
                    fun compositeColors(foreground: Int, background: Int): Int = foreground
                }
                """
            ).indented(),
            TestFiles.kotlin(
                """
                package test

                import androidx.core.graphics.ColorUtils

                fun next(): Int = 0
                fun example() = ColorUtils.compositeColors(background = next(), foreground = next())
                """
            ).indented()
        ).testModes(TestMode.DEFAULT).run().expectClean()
    }

    @Test
    fun outputArrayIdentityAndScopeArePreserved() {
        colorLint(
            TestFiles.kotlin(
                """
                package test

                import android.graphics.Color
                import androidx.core.graphics.ColorUtils

                class Example {
                    val field = FloatArray(3)
                    fun consume(value: Any) = Unit
                    fun example(color: Int, existing: FloatArray) {
                        ColorUtils.colorToHSL(color, existing)
                        Color.colorToHSV(color, field)
                        var mutable = FloatArray(3)
                        ColorUtils.colorToHSL(color, mutable)
                        val separated = FloatArray(3)
                        consume(color)
                        ColorUtils.colorToHSL(color, separated)
                        val custom = FloatArray(3) { 1f }
                        Color.colorToHSV(color, custom)
                        val initialized = floatArrayOf(0f, 0f, 0f)
                        ColorUtils.colorToHSL(color, initialized)
                        val buffer = FloatArray(3)
                        repeat(2) { ColorUtils.colorToHSL(color, buffer) }
                        val original = FloatArray(3)
                        val alias = original
                        ColorUtils.colorToHSL(color, alias)
                        val read = FloatArray(3)
                        ColorUtils.colorToHSL(read[0].toInt(), read)
                        val captured = FloatArray(3)
                        Color.colorToHSV(run { consume { captured }; color }, captured)
                        val leaked = FloatArray(3)
                        ColorUtils.colorToHSL(run { consume(leaked); color }, leaked)
                        val shadowed = FloatArray(3)
                        run { ColorUtils.colorToHSL(color, shadowed) }
                    }
                }
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun unsupportedArraysAndOverloadsAreNotSuggested() {
        colorLint(
            TestFiles.kotlin(
                """
                package test

                import android.graphics.Color
                import androidx.core.graphics.ColorUtils

                fun example(color: Int, other: Color, array: FloatArray) {
                    Color.rgb(1, 2, 3)
                    Color.argb(255, 1, 2, 3)
                    ColorUtils.compositeColors(other, other)
                    ColorUtils.calculateLuminance(color)
                    ColorUtils.HSLToColor(array)
                    ColorUtils.HSLToColor(FloatArray(3))
                    ColorUtils.HSLToColor(floatArrayOf(1f, 2f))
                    ColorUtils.HSLToColor(floatArrayOf(1f, 2f, 3f, 4f))
                    ColorUtils.HSLToColor(floatArrayOf(*array))
                    Color.HSVToColor(128, floatArrayOf(1f, 0.5f, 0.5f))
                    Color.RGBToHSV(1, 2, 3, array)
                    ColorUtils.RGBToHSL(1, 2, 3, array)
                }
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun sameNamesDoNotMatchOtherOwners() {
        colorLint(
            TestFiles.kotlin(
                """
                package test

                object ColorUtils {
                    fun compositeColors(foreground: Int, background: Int) = foreground
                    fun setAlphaComponent(color: Int, alpha: Int) = color
                    fun HSLToColor(hsl: FloatArray) = 0
                }

                fun floatArrayOf(vararg values: Float): FloatArray = values
                fun example(color: Int, background: Int) {
                    ColorUtils.compositeColors(color, background)
                    ColorUtils.setAlphaComponent(color, 128)
                    androidx.core.graphics.ColorUtils.HSLToColor(floatArrayOf(1f, 0.5f, 0.5f))
                }
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun ktxAndComposeColorsAreOutsideTheRule() {
        colorLint(
            TestFiles.kotlin(
                "src/androidx/core/graphics/Color.kt",
                """
                package androidx.core.graphics

                val Int.luminance: Float get() = 0f
                """
            ).indented(),
            TestFiles.kotlin(
                "src/androidx/compose/ui/graphics/Color.kt",
                """
                package androidx.compose.ui.graphics

                class Color(val value: Int)
                fun Color.compositeOver(background: Color): Color = this
                fun Color.luminance(): Float = 0f
                fun Color.calculateContrast(background: Color): Float = 1f
                fun Color.minimumAlpha(background: Color, ratio: Float): Float = -1f
                fun Color.toHsl(): FloatArray = floatArrayOf(0f, 0f, 0f)
                fun Color.toHsv(): FloatArray = floatArrayOf(0f, 0f, 0f)
                fun lerp(start: Color, stop: Color, fraction: Float): Color = start
                """
            ).indented(),
            TestFiles.kotlin(
                "src/test/Example.kt",
                """
                package test

                import androidx.compose.ui.graphics.*
                import androidx.core.graphics.luminance

                fun example(color: Color, background: Color) {
                    0.luminance
                    color.compositeOver(background)
                    color.luminance()
                    color.calculateContrast(background)
                    color.minimumAlpha(background, 4.5f)
                    color.toHsl()
                    color.toHsv()
                    lerp(color, background, 0.5f)
                }
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun argumentCommentsArePreserved() = checkCall(
        "ColorUtils.compositeColors(nextColor() /* foreground */, /* background */ nextBackground())",
        "(nextColor() /* foreground */).compositeColorOver(/* background */ nextBackground())",
        "compositeColorOver"
    )

    @Test
    fun arrayElementCommentsArePreserved() = checkCall(
        "ColorUtils.HSLToColor(floatArrayOf(nextFloat() /* hue */, /* saturation */ nextFloat(), nextFloat()))",
        "hslColor(nextFloat() /* hue */, /* saturation */ nextFloat(), nextFloat())",
        "hslColor"
    )

    @Test
    fun conflictingExtensionDoesNotProduceAmbiguousFix() {
        colorLint(
            TestFiles.kotlin(
                """
                package test

                import androidx.core.graphics.ColorUtils

                fun Int.compositeColorOver(background: Int): Int = 42
                fun example(color: Int, background: Int) = ColorUtils.compositeColors(color, background)
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun conflictingImportDoesNotProduceAmbiguousFix() {
        colorLint(
            TestFiles.kotlin(
                """
                package other

                fun Int.compositeColorOver(background: Int): Int = this
                """
            ).indented(),
            TestFiles.kotlin(
                """
                package test

                import androidx.core.graphics.ColorUtils
                import other.compositeColorOver

                fun example(color: Int, background: Int) = ColorUtils.compositeColors(color, background)
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun projectFacadeAndExtensionDelegatesAreNotSuggested() {
        TestLintTask.lint().issues(ColorUsageDetector.ISSUE).files(
            colorUtils,
            TestFiles.kotlin(
                "src/com/highcapable/betterandroid/ui/extension/graphics/Color.kt",
                """
                @file:JvmName("ColorUtils")
                package com.highcapable.betterandroid.ui.extension.graphics

                import android.content.res.ColorStateList
                import android.graphics.Color
                import android.os.Build
                import androidx.core.graphics.ColorUtils

                fun Int.toColorStateList(): ColorStateList = ColorStateList.valueOf(this)
                fun Int.compositeColorOver(background: Int) = ColorUtils.compositeColors(this, background)
                fun Int.calculateColorContrast(background: Int) = ColorUtils.calculateContrast(this, background)
                fun Int.minimumColorAlpha(background: Int, minContrastRatio: Float) =
                    ColorUtils.calculateMinimumAlpha(this, background, minContrastRatio)
                val Int.luminanceCompat: Float
                    get() = if (Build.VERSION.SDK_INT >= 24) Color.luminance(this) else 0f
                fun rgbCompat(red: Float, green: Float, blue: Float) =
                    if (Build.VERSION.SDK_INT >= 26) Color.rgb(red, green, blue) else 0
                fun argbCompat(alpha: Float, red: Float, green: Float, blue: Float) =
                    if (Build.VERSION.SDK_INT >= 26) Color.argb(alpha, red, green, blue) else 0
                fun Int.withAlphaColor(alpha: Int) = ColorUtils.setAlphaComponent(this, alpha.coerceIn(0, 255))
                fun blendArgb(color1: Int, color2: Int, ratio: Float = 0.5f) =
                    ColorUtils.blendARGB(color1, color2, ratio.coerceIn(0f, 1f))
                fun hslColor(hue: Float, saturation: Float, lightness: Float, alpha: Float = 1f) =
                    ColorUtils.HSLToColor(floatArrayOf(hue, saturation, lightness))
                fun hsvColor(hue: Float, saturation: Float, value: Float, alpha: Float = 1f) =
                    Color.HSVToColor(floatArrayOf(hue, saturation, value))
                fun Int.toHslColor(): FloatArray {
                    val result = FloatArray(3)
                    ColorUtils.colorToHSL(this, result)
                    return result
                }
                fun Int.toHsvColor(): FloatArray {
                    val result = FloatArray(3)
                    Color.colorToHSV(this, result)
                    return result
                }
                """
            ).indented(),
            TestFiles.java(
                """
                package test;

                public class FacadeCaller {
                    int example(int color, int background) {
                        return com.highcapable.betterandroid.ui.extension.graphics.ColorUtils.compositeColorOver(color, background);
                    }
                }
                """
            ).indented()
        ).testModes(TestMode.DEFAULT).run().expectClean()
    }

    @Test
    fun ordinaryUserColorFileAndExtensionStillReport() {
        colorLint(
            TestFiles.kotlin(
                "src/test/Color.kt",
                """
                package test

                import androidx.core.graphics.ColorUtils

                fun Int.customComposite(background: Int) = ColorUtils.compositeColors(this, background)
                """
            ).indented()
        ).run().expectCount(1, Severity.INFORMATIONAL)
            .expectFixDiffs(
                """
                Fix for src/test/Color.kt line 5: Replace with 'compositeColorOver':
                @@ -4 +4
                + import com.highcapable.betterandroid.ui.extension.graphics.compositeColorOver
                @@ -5 +6
                - fun Int.customComposite(background: Int) = ColorUtils.compositeColors(this, background)
                + fun Int.customComposite(background: Int) = this.compositeColorOver(background)
                """
            )
    }

    @Test
    fun suppressLintAndKotlinSuppress() {
        colorLint(
            TestFiles.kotlin(
                """
                package test

                import android.annotation.SuppressLint
                import androidx.core.graphics.ColorUtils

                @SuppressLint("ReplaceWithColorExtension")
                fun androidSuppressed(color: Int) = ColorUtils.compositeColors(color, 0)

                @Suppress("ReplaceWithColorExtension")
                fun kotlinSuppressed(color: Int) = ColorUtils.setAlphaComponent(color, 128)
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun javaIsNotSuggested() {
        colorLint(
            TestFiles.java(
                """
                package test;

                import android.content.res.ColorStateList;
                import android.graphics.Color;
                import androidx.core.graphics.ColorUtils;

                public class Example {
                    void example(int color, int background) {
                        ColorStateList.valueOf(color);
                        ColorUtils.compositeColors(color, background);
                        ColorUtils.calculateContrast(color, background);
                        ColorUtils.calculateMinimumAlpha(color, background, 4.5f);
                        Color.luminance(color);
                        Color.rgb(0f, 0f, 0f);
                        Color.argb(1f, 0f, 0f, 0f);
                        ColorUtils.setAlphaComponent(color, 128);
                        ColorUtils.blendARGB(color, background, 0.5f);
                        ColorUtils.HSLToColor(new float[] { 0f, 0f, 0f });
                        Color.HSVToColor(new float[] { 0f, 0f, 0f });
                        final float[] hsl = new float[3];
                        ColorUtils.colorToHSL(color, hsl);
                    }
                }
                """
            ).indented()
        ).run().expectClean()
    }

    @Test
    fun fixedCallsDoNotReportAgain() {
        colorLint(
            TestFiles.kotlin(
                """
                package test

                import com.highcapable.betterandroid.ui.extension.graphics.*

                fun example(color: Int, background: Int, alpha: Int, ratio: Float) {
                    color.toColorStateList()
                    color.compositeColorOver(background)
                    color.calculateColorContrast(background)
                    val minimum: Int = color.minimumColorAlpha(background, ratio)
                    color.luminanceCompat
                    rgbCompat(0f, 0f, 0f)
                    argbCompat(1f, 0f, 0f, 0f)
                    color.withAlphaColor(alpha)
                    blendArgb(color, background, 0.5f)
                    hslColor(0f, 0f, 0f)
                    hsvColor(0f, 0f, 0f)
                    val hsl = color.toHslColor()
                    val hsv: FloatArray = color.toHsvColor()
                }
                """
            ).indented()
        ).run().expectClean()
    }

    private fun colorLint(vararg files: TestFile) = TestLintTask.lint()
        .issues(ColorUsageDetector.ISSUE)
        .files(colorUtils, extensions, *files)
        .testModes(TestMode.DEFAULT)

    private fun checkCall(before: String, after: String, target: String) {
        val source = """
            package test

            import android.graphics.Color
            import androidx.core.graphics.ColorUtils

            const val MAX_ALPHA = 255
            const val HALF = 0.5f
            fun nextColor(): Int = 0
            fun nextBackground(): Int = 0
            fun nextFloat(): Float = 0f
            fun example(color: Int, background: Int, alpha: Int, ratio: Float) =
                $before
        """.trimIndent()

        colorLint(TestFiles.kotlin("src/test/Example.kt", source)).run()
            .expectCount(1, Severity.INFORMATIONAL)
            .expect(
                """
                src/test/Example.kt:12: Hint: Can be replaced with $target [ReplaceWithColorExtension]
                    $before
                    ${"~".repeat(before.length)}
                0 errors, 0 warnings, 1 hint
                """
            )
            .expectFixDiffs(
                """
                Fix for src/test/Example.kt line 12: Replace with '$target':
                @@ -5 +5
                + import ${DeclaredSymbol.GRAPHICS_PACKAGE}.$target
                @@ -12 +13
                -     $before
                +     $after
                """
            )
            .verifyFixes().robot(true).expectFixDiffs("")

        val fixedSource = source.replace(
            "import androidx.core.graphics.ColorUtils",
            "import androidx.core.graphics.ColorUtils\nimport ${DeclaredSymbol.GRAPHICS_PACKAGE}.$target"
        ).replace(before, after)
        colorLint(TestFiles.kotlin("src/test/Example.kt", fixedSource)).run().expectClean()
    }
}