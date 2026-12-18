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