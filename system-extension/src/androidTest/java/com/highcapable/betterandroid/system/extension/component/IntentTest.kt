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
package com.highcapable.betterandroid.system.extension.component

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.highcapable.kavaref.extension.classOf
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

/**
 * Checks typed Serializable and Parcelable reads from intents and bundles.
 */
@RunWith(AndroidJUnit4::class)
class IntentTest {

    @Test
    fun serializableRequiresTheRequestedType() {
        val bundle = Bundle().apply { putSerializable("date", Date(1234)) }
        val intent = Intent().putExtras(bundle)

        Assert.assertEquals(Date(1234), intent.getSerializableExtraCompat<Date>("date"))
        Assert.assertEquals(Date(1234), bundle.getSerializableCompat(Date::class.java, "date"))
        Assert.assertNull(intent.getSerializableExtraCompat(String::class.java, "date"))
        Assert.assertNull(bundle.getSerializableCompat<String>("date"))
    }

    @Test
    fun parcelableRequiresTheRequestedType() {
        val bundle = Bundle().apply { putParcelable("uri", Uri.EMPTY) }
        val intent = Intent().putExtras(bundle)

        Assert.assertEquals(Uri.EMPTY, intent.getParcelableExtraCompat(Uri::class.java, "uri"))
        Assert.assertEquals(Uri.EMPTY, bundle.getParcelableCompat<Uri>("uri"))
        Assert.assertNull(intent.getParcelableExtraCompat<Intent>("uri"))
        Assert.assertNull(bundle.getParcelableCompat(Intent::class.java, "uri"))
    }

    @Test
    fun missingKeysReturnNull() {
        val intent = Intent()
        val bundle = Bundle()

        Assert.assertNull(intent.getSerializableExtraCompat<Date>("missing"))
        Assert.assertNull(bundle.getSerializableCompat<Date>("missing"))
        Assert.assertNull(intent.getParcelableExtraCompat<Uri>("missing"))
        Assert.assertNull(bundle.getParcelableCompat<Uri>("missing"))
    }

    @Test
    fun serializableBoxesReifiedTypesAndPreservesExplicitClasses() {
        val bundle = Bundle().apply {
            putInt("count", 42)
            putBoolean("enabled", false)
        }
        val intent = Intent().putExtras(bundle)

        Assert.assertEquals(42, intent.getSerializableExtraCompat<Int>("count"))
        Assert.assertEquals(false, bundle.getSerializableCompat<Boolean>("enabled"))
        Assert.assertEquals(42, bundle.getSerializableCompat(classOf<Int>(primitiveType = false), "count"))
        Assert.assertEquals(false, intent.getSerializableExtraCompat(classOf<Boolean>(primitiveType = false), "enabled"))
        Assert.assertNull(bundle.getSerializableCompat(classOf<Int>(), "count"))
        Assert.assertNull(intent.getSerializableExtraCompat(classOf<Boolean>(), "enabled"))
    }
}