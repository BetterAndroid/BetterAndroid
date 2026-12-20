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
 * This file is created by fankes on 2026/12/20.
 */
package com.highcapable.betterandroid.ui.extension.component.base

import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.highcapable.betterandroid.ui.extension.test.R
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks typed drawable loading from a context.
 */
@RunWith(AndroidJUnit4::class)
class ResourcesTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun drawableRetainsRequestedSubtype() {
        val drawable = context.getDrawableCompat<ColorDrawable>(R.drawable.test_color_drawable)

        Assert.assertEquals(0xff123456.toInt(), drawable.color)
    }

    @Test
    fun drawableRejectsMismatchedSubtype() {
        Assert.assertThrows(IllegalStateException::class.java) {
            context.getDrawableCompat<BitmapDrawable>(R.drawable.test_color_drawable)
        }
    }
}