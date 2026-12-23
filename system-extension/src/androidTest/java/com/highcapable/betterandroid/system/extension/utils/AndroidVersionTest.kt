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
import org.junit.Assume
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks SDK version extraction, comparison boundaries and conditional callback results.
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

    @Test
    fun fullCodeMatchesPlatformVersion() {
        if (Build.VERSION.SDK_INT >= 36) {
            Assert.assertEquals(Build.VERSION.SDK_INT_FULL, AndroidVersion.fullCode)
        } else {
            when (Build.VERSION.SDK_INT) {
                21 -> Assert.assertEquals(2100000, AndroidVersion.fullCode)
                22 -> Assert.assertEquals(2200000, AndroidVersion.fullCode)
                23 -> Assert.assertEquals(2300000, AndroidVersion.fullCode)
                24 -> Assert.assertEquals(2400000, AndroidVersion.fullCode)
                25 -> Assert.assertEquals(2500000, AndroidVersion.fullCode)
                26 -> Assert.assertEquals(2600000, AndroidVersion.fullCode)
                27 -> Assert.assertEquals(2700000, AndroidVersion.fullCode)
                28 -> Assert.assertEquals(2800000, AndroidVersion.fullCode)
                29 -> Assert.assertEquals(2900000, AndroidVersion.fullCode)
                30 -> Assert.assertEquals(3000000, AndroidVersion.fullCode)
                31 -> Assert.assertEquals(3100000, AndroidVersion.fullCode)
                32 -> Assert.assertEquals(3200000, AndroidVersion.fullCode)
                33 -> Assert.assertEquals(3300000, AndroidVersion.fullCode)
                34 -> Assert.assertEquals(3400000, AndroidVersion.fullCode)
                35 -> Assert.assertEquals(3500000, AndroidVersion.fullCode)
            }
        }
    }

    @Test
    fun majorSdkExtractsTheSuppliedFullCode() {
        Assert.assertEquals(1, AndroidVersion.majorSdk(AndroidVersion.Full.B))
        Assert.assertEquals(22, AndroidVersion.majorSdk(AndroidVersion.Full.L_MR1))
        Assert.assertEquals(35, AndroidVersion.majorSdk(AndroidVersion.Full.V))
        Assert.assertEquals(36, AndroidVersion.majorSdk(AndroidVersion.Full.BAKLAVA_1))
        Assert.assertEquals(37, AndroidVersion.majorSdk(AndroidVersion.Full.CINNAMON_BUN_2))
    }

    @Test
    fun minorSdkExtractsTheSuppliedFullCode() {
        Assert.assertEquals(0, AndroidVersion.minorSdk(AndroidVersion.Full.B))
        Assert.assertEquals(0, AndroidVersion.minorSdk(AndroidVersion.Full.L_MR1))
        Assert.assertEquals(0, AndroidVersion.minorSdk(AndroidVersion.Full.V))
        Assert.assertEquals(0, AndroidVersion.minorSdk(AndroidVersion.Full.BAKLAVA))
        Assert.assertEquals(1, AndroidVersion.minorSdk(AndroidVersion.Full.BAKLAVA_1))
        Assert.assertEquals(1, AndroidVersion.minorSdk(AndroidVersion.Full.CINNAMON_BUN_1))
        Assert.assertEquals(2, AndroidVersion.minorSdk(AndroidVersion.Full.CINNAMON_BUN_2))
    }

    @Test
    fun sdkVersionExtractionDefaultsToTheCurrentDevice() {
        Assert.assertEquals(Build.VERSION.SDK_INT, AndroidVersion.majorSdk())
        if (Build.VERSION.SDK_INT >= 36) {
            Assert.assertEquals(Build.getMinorSdkVersion(Build.VERSION.SDK_INT_FULL), AndroidVersion.minorSdk())
        } else {
            Assert.assertEquals(0, AndroidVersion.minorSdk())
        }
    }

    @Test
    fun sdkStringFormatsTheSuppliedFullCode() {
        Assert.assertEquals("35.0", AndroidVersion.sdkString(AndroidVersion.Full.V))
        Assert.assertEquals("36.0", AndroidVersion.sdkString(AndroidVersion.Full.BAKLAVA))
        Assert.assertEquals("36.1", AndroidVersion.sdkString(AndroidVersion.Full.BAKLAVA_1))
        Assert.assertEquals("37.2", AndroidVersion.sdkString(AndroidVersion.Full.CINNAMON_BUN_2))
        Assert.assertEquals("37.10", AndroidVersion.sdkString(3700010))
    }

    @Test
    fun sdkStringDefaultsToTheCurrentDevice() {
        val major = Build.VERSION.SDK_INT
        val minor = if (Build.VERSION.SDK_INT >= 36) Build.getMinorSdkVersion(Build.VERSION.SDK_INT_FULL) else 0
        val expected = "$major.$minor"

        Assert.assertEquals(expected, AndroidVersion.sdkString())
    }

    @Test
    fun fullComparisonsIncludeOnlyTheirDeclaredBoundaries() {
        val current = AndroidVersion.fullCode

        Assert.assertTrue(AndroidVersion.isAtLeast(current - 1))
        Assert.assertTrue(AndroidVersion.isAtLeast(current))
        Assert.assertFalse(AndroidVersion.isAtLeast(current + 1))
    }

    @Test
    fun majorAndMinorTargetsRemainDistinct() {
        Assume.assumeTrue(Build.VERSION.SDK_INT == 36)

        Assert.assertTrue(AndroidVersion.isAtLeast(AndroidVersion.BAKLAVA))
        Assert.assertTrue(AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA))

        val expected = Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1
        val actual = AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1)

        Assert.assertEquals(expected, actual)
    }

    @Test
    fun fullCallbacksPreserveResultsAndEvaluationOrder() {
        val current = AndroidVersion.fullCode
        val events = mutableListOf<String>()

        AndroidVersion.require(current) { events += "unit" }
        AndroidVersion.require(current + 1) { events += "unexpected" }
        val accepted = AndroidVersion.require(current, run {
            events += "default"
            "default"
        }) {
            events += "value"
            "accepted"
        }
        val rejected = AndroidVersion.require(current + 1, "default") {
            events += "unexpected"
            "rejected"
        }
        val fallback = AndroidVersion.requireOrNull(current, "fallback") {
            events += "nullable"
            null
        }
        val nullable = AndroidVersion.requireOrNull<String>(current, null) { null }
        val nullableValue = AndroidVersion.requireOrNull(current, "default") { "value" }
        val rejectedNull = AndroidVersion.requireOrNull(current + 1, null) {
            events += "unexpected"
            "rejected"
        }

        Assert.assertEquals("accepted", accepted)
        Assert.assertEquals("default", rejected)
        Assert.assertEquals("fallback", fallback)
        Assert.assertNull(nullable)
        Assert.assertEquals("value", nullableValue)
        Assert.assertNull(rejectedNull)
        Assert.assertEquals(listOf("unit", "default", "value", "nullable"), events)
    }

    @Test
    fun fullCallbackExceptionsPropagate() {
        val expected = IllegalStateException("callback")
        var actual: IllegalStateException? = null

        try {
            AndroidVersion.require(AndroidVersion.fullCode) { throw expected }
        } catch (exception: IllegalStateException) {
            actual = exception
        }

        Assert.assertSame(expected, actual)
    }
}