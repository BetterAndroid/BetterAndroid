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

package com.highcapable.betterandroid.ui.extension.graphics

import android.R
import android.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks color operations and compatibility delegates on Android.
 */
@RunWith(AndroidJUnit4::class)
class ColorTest {

    @Test
    fun lightColorUsesLuminanceAndIgnoresAlpha() {
        Assert.assertFalse(Color.BLACK.isLightColor)
        Assert.assertTrue(Color.WHITE.isLightColor)
        Assert.assertFalse(Color.RED.isLightColor)
        Assert.assertTrue(Color.GREEN.isLightColor)
        Assert.assertFalse(0xff7f7f7f.toInt().isLightColor)
        Assert.assertFalse(0xff808080.toInt().isLightColor)
        Assert.assertFalse(0xffbbbbbb.toInt().isLightColor)
        Assert.assertTrue(0xffbcbcbc.toInt().isLightColor)
        Assert.assertTrue(0x00ffffff.isLightColor)
        Assert.assertFalse(0xff808080.toInt().isBrightColor)
    }

    @Test
    fun luminanceCompatReturnsRelativeLuminanceAndIgnoresAlpha() {
        Assert.assertEquals(0f, Color.BLACK.luminanceCompat, 0.000001f)
        Assert.assertEquals(1f, Color.WHITE.luminanceCompat, 0.000001f)
        Assert.assertEquals(0.2126f, Color.RED.luminanceCompat, 0.000001f)
        Assert.assertEquals(0.7152f, Color.GREEN.luminanceCompat, 0.000001f)
        Assert.assertEquals(0.0722f, Color.BLUE.luminanceCompat, 0.000001f)
        Assert.assertEquals(0.2158605f, 0xff808080.toInt().luminanceCompat, 0.000001f)
        Assert.assertEquals(1f, 0x00ffffff.luminanceCompat, 0.000001f)
    }

    @Test
    fun normalizedRgbFactoriesPreserveOrderAlphaAndRounding() {
        Assert.assertEquals(Color.BLACK, rgbCompat(0f, 0f, 0f))
        Assert.assertEquals(Color.WHITE, rgbCompat(1f, 1f, 1f))
        Assert.assertEquals(0xff8040bf.toInt(), rgbCompat(red = 0.5f, green = 0.25f, blue = 0.75f))
        Assert.assertEquals(0x808040bf.toInt(), argbCompat(alpha = 0.5f, red = 0.5f, green = 0.25f, blue = 0.75f))
        Assert.assertEquals(0x00ff0000, argbCompat(0f, 1f, 0f, 0f))
        Assert.assertEquals(Color.BLUE, argbCompat(1f, 0f, 0f, 1f))
        Assert.assertEquals(0xff010101.toInt(), rgbCompat(0.5f / 255f, 0.5f / 255f, 0.5f / 255f))
        Assert.assertEquals(0xff000000.toInt(), rgbCompat(0.49f / 255f, 0.49f / 255f, 0.49f / 255f))
    }

    @Test
    fun hexIncludesAlphaByDefaultAndPreservesLeadingZeros() {
        Assert.assertEquals("#FFABCDEF", 0xffabcdef.toInt().toHexColorString())
        Assert.assertEquals("#00010203", 0x00010203.toHexColorString())
        Assert.assertEquals("#010203", 0x7f010203.toHexColorString(includeAlpha = false))
        Assert.assertEquals("#00000000", Color.TRANSPARENT.toHexColorString())
        Assert.assertEquals("#000000", Color.TRANSPARENT.toHexColorString(includeAlpha = false))
        Assert.assertEquals("#FFFFFFFF", Color.WHITE.toHexColorString())
        Assert.assertEquals("#ABCDEF", 0x12abcdef.toHexColor())
    }

    @Test
    fun normalizedAlphaRoundsAndRetainsRgb() {
        val color = 0x12345678

        Assert.assertEquals(0x80345678.toInt(), color.withAlphaColor(0.5f))
        Assert.assertEquals(0x80345678.toInt(), color.toAlphaColor(0.5f))
        Assert.assertEquals(0x00345678, color.withAlphaColor(-1f))
        Assert.assertEquals(0xff345678.toInt(), color.withAlphaColor(2f))
        Assert.assertEquals(0x00345678, color.withAlphaColor(0f))
        Assert.assertEquals(0xff345678.toInt(), color.withAlphaColor(1f))
    }

    @Test
    fun nonFiniteAlphaDoesNotIntroduceExceptions() {
        val color = 0x12345678

        Assert.assertEquals(0x00345678, color.withAlphaColor(Float.NaN))
        Assert.assertEquals(0x00345678, color.withAlphaColor(Float.NEGATIVE_INFINITY))
        Assert.assertEquals(0xff345678.toInt(), color.withAlphaColor(Float.POSITIVE_INFINITY))
        Assert.assertEquals(0x00345678, color.toAlphaColor(Float.NaN))
        Assert.assertEquals(0xff345678.toInt(), color.toAlphaColor(Float.POSITIVE_INFINITY))
    }

    @Test
    fun integerAlphaClampsAndDiffersFromNormalizedAlpha() {
        val color = 0x12345678

        Assert.assertEquals(0x00345678, color.withAlphaColor(-1))
        Assert.assertEquals(0xff345678.toInt(), color.withAlphaColor(256))
        Assert.assertEquals(0x01345678, color.withAlphaColor(1))
        Assert.assertEquals(0xff345678.toInt(), color.withAlphaColor(1f))
        Assert.assertEquals(color.toAlphaColor(128), color.withAlphaColor(128))
    }

    @Test
    fun compositeColorOverPreservesDirectionAndAlpha() {
        val translucentRed = 0x80ff0000.toInt()
        val translucentBlue = 0x800000ff.toInt()

        Assert.assertEquals(Color.RED, Color.RED.compositeColorOver(Color.BLUE))
        Assert.assertEquals(Color.BLUE, Color.TRANSPARENT.compositeColorOver(Color.BLUE))
        Assert.assertEquals(0xff80007f.toInt(), translucentRed.compositeColorOver(Color.BLUE))
        Assert.assertEquals(Color.BLUE, Color.BLUE.compositeColorOver(translucentRed))
        Assert.assertEquals(translucentRed, translucentRed.compositeColorOver(Color.TRANSPARENT))
        Assert.assertEquals(0xc0aa0054.toInt(), translucentRed.compositeColorOver(translucentBlue))
        Assert.assertEquals(Color.TRANSPARENT, 0x00ff0000.compositeColorOver(0x000000ff))
    }

    @Test
    fun contrastUsesForegroundAlphaAndOpaqueBackground() {
        Assert.assertEquals(21.0, Color.BLACK.calculateColorContrast(Color.WHITE), 0.000001)
        Assert.assertEquals(1.0, Color.RED.calculateColorContrast(Color.RED), 0.000001)
        Assert.assertEquals(1.0, Color.TRANSPARENT.calculateColorContrast(Color.WHITE), 0.000001)
        Assert.assertEquals(4.00410696, 0x80000000.toInt().calculateColorContrast(Color.WHITE), 0.000001)
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color.BLACK.calculateColorContrast(Color.TRANSPARENT)
        }
    }

    @Test
    fun hslExtractionReturnsOrderedComponentsAndIgnoresAlpha() {
        Assert.assertArrayEquals(floatArrayOf(0f, 1f, 0.5f), Color.RED.toHslColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(120f, 1f, 0.5f), 0x0000ff00.toHslColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(240f, 1f, 0.5f), Color.BLUE.toHslColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 0f), Color.BLACK.toHslColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 1f), Color.WHITE.toHslColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 0.5019608f), 0xff808080.toInt().toHslColor(), 0.0001f)
    }

    @Test
    fun hsvExtractionReturnsOrderedComponentsAndIgnoresAlpha() {
        Assert.assertArrayEquals(floatArrayOf(0f, 1f, 1f), Color.RED.toHsvColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(120f, 1f, 1f), 0x0000ff00.toHsvColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(240f, 1f, 1f), Color.BLUE.toHsvColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 0f), Color.BLACK.toHsvColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 1f), Color.WHITE.toHsvColor(), 0.0001f)
        Assert.assertArrayEquals(floatArrayOf(0f, 0f, 0.5019608f), 0xff808080.toInt().toHsvColor(), 0.0001f)
    }

    @Test
    fun hslFactoryUsesComponentsAndNormalizedAlpha() {
        Assert.assertEquals(Color.RED, hslColor(0f, 1f, 0.5f))
        Assert.assertEquals(Color.RED, hslColor(360f, 1f, 0.5f))
        Assert.assertEquals(Color.GREEN, hslColor(hue = 120f, saturation = 1f, lightness = 0.5f))
        Assert.assertEquals(0x800000ff.toInt(), hslColor(240f, 1f, 0.5f, alpha = 0.5f))
        Assert.assertEquals(Color.BLACK, hslColor(0f, 0f, 0f))
        Assert.assertEquals(Color.WHITE, hslColor(0f, 0f, 1f))
        Assert.assertEquals(0xff808080.toInt(), hslColor(0f, 0f, 0.5f))
        Assert.assertEquals(0x00ff0000, hslColor(0f, 1f, 0.5f, alpha = -1f))
        Assert.assertEquals(Color.RED, hslColor(0f, 1f, 0.5f, alpha = 2f))
    }

    @Test
    fun hsvFactoryUsesComponentsAndNormalizedAlpha() {
        Assert.assertEquals(Color.RED, hsvColor(0f, 1f, 1f))
        Assert.assertEquals(Color.RED, hsvColor(360f, 1f, 1f))
        Assert.assertEquals(Color.GREEN, hsvColor(hue = 120f, saturation = 1f, value = 1f))
        Assert.assertEquals(0x800000ff.toInt(), hsvColor(240f, 1f, 1f, alpha = 0.5f))
        Assert.assertEquals(Color.BLACK, hsvColor(0f, 0f, 0f))
        Assert.assertEquals(Color.WHITE, hsvColor(0f, 0f, 1f))
        Assert.assertEquals(0xff808080.toInt(), hsvColor(0f, 0f, 0.5f))
        Assert.assertEquals(0x00ff0000, hsvColor(0f, 1f, 1f, alpha = -1f))
        Assert.assertEquals(Color.RED, hsvColor(0f, 1f, 1f, alpha = 2f))
    }

    @Test
    fun minimumAlphaReplacesForegroundAlphaAndPreservesUnreachableResult() {
        Assert.assertEquals(137, Color.BLACK.minimumColorAlpha(Color.WHITE, 4.5f))
        Assert.assertEquals(137, Color.TRANSPARENT.minimumColorAlpha(Color.WHITE, 4.5f))
        Assert.assertEquals(-1, Color.WHITE.minimumColorAlpha(Color.WHITE, 4.5f))
        Assert.assertThrows(IllegalArgumentException::class.java) {
            Color.BLACK.minimumColorAlpha(Color.TRANSPARENT, 4.5f)
        }
    }

    @Test
    fun singleColorStateListRetainsTransparentColors() {
        Assert.assertEquals(0x00123456, 0x00123456.toColorStateList().defaultColor)
        Assert.assertEquals(Color.TRANSPARENT, Color.TRANSPARENT.toColorStateList().defaultColor)
        Assert.assertEquals(0x80123456.toInt(), 0x80123456.toInt().toNormalColorStateList().defaultColor)
        Assert.assertNull(Color.TRANSPARENT.toNullableColorStateList())
        Assert.assertNotNull(0x00123456.toNullableColorStateList())
    }

    @Test
    fun combinedAndNegativeStatesMatchInOrder() {
        val colors = colorStateListOf(
            intArrayOf(R.attr.state_enabled, R.attr.state_pressed) to Color.RED,
            intArrayOf(-R.attr.state_enabled) to Color.BLUE,
            defaultColor = Color.GREEN
        )

        Assert.assertEquals(Color.RED, colors.getColorForState(intArrayOf(R.attr.state_enabled, R.attr.state_pressed), 0))
        Assert.assertEquals(Color.BLUE, colors.getColorForState(intArrayOf(), 0))
        Assert.assertEquals(Color.GREEN, colors.getColorForState(intArrayOf(R.attr.state_enabled), 0))
        Assert.assertEquals(Color.GREEN, colors.defaultColor)
    }

    @Test
    fun factoryDoesNotDeduplicateOrReorderSpecifications() {
        val enabled = intArrayOf(R.attr.state_enabled)
        val colors = colorStateListOf(enabled to Color.RED, enabled to Color.BLUE, defaultColor = Color.GREEN)
        val defaultFirst = colorStateListOf(intArrayOf() to Color.YELLOW, enabled to Color.RED, defaultColor = Color.BLUE)

        Assert.assertEquals(Color.RED, colors.getColorForState(enabled, 0))
        Assert.assertEquals(Color.YELLOW, defaultFirst.getColorForState(enabled, 0))
    }

    @Test
    fun factoryDoesNotInventDefaultEntry() {
        val colors = colorStateListOf(intArrayOf(R.attr.state_pressed) to Color.RED)

        Assert.assertEquals(Color.BLUE, colors.getColorForState(intArrayOf(), Color.BLUE))
        Assert.assertEquals(Color.BLUE, colorStateListOf().getColorForState(intArrayOf(), Color.BLUE))
        Assert.assertEquals(Color.GREEN, colorStateListOf(defaultColor = Color.GREEN).defaultColor)
    }

    @Test
    fun deprecatedFactoryDelegatesOrderedStatesAndNormalState() {
        val colors = ColorStateList(AttrState.PRESSED to Color.RED, AttrState.PRESSED to Color.BLUE, AttrState.NORMAL to Color.GREEN)

        Assert.assertEquals(Color.RED, colors.getColorForState(intArrayOf(R.attr.state_pressed), 0))
        Assert.assertEquals(Color.GREEN, colors.defaultColor)
    }

    @Test
    fun blendArgbUsesEncodedChannelsAndParameterDirection() {
        Assert.assertEquals(0xff7f007f.toInt(), blendArgb(Color.RED, Color.BLUE))
        Assert.assertEquals(0xff7f007f.toInt(), blendArgb(Color.RED, Color.BLUE, 0.5f))
        Assert.assertEquals(0xffbf003f.toInt(), blendArgb(Color.RED, Color.BLUE, 0.25f))
        Assert.assertEquals(0x7f7f7f7f, blendArgb(Color.TRANSPARENT, Color.WHITE, 0.5f))
        Assert.assertEquals(0x7f7f007f, blendArgb(0x00ff0000, Color.BLUE, 0.5f))
        Assert.assertEquals(0xff000000.toInt(), blendArgb(Color.BLACK, 0xff010101.toInt(), 0.5f))
        Assert.assertEquals(Color.RED, blendArgb(Color.RED, Color.BLUE, 0f))
        Assert.assertEquals(Color.BLUE, blendArgb(Color.RED, Color.BLUE, 1f))
    }

    @Test
    fun blendArgbClampsRatio() {
        Assert.assertEquals(0xff7f007f.toInt(), blendArgb(color1 = Color.RED, color2 = Color.BLUE, ratio = 0.5f))
        Assert.assertEquals(Color.RED, blendArgb(Color.RED, Color.BLUE, -1f))
        Assert.assertEquals(Color.BLUE, blendArgb(Color.RED, Color.BLUE, 2f))
    }

    @Test
    fun deprecatedBlendDelegatesAndClampsRatio() {
        Assert.assertEquals(0xff7f7f7f.toInt(), mixColorOf(Color.BLACK, Color.WHITE))
        Assert.assertEquals(Color.BLACK, mixColorOf(Color.BLACK, Color.WHITE, 0f))
        Assert.assertEquals(Color.WHITE, mixColorOf(Color.BLACK, Color.WHITE, 1f))
        Assert.assertEquals(Color.BLACK, mixColorOf(Color.BLACK, Color.WHITE, -1f))
        Assert.assertEquals(Color.WHITE, mixColorOf(Color.BLACK, Color.WHITE, 2f))
        Assert.assertEquals(0x7f7f7f7f, mixColorOf(Color.TRANSPARENT, Color.WHITE))
    }
}