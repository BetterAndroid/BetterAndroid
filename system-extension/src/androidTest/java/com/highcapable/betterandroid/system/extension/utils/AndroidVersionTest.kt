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
 * This file is created by fankes on 2026/12/22.
 */
@file:Suppress("DEPRECATION")

package com.highcapable.betterandroid.system.extension.utils

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks SDK comparison boundaries and conditional callback results.
 */
@RunWith(AndroidJUnit4::class)
class AndroidVersionTest {

    @Test
    fun comparisonsIncludeOnlyTheirDeclaredBoundaries() {
        val current = Build.VERSION.SDK_INT

        Assert.assertTrue(AndroidVersion.isAtLeast(current - 1))
        Assert.assertTrue(AndroidVersion.isAtLeast(current))
        Assert.assertFalse(AndroidVersion.isAtLeast(current + 1))
        Assert.assertFalse(AndroidVersion.isLessThan(current - 1))
        Assert.assertFalse(AndroidVersion.isLessThan(current))
        Assert.assertTrue(AndroidVersion.isLessThan(current + 1))
        Assert.assertFalse(AndroidVersion.isAtMost(current - 1))
        Assert.assertTrue(AndroidVersion.isAtMost(current))
        Assert.assertTrue(AndroidVersion.isAtMost(current + 1))
        Assert.assertTrue(AndroidVersion.isGreaterThan(current - 1))
        Assert.assertFalse(AndroidVersion.isGreaterThan(current))
        Assert.assertFalse(AndroidVersion.isGreaterThan(current + 1))
    }

    @Test
    fun unitCallbackRunsOnlyAtOrAboveTarget() {
        val current = Build.VERSION.SDK_INT
        val calls = mutableListOf<String>()

        AndroidVersion.require(current - 1) { calls += "below" }
        AndroidVersion.require(current) { calls += "equal" }
        AndroidVersion.require(current + 1) { calls += "above" }

        Assert.assertEquals(listOf("below", "equal"), calls)
    }

    @Test
    fun valueCallbackSelectsResultOrDefaultWithoutRunningSkippedCallback() {
        val current = Build.VERSION.SDK_INT
        var calls = 0

        val accepted = AndroidVersion.require(current, "default") {
            calls += 1
            "value"
        }
        val rejected = AndroidVersion.require(current + 1, "default") {
            calls += 1
            "unexpected"
        }

        Assert.assertEquals("value", accepted)
        Assert.assertEquals("default", rejected)
        Assert.assertEquals(1, calls)
    }

    @Test
    fun nullableCallbackPreservesFallbackAndNullDefault() {
        val current = Build.VERSION.SDK_INT
        var calls = 0

        val accepted = AndroidVersion.requireOrNull(current, "default") {
            calls += 1
            "value"
        }
        val fallback = AndroidVersion.requireOrNull(current, "default") {
            calls += 1
            null
        }
        val nullable = AndroidVersion.requireOrNull<String>(current, null) {
            calls += 1
            null
        }
        val rejected = AndroidVersion.requireOrNull(current + 1, "default") {
            calls += 1
            "unexpected"
        }
        val rejectedNull = AndroidVersion.requireOrNull(current + 1, null) {
            calls += 1
            "unexpected"
        }

        Assert.assertEquals("value", accepted)
        Assert.assertEquals("default", fallback)
        Assert.assertNull(nullable)
        Assert.assertEquals("default", rejected)
        Assert.assertNull(rejectedNull)
        Assert.assertEquals(3, calls)
    }
}