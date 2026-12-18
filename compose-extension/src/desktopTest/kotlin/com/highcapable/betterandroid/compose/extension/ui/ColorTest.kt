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
 * This file is created by fankes on 2026/12/17.
 */
@file:Suppress("DEPRECATION")

package com.highcapable.betterandroid.compose.extension.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.colorspace.ColorSpaces
import androidx.compose.ui.graphics.lerp
import org.junit.Assert
import org.junit.Test

/**
 * Checks color formatting, conversion and compatibility delegates on Desktop.
 */
class ColorTest {

    @Test
    fun hexPreservesAlphaLeadingZerosAndUnspecifiedFallback() {
        Assert.assertEquals("#01020304", Color(0x01020304).toHexString())
        Assert.assertEquals("#020304", Color(0x01020304).toHexString(includeAlpha = false))
        Assert.assertEquals("#FFAABBCC", Color(0xffaabbcc).toHexString())
        Assert.assertEquals("#00010203", Color(0x00010203).toHexString())
        Assert.assertEquals("#00000000", Color.Transparent.toHexString())
        Assert.assertEquals("#00000000", Color.Unspecified.toHexString())
        Assert.assertEquals("#000000", Color.Unspecified.toHexString(includeAlpha = false))
    }

    @Test
    fun hexAndDeprecatedAliasConvertColorSpace() {
        val color = Color(0.5f, 0.25f, 0.75f, 0.5f, ColorSpaces.LinearSrgb)

        Assert.assertEquals("#80BC89E1", color.toHexString())
        Assert.assertEquals("#80BC89E1", color.toHexColor())
        Assert.assertEquals("#00000000", Color.Unspecified.toHexColor())
    }

    @Test
    fun lightClassificationUsesLuminanceAndIgnoresAlpha() {
        val linearGray = Color(0.25f, 0.25f, 0.25f, 1f, ColorSpaces.LinearSrgb)

        Assert.assertFalse(Color.Unspecified.isLight)
        Assert.assertFalse(Color.Black.isLight)
        Assert.assertTrue(Color.White.isLight)
        Assert.assertFalse(Color.Red.isLight)
        Assert.assertTrue(Color.Green.isLight)
        Assert.assertFalse(Color(0xff7f7f7f).isLight)
        Assert.assertFalse(Color(0xff808080).isLight)
        Assert.assertFalse(Color(0xffbbbbbb).isLight)
        Assert.assertTrue(Color(0xffbcbcbc).isLight)
        Assert.assertTrue(Color(0x00ffffff).isLight)
        Assert.assertFalse(linearGray.isLight)
        Assert.assertFalse(linearGray.isBrightColor)
    }

    @Test
    fun contrastUsesLuminanceAndCompositesTransparentForeground() {
        Assert.assertEquals(21f, Color.Black.calculateContrast(Color.White), 0.00001f)
        Assert.assertEquals(21f, Color.White.calculateContrast(Color.Black), 0.00001f)
        Assert.assertEquals(1f, Color.Red.calculateContrast(Color.Red), 0.00001f)
        Assert.assertEquals(1f, Color.Transparent.calculateContrast(Color.White), 0.00001f)
        Assert.assertEquals(4.004107f, Color(0x80000000).calculateContrast(Color.White), 0.00001f)
        Assert.assertEquals(1f, Color(0x00ff0000).calculateContrast(Color.Blue), 0.00001f)
    }

    @Test
    fun contrastUsesRgbColorSpaceWithoutArgbConversion() {
        val background = Color(0f, 0f, 0f, 1f, ColorSpaces.LinearSrgb)
        val gray = Color(0.25f, 0.25f, 0.25f, 1f, ColorSpaces.LinearSrgb)
        val translucentWhite = Color(1f, 1f, 1f, 0.5f, ColorSpaces.LinearSrgb)

        Assert.assertEquals(6f, gray.calculateContrast(background), 0.00001f)
        Assert.assertEquals(11.009775f, translucentWhite.calculateContrast(background), 0.00001f)
    }

    @Test
    fun contrastRejectsTranslucentBackgroundAndNonRgbLuminance() {
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color.Black.calculateContrast(Color.Transparent)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color.Black.calculateContrast(Color(0x80ffffff))
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color(0.5f, 0.5f, 0.5f, 1f, ColorSpaces.CieXyz).calculateContrast(Color.White)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color.Black.calculateContrast(Color(0.5f, 0.5f, 0.5f, 1f, ColorSpaces.CieXyz))
        }
    }

    @Test
    fun awtContrastDelegatesForegroundAlphaAndBackgroundRequirement() {
        val white = Color.White.toAwtColor()
        val black = Color.Black.toAwtColor()
        val translucentBlack = Color(0x80000000).toAwtColor()

        Assert.assertEquals(21f, black.calculateContrast(white), 0.00001f)
        Assert.assertEquals(1f, white.calculateContrast(white), 0.00001f)
        Assert.assertEquals(4.004107f, translucentBlack.calculateContrast(white), 0.00001f)
        Assert.assertThrows(IllegalArgumentException::class.java) {
            white.calculateContrast(translucentBlack)
        }
    }

    @Test
    fun minimumAlphaReturnsFirstPassingSrgbValueAndReplacesAlpha() {
        val alpha = Color.Black.minimumAlpha(Color.White, minContrastRatio = 4.5f)

        Assert.assertEquals(137f / 255f, alpha, 0f)
        Assert.assertEquals(alpha, Color.Transparent.minimumAlpha(Color.White, 4.5f), 0f)
        Assert.assertTrue(Color.Black.copy(alpha = alpha).calculateContrast(Color.White) >= 4.5f)
        Assert.assertTrue(Color.Black.copy(alpha = 136f / 255f).calculateContrast(Color.White) < 4.5f)
        Assert.assertEquals(117f / 255f, Color.White.minimumAlpha(Color.Black, 4.5f), 0f)
    }

    @Test
    fun minimumAlphaHandlesZeroFullOpacityAndUnreachableTargets() {
        Assert.assertEquals(0f, Color.Black.minimumAlpha(Color.White, 1f), 0f)
        Assert.assertEquals(0f, Color.White.minimumAlpha(Color.White, 1f), 0f)
        Assert.assertEquals(1f, Color.Black.minimumAlpha(Color.White, 20.99f), 0f)
        Assert.assertEquals(-1f, Color.White.minimumAlpha(Color.White, 4.5f), 0f)
        Assert.assertEquals(-1f, Color.Black.minimumAlpha(Color.White, Float.POSITIVE_INFINITY), 0f)
        Assert.assertEquals(-1f, Color.Black.minimumAlpha(Color.White, Float.NaN), 0f)
    }

    @Test
    fun minimumAlphaFindsPassingTranslucentColorWhenOpaqueColorFails() {
        val alpha = Color.Red.minimumAlpha(Color.Green, 3.5f)

        Assert.assertEquals(148f / 255f, alpha, 0f)
        Assert.assertTrue(Color.Red.calculateContrast(Color.Green) < 3.5f)
        Assert.assertTrue(Color.Red.copy(alpha = alpha).calculateContrast(Color.Green) >= 3.5f)
        Assert.assertTrue(Color.Red.copy(alpha = 147f / 255f).calculateContrast(Color.Green) < 3.5f)
    }

    @Test
    fun minimumAlphaUsesNonSrgbRepresentableValues() {
        val white = Color(1f, 1f, 1f, 1f, ColorSpaces.LinearSrgb)
        val black = Color(0f, 0f, 0f, 1f, ColorSpaces.LinearSrgb)
        val alpha = white.minimumAlpha(black, 4.5f)

        Assert.assertEquals(180f / 1023f, alpha, 0f)
        Assert.assertEquals(alpha, white.copy(alpha = 0f).minimumAlpha(black, 4.5f), 0f)
        Assert.assertTrue(white.copy(alpha = alpha).calculateContrast(black) >= 4.5f)
        Assert.assertTrue(white.copy(alpha = 179f / 1023f).calculateContrast(black) < 4.5f)
    }

    @Test
    fun minimumAlphaRejectsInvalidBackgroundAndLuminanceModels() {
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color.Black.minimumAlpha(Color.Transparent, 4.5f)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color.Black.minimumAlpha(Color(0x80ffffff), 4.5f)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color(0.5f, 0.5f, 0.5f, 1f, ColorSpaces.CieXyz).minimumAlpha(Color.White, 4.5f)
        }
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color.Black.minimumAlpha(Color(0.5f, 0.5f, 0.5f, 1f, ColorSpaces.CieXyz), 4.5f)
        }
    }

    @Test
    fun awtMinimumAlphaDelegatesAndPreservesUnreachableResult() {
        val black = Color.Black.toAwtColor()
        val white = Color.White.toAwtColor()

        Assert.assertEquals(137f / 255f, black.minimumAlpha(white, 4.5f), 0f)
        Assert.assertEquals(137f / 255f, Color.Transparent.toAwtColor().minimumAlpha(white, 4.5f), 0f)
        Assert.assertEquals(-1f, white.minimumAlpha(white, 4.5f), 0f)
        Assert.assertThrows(IllegalArgumentException::class.java) {
            black.minimumAlpha(Color.Transparent.toAwtColor(), 4.5f)
        }
    }

    @Test
    fun hslExtractionPreservesComponentOrderAndIgnoresAlpha() {
        Assert.assertArrayEquals(floatArrayOf(0f, 1f, 0.5f), Color.Red.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(120f, 1f, 0.5f), Color.Green.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(240f, 1f, 0.5f), Color.Blue.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(300f, 1f, 0.5f), Color.Magenta.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(60f, 1f, 0.5f), Color.Yellow.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(180f, 1f, 0.5f), Color.Cyan.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 0f), Color.Black.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 1f), Color.White.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 128f / 255f), Color(0xff808080).toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 1f, 0.5f), Color(0x00ff0000).toHsl(), 0.00001f)
    }

    @Test
    fun hsvExtractionPreservesComponentOrderAndIgnoresAlpha() {
        Assert.assertArrayEquals(floatArrayOf(0f, 1f, 1f), Color.Red.toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(120f, 1f, 1f), Color.Green.toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(240f, 1f, 1f), Color.Blue.toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(300f, 1f, 1f), Color.Magenta.toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(60f, 1f, 1f), Color.Yellow.toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(180f, 1f, 1f), Color.Cyan.toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 0f), Color.Black.toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 1f), Color.White.toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 128f / 255f), Color(0xff808080).toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 1f, 1f), Color(0x00ff0000).toHsv(), 0.00001f)
    }

    @Test
    fun extractionUsesCurrentRgbSpaceAndSupportsOfficialReconstruction() {
        for (space in listOf(ColorSpaces.DisplayP3, ColorSpaces.LinearSrgb, ColorSpaces.ExtendedSrgb)) {
            val color = Color(0.25f, 0.5f, 0.75f, 0.5f, space)
            val hsl = color.toHsl()
            val hsv = color.toHsv()
            val fromHsl = Color.hsl(hsl[0], hsl[1], hsl[2], color.alpha, space)
            val fromHsv = Color.hsv(hsv[0], hsv[1], hsv[2], color.alpha, space)

            Assert.assertArrayEquals(floatArrayOf(210f, 0.5f, 0.5f), hsl, 0.00001f)
            Assert.assertArrayEquals(floatArrayOf(210f, 2f / 3f, 0.75f), hsv, 0.00001f)
            Assert.assertEquals(color, fromHsl)
            Assert.assertEquals(color, fromHsv)
        }
    }

    @Test
    fun extractionRejectsUnspecifiedNonRgbAndOutOfRangeComponents() {
        val colors = listOf(
            Color.Unspecified,
            Color(0.25f, 0.5f, 0.75f, 1f, ColorSpaces.CieXyz),
            Color(-0.25f, 0.5f, 0.75f, 1f, ColorSpaces.ExtendedSrgb),
            Color(0.25f, -0.5f, 0.75f, 1f, ColorSpaces.ExtendedSrgb),
            Color(0.25f, 0.5f, -0.75f, 1f, ColorSpaces.ExtendedSrgb),
            Color(1.25f, 0.5f, 0.75f, 1f, ColorSpaces.ExtendedSrgb),
            Color(0.25f, 1.5f, 0.75f, 1f, ColorSpaces.ExtendedSrgb),
            Color(0.25f, 0.5f, 1.75f, 1f, ColorSpaces.ExtendedSrgb)
        )

        for (color in colors) {
            Assert.assertThrows(IllegalArgumentException::class.java) { color.toHsl() }
            Assert.assertThrows(IllegalArgumentException::class.java) { color.toHsv() }
        }
    }

    @Test
    fun awtExtractionDelegatesColorComponentsAndIgnoresAlpha() {
        val red = Color(0x00ff0000).toAwtColor()
        val blue = Color.Blue.toAwtColor()

        Assert.assertArrayEquals(floatArrayOf(0f, 1f, 0.5f), red.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 1f, 1f), red.toHsv(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(240f, 1f, 0.5f), blue.toHsl(), 0.00001f)
        Assert.assertArrayEquals(floatArrayOf(240f, 1f, 1f), blue.toHsv(), 0.00001f)
    }

    @Test
    fun nullableColorDistinguishesUnspecifiedFromTransparent() {
        val transparent = Color(0x00010203)

        Assert.assertNull(Color.Unspecified.takeOrNull())
        Assert.assertTrue(transparent == transparent.takeOrNull())
        Assert.assertNull(Color.Unspecified.orNull())
        Assert.assertTrue(Color.Red == Color.Red.orNull())
    }

    @Test
    fun awtConversionAndDeprecatedAliasUseSrgbAndTransparentFallback() {
        val color = Color(0.5f, 0.25f, 0.75f, 0.5f, ColorSpaces.LinearSrgb)

        Assert.assertEquals(0x80bc89e1.toInt(), color.toAwtColor().rgb)
        Assert.assertEquals(0x80bc89e1.toInt(), color.toPlatformColor().rgb)
        Assert.assertEquals(0, Color.Unspecified.toAwtColor().rgb)
        Assert.assertEquals(0, Color.Unspecified.toPlatformColor().rgb)
    }

    @Test
    fun awtExtensionsPreserveRgba() {
        val color = Color(0x80017ffa).toAwtColor()

        Assert.assertEquals(Color(0x80017ffa), color.toComposeColor())
        Assert.assertEquals(color, color.toComposeColor().toAwtColor())
        Assert.assertEquals("#80017FFA", color.toHexString())
        Assert.assertEquals("#017FFA", color.toHexString(includeAlpha = false))
        Assert.assertEquals("#80017FFA", color.toHexColor())
        Assert.assertFalse(Color.Black.toAwtColor().isLight)
        Assert.assertTrue(Color.White.toAwtColor().isLight)
        Assert.assertFalse(Color(0xff808080).toAwtColor().isLight)
        Assert.assertTrue(Color(0xffbcbcbc).toAwtColor().isLight)
    }

    @Test
    fun blendArgbUsesEncodedChannelsAndTruncates() {
        Assert.assertEquals(Color(0xff7f007f), blendArgb(Color.Red, Color.Blue))
        Assert.assertEquals(Color(0xffbf003f), blendArgb(color1 = Color.Red, color2 = Color.Blue, ratio = 0.25f))
        Assert.assertEquals(Color(0x7f7f7f7f), blendArgb(Color.Transparent, Color.White))
        Assert.assertEquals(Color(0x7f7f007f), blendArgb(Color(0x00ff0000), Color.Blue))
        Assert.assertEquals(Color.Black, blendArgb(Color.Black, Color(0xff010101)))
        Assert.assertEquals(Color.Red, blendArgb(Color.Red, Color.Blue, 0f))
        Assert.assertEquals(Color.Blue, blendArgb(Color.Red, Color.Blue, 1f))
    }

    @Test
    fun blendArgbClampsRatioWithoutCustomNonFiniteFallback() {
        Assert.assertEquals(Color.Red, blendArgb(Color.Red, Color.Blue, -1f))
        Assert.assertEquals(Color.Blue, blendArgb(Color.Red, Color.Blue, 2f))
        Assert.assertEquals(Color.Red, blendArgb(Color.Red, Color.Blue, Float.NEGATIVE_INFINITY))
        Assert.assertEquals(Color.Blue, blendArgb(Color.Red, Color.Blue, Float.POSITIVE_INFINITY))
        Assert.assertEquals(Color.Transparent, blendArgb(Color.Red, Color.Blue, Float.NaN))
    }

    @Test
    fun blendArgbQuantizesInputsAndReturnsSrgb() {
        val linear = Color(0.5f, 0.25f, 0.75f, 0.5f, ColorSpaces.LinearSrgb)
        val result = blendArgb(linear, Color.Black)

        Assert.assertEquals(Color(0x80bc89e1), blendArgb(linear, Color.Black, 0f))
        Assert.assertEquals(Color(0x80bc89e1), blendArgb(Color.Black, linear, 1f))
        Assert.assertEquals(Color(0xbf5e4470), result)
        Assert.assertEquals(ColorSpaces.Srgb, result.colorSpace)
    }

    @Test
    fun blendArgbUsesOfficialConversionForUnspecified() {
        Assert.assertEquals(Color(0x7f7f0000), blendArgb(Color.Unspecified, Color.Red))
        Assert.assertEquals(Color.Transparent, blendArgb(Color.Unspecified, Color.Unspecified))
    }

    @Test
    fun awtBlendArgbPreservesDirectionAlphaAndTruncation() {
        val red = Color.Red.toAwtColor()
        val blue = Color.Blue.toAwtColor()

        Assert.assertEquals(0xff7f007f.toInt(), blendArgb(red, blue).rgb)
        Assert.assertEquals(0xffbf003f.toInt(), blendArgb(color1 = red, color2 = blue, ratio = 0.25f).rgb)
        Assert.assertEquals(red, blendArgb(red, blue, -1f))
        Assert.assertEquals(blue, blendArgb(red, blue, 2f))
        Assert.assertEquals(0x7f7f007f, blendArgb(Color(0x00ff0000).toAwtColor(), blue).rgb)
        Assert.assertEquals(0xff000000.toInt(), blendArgb(Color.Black.toAwtColor(), Color(0xff010101).toAwtColor()).rgb)
    }

    @Test
    fun deprecatedBlendDelegatesToArgbAndClampsRatio() {
        Assert.assertEquals(Color(0xff7f007f), mixColorOf(Color.Red, Color.Blue))
        Assert.assertEquals(Color.Red, mixColorOf(Color.Red, Color.Blue, 0f))
        Assert.assertEquals(Color.Blue, mixColorOf(Color.Red, Color.Blue, 1f))
        Assert.assertEquals(Color.Red, mixColorOf(Color.Red, Color.Blue, -1f))
        Assert.assertEquals(Color.Blue, mixColorOf(Color.Red, Color.Blue, 2f))
        Assert.assertEquals(Color(0x7fff0000), mixColorOf(Color(0x00ff0000), Color.Red))
        Assert.assertEquals(0xff7f007f.toInt(), mixColorOf(Color.Red.toAwtColor(), Color.Blue.toAwtColor()).rgb)
        Assert.assertEquals(0x7f7f007f, mixColorOf(Color(0x00ff0000).toAwtColor(), Color.Blue.toAwtColor()).rgb)
    }

    @Test
    fun awtLerpKeepsOklabInterpolationAndAlpha() {
        val red = Color.Red.toAwtColor()
        val blue = Color.Blue.toAwtColor()

        Assert.assertEquals("#FF8C53A2", lerp(start = red, stop = blue, fraction = 0.5f).toHexString())
        Assert.assertEquals("#FFFF0000", lerp(red, blue, -1f).toHexString())
        Assert.assertEquals("#FF0000FF", lerp(red, blue, 2f).toHexString())
        Assert.assertEquals("#80FF0000", lerp(Color.Red.copy(alpha = 0f).toAwtColor(), red, 0.5f).toHexString())
    }

    @Test
    fun awtLuminanceIgnoresAlpha() {
        Assert.assertEquals(0f, Color.Black.toAwtColor().luminance(), 0f)
        Assert.assertEquals(1f, Color.White.toAwtColor().luminance(), 0f)
        Assert.assertEquals(0.2126f, Color.Red.toAwtColor().luminance(), 0.00001f)
        Assert.assertEquals(0.2158605f, Color(0xff808080).toAwtColor().luminance(), 0.00001f)
        Assert.assertEquals(1f, Color(0x00ffffff).toAwtColor().luminance(), 0f)
    }

    @Test
    fun awtCompositeOverPreservesDirectionAndAlpha() {
        val red = Color.Red.toAwtColor()
        val blue = Color.Blue.toAwtColor()
        val halfRed = Color(0x80ff0000).toAwtColor()
        val halfBlue = Color(0x800000ff).toAwtColor()
        val transparent = Color.Transparent.toAwtColor()

        Assert.assertEquals("#FFFF0000", red.compositeOver(background = blue).toHexString())
        Assert.assertEquals("#FF80007F", halfRed.compositeOver(blue).toHexString())
        Assert.assertEquals("#C0AA0055", halfRed.compositeOver(halfBlue).toHexString())
        Assert.assertEquals("#FF0000FF", transparent.compositeOver(blue).toHexString())
        Assert.assertEquals("#80FF0000", halfRed.compositeOver(transparent).toHexString())
        Assert.assertEquals("#00000000", transparent.compositeOver(transparent).toHexString())
    }

    @Test
    fun officialBlendMigrationUsesPerceptualInterpolationAndClampsFraction() {
        Assert.assertEquals("#FF8C53A2", lerp(Color.Red, Color.Blue, 0.5f).toHexString())
        Assert.assertEquals("#FFFF0000", lerp(Color.Red, Color.Blue, -1f).toHexString())
        Assert.assertEquals("#FF0000FF", lerp(Color.Red, Color.Blue, 2f).toHexString())
    }
}