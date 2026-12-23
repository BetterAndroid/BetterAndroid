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
 * This file is created by fankes on 2025/6/26.
 */
@file:Suppress("unused", "NOTHING_TO_INLINE")

package com.highcapable.betterandroid.system.extension.utils

import android.os.Build
import androidx.annotation.ChecksSdkIntAtLeast

/**
 * Android SDK version tool.
 */
object AndroidVersion {

    /** Android 1.0 (1) */
    const val B = Build.VERSION_CODES.BASE

    /** Android 1.1 (2) */
    const val B_1_1 = Build.VERSION_CODES.BASE_1_1

    /** Android 1.5 (3) */
    const val C = Build.VERSION_CODES.CUPCAKE

    /** Android 1.6 (4) */
    const val D = Build.VERSION_CODES.DONUT

    /** Android 2.0 (5) */
    const val E = Build.VERSION_CODES.ECLAIR

    /** Android 2.0.1 (6) */
    const val E_0_1 = Build.VERSION_CODES.ECLAIR_0_1

    /** Android 2.1 (7) */
    const val E_MR1 = Build.VERSION_CODES.ECLAIR_MR1

    /** Android 2.2 (8) */
    const val FROYO = Build.VERSION_CODES.FROYO

    /** Android 2.3 (9) */
    const val G = Build.VERSION_CODES.GINGERBREAD

    /** Android 2.3.3 (10) */
    const val G_MR1 = Build.VERSION_CODES.GINGERBREAD_MR1

    /** Android 3.0 (11) */
    const val H = Build.VERSION_CODES.HONEYCOMB

    /** Android 3.1 (12) */
    const val H_MR1 = Build.VERSION_CODES.HONEYCOMB_MR1

    /** Android 3.2 (13) */
    const val H_MR2 = Build.VERSION_CODES.HONEYCOMB_MR2

    /** Android 4.0 (14) */
    const val I = Build.VERSION_CODES.ICE_CREAM_SANDWICH

    /** Android 4.03 (15) */
    const val I_MR1 = Build.VERSION_CODES.ICE_CREAM_SANDWICH_MR1

    /** Android 4.1 (16) */
    const val J = Build.VERSION_CODES.JELLY_BEAN

    /** Android 4.2 (17) */
    const val J_MR1 = Build.VERSION_CODES.JELLY_BEAN_MR1

    /** Android 4.3 (18) */
    const val J_MR2 = Build.VERSION_CODES.JELLY_BEAN_MR2

    /** Android 4.4.3、4.4.4 (19) */
    const val K = Build.VERSION_CODES.KITKAT

    /** Android 4.4W (20) */
    const val K_W = Build.VERSION_CODES.KITKAT_WATCH

    /** Android 5.0、5.0.2 (21) */
    const val L = Build.VERSION_CODES.LOLLIPOP

    /** Android 5.1、5.1.1 (22) */
    const val L_MR1 = Build.VERSION_CODES.LOLLIPOP_MR1

    /** Android 6.0、6.0.1 (23) */
    const val M = Build.VERSION_CODES.M

    /** Android 7.0 (24) */
    const val N = Build.VERSION_CODES.N

    /** Android 7.1、7.1.1、7.1.2 (25) */
    const val N_MR1 = Build.VERSION_CODES.N_MR1

    /** Android 8.0 (26) */
    const val O = Build.VERSION_CODES.O

    /** Android 8.1 (27) */
    const val O_MR1 = Build.VERSION_CODES.O_MR1

    /** Android 9 (28) */
    const val P = Build.VERSION_CODES.P

    /** Android 10 (29) */
    const val Q = Build.VERSION_CODES.Q

    /** Android 11 (30) */
    const val R = Build.VERSION_CODES.R

    /** Android 12 (31) */
    const val S = Build.VERSION_CODES.S

    /** Android 12L、12.1 (32) */
    const val S_V2 = Build.VERSION_CODES.S_V2

    /** Android 13 (33) */
    const val T = Build.VERSION_CODES.TIRAMISU

    /** Android 14 (34) */
    const val U = Build.VERSION_CODES.UPSIDE_DOWN_CAKE

    /** Android 15 (35) */
    const val V = Build.VERSION_CODES.VANILLA_ICE_CREAM

    /** Android 16 (36) */
    const val BAKLAVA = Build.VERSION_CODES.BAKLAVA

    /** Android 17 (37) */
    const val CINNAMON_BUN = Build.VERSION_CODES.CINNAMON_BUN

    /**
     * Android full version codes.
     */
    object Full {

        /** Android 1.0 (1.0) */
        const val B = Build.VERSION_CODES_FULL.BASE

        /** Android 1.1 (2.0) */
        const val B_1_1 = Build.VERSION_CODES_FULL.BASE_1_1

        /** Android 1.5 (3.0) */
        const val C = Build.VERSION_CODES_FULL.CUPCAKE

        /** Android 1.6 (4.0) */
        const val D = Build.VERSION_CODES_FULL.DONUT

        /** Android 2.0 (5.0) */
        const val E = Build.VERSION_CODES_FULL.ECLAIR

        /** Android 2.0.1 (6.0) */
        const val E_0_1 = Build.VERSION_CODES_FULL.ECLAIR_0_1

        /** Android 2.1 (7.0) */
        const val E_MR1 = Build.VERSION_CODES_FULL.ECLAIR_MR1

        /** Android 2.2 (8.0) */
        const val FROYO = Build.VERSION_CODES_FULL.FROYO

        /** Android 2.3 (9.0) */
        const val G = Build.VERSION_CODES_FULL.GINGERBREAD

        /** Android 2.3.3 (10.0) */
        const val G_MR1 = Build.VERSION_CODES_FULL.GINGERBREAD_MR1

        /** Android 3.0 (11.0) */
        const val H = Build.VERSION_CODES_FULL.HONEYCOMB

        /** Android 3.1 (12.0) */
        const val H_MR1 = Build.VERSION_CODES_FULL.HONEYCOMB_MR1

        /** Android 3.2 (13.0) */
        const val H_MR2 = Build.VERSION_CODES_FULL.HONEYCOMB_MR2

        /** Android 4.0 (14.0) */
        const val I = Build.VERSION_CODES_FULL.ICE_CREAM_SANDWICH

        /** Android 4.03 (15.0) */
        const val I_MR1 = Build.VERSION_CODES_FULL.ICE_CREAM_SANDWICH_MR1

        /** Android 4.1 (16.0) */
        const val J = Build.VERSION_CODES_FULL.JELLY_BEAN

        /** Android 4.2 (17.0) */
        const val J_MR1 = Build.VERSION_CODES_FULL.JELLY_BEAN_MR1

        /** Android 4.3 (18.0) */
        const val J_MR2 = Build.VERSION_CODES_FULL.JELLY_BEAN_MR2

        /** Android 4.4.3、4.4.4 (19.0) */
        const val K = Build.VERSION_CODES_FULL.KITKAT

        /** Android 4.4W (20.0) */
        const val K_W = Build.VERSION_CODES_FULL.KITKAT_WATCH

        /** Android 5.0、5.0.2 (21.0) */
        const val L = Build.VERSION_CODES_FULL.LOLLIPOP

        /** Android 5.1、5.1.1 (22.0) */
        const val L_MR1 = Build.VERSION_CODES_FULL.LOLLIPOP_MR1

        /** Android 6.0、6.0.1 (23.0) */
        const val M = Build.VERSION_CODES_FULL.M

        /** Android 7.0 (24.0) */
        const val N = Build.VERSION_CODES_FULL.N

        /** Android 7.1、7.1.1、7.1.2 (25.0) */
        const val N_MR1 = Build.VERSION_CODES_FULL.N_MR1

        /** Android 8.0 (26.0) */
        const val O = Build.VERSION_CODES_FULL.O

        /** Android 8.1 (27.0) */
        const val O_MR1 = Build.VERSION_CODES_FULL.O_MR1

        /** Android 9 (28.0) */
        const val P = Build.VERSION_CODES_FULL.P

        /** Android 10 (29.0) */
        const val Q = Build.VERSION_CODES_FULL.Q

        /** Android 11 (30.0) */
        const val R = Build.VERSION_CODES_FULL.R

        /** Android 12 (31.0) */
        const val S = Build.VERSION_CODES_FULL.S

        /** Android 12L、12.1 (32.0) */
        const val S_V2 = Build.VERSION_CODES_FULL.S_V2

        /** Android 13 (33.0) */
        const val T = Build.VERSION_CODES_FULL.TIRAMISU

        /** Android 14 (34.0) */
        const val U = Build.VERSION_CODES_FULL.UPSIDE_DOWN_CAKE

        /** Android 15 (35.0) */
        const val V = Build.VERSION_CODES_FULL.VANILLA_ICE_CREAM

        /** Android 16 (36.0) */
        const val BAKLAVA = Build.VERSION_CODES_FULL.BAKLAVA

        /** Android 16 (36.1) */
        const val BAKLAVA_1 = Build.VERSION_CODES_FULL.BAKLAVA_1

        /** Android 17 (37.0) */
        const val CINNAMON_BUN = Build.VERSION_CODES_FULL.CINNAMON_BUN

        /** Android 17 (37.1) */
        const val CINNAMON_BUN_1 = Build.VERSION_CODES_FULL.CINNAMON_BUN_1

        /** Android 17 (37.2) */
        const val CINNAMON_BUN_2 = Build.VERSION_CODES_FULL.CINNAMON_BUN_2
    }

    /**
     * Android SDK version code multiplier.
     * @see Build.VERSION_CODES_FULL
     */
    @PublishedApi
    @JvmSynthetic
    internal const val CODE_MULTIPLIER = 100_000

    /**
     * Gets the current Android version name.
     *
     * For example Android 12, it will return a string "12".
     * @see Build.VERSION.RELEASE
     * @return [String]
     */
    @JvmStatic
    inline val name get() = Build.VERSION.RELEASE ?: ""

    /**
     * Gets the current Android version code.
     *
     * For example Android 12, it will return an integer 31.
     * @see Build.VERSION.SDK_INT
     * @return [Int]
     */
    @JvmStatic
    @get:JvmName("SDK_INT") // Allows Lint to recognize numeric version comparisons.
    inline val code get() = Build.VERSION.SDK_INT

    /**
     * Gets the current Android full version code.
     *
     * For example Android 12, it will return an integer 3100000.
     * @see Build.VERSION.SDK_INT_FULL
     * @return [Int]
     */
    @JvmStatic
    @get:JvmName("SDK_INT_FULL") // Allows Lint to recognize numeric version comparisons.
    inline val fullCode get() = if (code >= BAKLAVA) Build.VERSION.SDK_INT_FULL else code * CODE_MULTIPLIER

    // region JVM call functions for Java compatibility

    /**
     * Gets the current Android version code. (Java compatibility)
     *
     * For example Android 12, it will return an integer 31.
     * @see code
     * @see Build.VERSION.SDK_INT
     * @return [Int]
     */
    @Suppress("FunctionName")
    @JvmStatic
    @JvmName("getCode")
    inline fun __JVM_CALL_GET_CODE__() = code

    /**
     * Gets the current Android full version code. (Java compatibility)
     *
     * For example Android 12, it will return an integer 3100000.
     * @see fullCode
     * @see Build.VERSION.SDK_INT_FULL
     * @return [Int]
     */
    @Suppress("FunctionName")
    @JvmStatic
    @JvmName("getFullCode")
    inline fun __JVM_CALL_GET_FULL_CODE__() = fullCode

    // endregion

    /**
     * Gets the major SDK version encoded in [fullCode].
     * @see Build.getMajorSdkVersion
     * @param fullCode the full SDK version code.
     * @return [Int]
     */
    @JvmStatic
    @JvmOverloads
    inline fun majorSdk(fullCode: Int = this.fullCode) = if (isAtLeast(BAKLAVA))
        Build.getMajorSdkVersion(fullCode)
    else fullCode / CODE_MULTIPLIER

    /**
     * Gets the minor SDK version encoded in [fullCode].
     * @see Build.getMinorSdkVersion
     * @param fullCode the full SDK version code.
     * @return [Int]
     */
    @JvmStatic
    @JvmOverloads
    inline fun minorSdk(fullCode: Int = this.fullCode) = if (isAtLeast(BAKLAVA))
        Build.getMinorSdkVersion(fullCode)
    else fullCode % CODE_MULTIPLIER

    /**
     * Gets the SDK version encoded in [fullCode] as a "major.minor" string.
     * @param fullCode the full SDK version code.
     * @return [String]
     */
    @JvmStatic
    @JvmOverloads
    inline fun sdkString(fullCode: Int = this.fullCode) = "${majorSdk(fullCode)}.${minorSdk(fullCode)}"

    /**
     * Checks whether the SDK version is at least [target].
     * @param target the major or full SDK version code.
     * @return [Boolean]
     */
    @JvmStatic
    @ChecksSdkIntAtLeast(parameter = 0)
    inline fun isAtLeast(target: Int) = if (target >= Full.B) fullCode >= target else code >= target

    /**
     * The target SDK is required to be [target] or higher than [target] to call [callback].
     * @param target the major or full SDK version code.
     * @param callback callback when the above conditions are met.
     */
    @JvmStatic
    @ChecksSdkIntAtLeast(parameter = 0, lambda = 1)
    inline fun require(target: Int, callback: () -> Unit) {
        if (isAtLeast(target)) callback()
    }

    /**
     * The target SDK is required to be [target] or higher than [target] to call [callback].
     * @see requireOrNull
     * @param target the major or full SDK version code.
     * @param defaultValue the default value when the above conditions are not met.
     * @param callback callback when the above conditions are met.
     * @return [T]
     */
    @JvmStatic
    @ChecksSdkIntAtLeast(parameter = 0, lambda = 2)
    inline fun <T : Any> require(target: Int, defaultValue: T, callback: () -> T): T =
        if (isAtLeast(target)) callback() else defaultValue

    /**
     * The target SDK is required to be [target] or higher than [target] to call [callback].
     * @param target the major or full SDK version code.
     * @param defaultValue the default value when the above conditions are not met.
     * @param callback callback when the above conditions are met.
     * @return [T] or null.
     */
    @JvmStatic
    @ChecksSdkIntAtLeast(parameter = 0, lambda = 2)
    inline fun <T> requireOrNull(target: Int, defaultValue: T?, callback: () -> T?): T? =
        if (isAtLeast(target)) (callback() ?: defaultValue) else defaultValue

    // region Deprecated functions and classes for backward compatibility

    /**
     * The Android SDK version code annotation.
     *
     * - SDK version codes no longer require an annotation.
     */
    @Deprecated(message = "SDK version codes no longer require an annotation.")
    @Retention(AnnotationRetention.SOURCE)
    annotation class SdkInt

    /**
     * Checks whether the version code is less than the target.
     *
     * - Use [code] with `<` instead.
     */
    @Deprecated(message = "Use code instead.", replaceWith = ReplaceWith("code < target"))
    @JvmStatic
    inline fun isLessThan(target: Int) = code < target

    /**
     * Checks whether the version code is at most the target.
     *
     * - Use [code] with `<=` instead.
     */
    @Deprecated(message = "Use code instead.", replaceWith = ReplaceWith("code <= target"))
    @JvmStatic
    inline fun isAtMost(target: Int) = code <= target

    /**
     * Checks whether the version code is greater than the target.
     *
     * - Use [code] with `>` instead.
     */
    @Deprecated(message = "Use code instead.", replaceWith = ReplaceWith("code > target"))
    @JvmStatic
    inline fun isGreaterThan(target: Int) = code > target

    // endregion
}