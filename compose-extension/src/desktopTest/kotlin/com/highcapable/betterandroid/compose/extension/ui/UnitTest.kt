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

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import org.junit.Assert
import org.junit.Test

/**
 * Checks nullable units and compatibility delegates.
 */
class UnitTest {

    @Test
    fun dpPreservesSpecifiedValuesAndRejectsUnspecified() {
        Assert.assertTrue(10.dp == 10.dp.takeOrNull())
        Assert.assertTrue(0.dp == 0.dp.takeOrNull())
        Assert.assertTrue((-5).dp == (-5).dp.takeOrNull())
        Assert.assertNull(Dp.Unspecified.takeOrNull())
        Assert.assertTrue(10.dp == 10.dp.orNull())
        Assert.assertNull(Dp.Unspecified.orNull())
    }

    @Test
    fun dpSizePreservesSpecifiedValuesAndRejectsUnspecified() {
        Assert.assertTrue(DpSize(10.dp, 20.dp) == DpSize(10.dp, 20.dp).takeOrNull())
        Assert.assertTrue(DpSize.Zero == DpSize.Zero.takeOrNull())
        Assert.assertTrue(DpSize((-5).dp, 20.dp) == DpSize((-5).dp, 20.dp).takeOrNull())
        Assert.assertNull(DpSize.Unspecified.takeOrNull())
        Assert.assertTrue(DpSize(10.dp, 20.dp) == DpSize(10.dp, 20.dp).orNull())
        Assert.assertNull(DpSize.Unspecified.orNull())
    }

    @Test
    fun textUnitPreservesSpecifiedValuesAndRejectsUnspecified() {
        Assert.assertTrue(10.sp == 10.sp.takeOrNull())
        Assert.assertTrue(0.sp == 0.sp.takeOrNull())
        Assert.assertTrue((-2).em == (-2).em.takeOrNull())
        Assert.assertNull(TextUnit.Unspecified.takeOrNull())
        Assert.assertTrue(10.sp == 10.sp.orNull())
        Assert.assertNull(TextUnit.Unspecified.orNull())
    }

    @Test
    fun sizePreservesSpecifiedValuesAndRejectsUnspecified() {
        Assert.assertTrue(Size(10f, 20f) == Size(10f, 20f).takeOrNull())
        Assert.assertTrue(Size.Zero == Size.Zero.takeOrNull())
        Assert.assertTrue(Size(-5f, 20f) == Size(-5f, 20f).takeOrNull())
        Assert.assertNull(Size.Unspecified.takeOrNull())
        Assert.assertTrue(Size(10f, 20f) == Size(10f, 20f).orNull())
        Assert.assertNull(Size.Unspecified.orNull())
    }

    @Test
    fun offsetPreservesSpecifiedValuesAndRejectsUnspecified() {
        Assert.assertTrue(Offset(10f, 20f) == Offset(10f, 20f).takeOrNull())
        Assert.assertTrue(Offset.Zero == Offset.Zero.takeOrNull())
        Assert.assertTrue(Offset(-5f, 20f) == Offset(-5f, 20f).takeOrNull())
        Assert.assertNull(Offset.Unspecified.takeOrNull())
        Assert.assertTrue(Offset(10f, 20f) == Offset(10f, 20f).orNull())
        Assert.assertNull(Offset.Unspecified.orNull())
    }

    @Test
    fun dpOffsetPreservesSpecifiedValuesAndRejectsUnspecified() {
        Assert.assertTrue(DpOffset(10.dp, 20.dp) == DpOffset(10.dp, 20.dp).takeOrNull())
        Assert.assertTrue(DpOffset.Zero == DpOffset.Zero.takeOrNull())
        Assert.assertTrue(DpOffset((-5).dp, 20.dp) == DpOffset((-5).dp, 20.dp).takeOrNull())
        Assert.assertNull(DpOffset.Unspecified.takeOrNull())
        Assert.assertTrue(DpOffset(10.dp, 20.dp) == DpOffset(10.dp, 20.dp).orNull())
        Assert.assertNull(DpOffset.Unspecified.orNull())
    }

    @Test
    fun scaleFactorPreservesSpecifiedValuesAndRejectsUnspecified() {
        Assert.assertTrue(ScaleFactor(2f, 3f) == ScaleFactor(2f, 3f).takeOrNull())
        Assert.assertTrue(ScaleFactor(0f, 0f) == ScaleFactor(0f, 0f).takeOrNull())
        Assert.assertTrue(ScaleFactor(-2f, 3f) == ScaleFactor(-2f, 3f).takeOrNull())
        Assert.assertNull(ScaleFactor.Unspecified.takeOrNull())
        Assert.assertTrue(ScaleFactor(2f, 3f) == ScaleFactor(2f, 3f).orNull())
        Assert.assertNull(ScaleFactor.Unspecified.orNull())
    }
}