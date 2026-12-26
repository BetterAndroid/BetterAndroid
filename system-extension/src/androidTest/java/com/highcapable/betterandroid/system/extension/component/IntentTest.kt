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
import android.os.Parcel
import android.os.Parcelable
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.highcapable.kavaref.extension.classOf
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

/**
 * Checks typed Serializable and Parcelable reads from intents.
 */
@RunWith(AndroidJUnit4::class)
class IntentTest {

    @Test
    fun serializableRequiresTheRequestedType() {
        val intent = Intent().putExtra("date", Date(1234))

        Assert.assertEquals(Date(1234), intent.getSerializableExtraCompat<Date>("date"))
        Assert.assertEquals(Date(1234), intent.getSerializableExtraCompat(Date::class.java, "date"))
        Assert.assertNull(intent.getSerializableExtraCompat<String>("date"))
        Assert.assertNull(intent.getSerializableExtraCompat(String::class.java, "date"))
    }

    @Test
    fun parcelableRequiresTheRequestedType() {
        val intent = Intent().putExtra("uri", Uri.EMPTY)

        Assert.assertEquals(Uri.EMPTY, intent.getParcelableExtraCompat<Uri>("uri"))
        Assert.assertEquals(Uri.EMPTY, intent.getParcelableExtraCompat(Uri::class.java, "uri"))
        Assert.assertNull(intent.getParcelableExtraCompat<Intent>("uri"))
        Assert.assertNull(intent.getParcelableExtraCompat(Intent::class.java, "uri"))
    }

    @Test
    fun missingKeysReturnNull() {
        val intent = Intent()

        Assert.assertNull(intent.getSerializableExtraCompat<Date>("missing"))
        Assert.assertNull(intent.getSerializableExtraCompat(Date::class.java, "missing"))
        Assert.assertNull(intent.getParcelableExtraCompat<Uri>("missing"))
        Assert.assertNull(intent.getParcelableExtraCompat(Uri::class.java, "missing"))
    }

    @Test
    fun serializableBoxesReifiedTypesAndPreservesExplicitClasses() {
        val intent = Intent().putExtra("count", 42).putExtra("enabled", false)

        Assert.assertEquals(42, intent.getSerializableExtraCompat<Int>("count"))
        Assert.assertEquals(false, intent.getSerializableExtraCompat<Boolean>("enabled"))
        Assert.assertEquals(42, intent.getSerializableExtraCompat(classOf<Int>(primitiveType = false), "count"))
        Assert.assertEquals(false, intent.getSerializableExtraCompat(classOf<Boolean>(primitiveType = false), "enabled"))
        Assert.assertNull(intent.getSerializableExtraCompat(classOf<Int>(), "count"))
        Assert.assertNull(intent.getSerializableExtraCompat(classOf<Boolean>(), "enabled"))
    }

    @Test
    fun parcelableArraysPreserveValuesAfterParceling() {
        val uri = Uri.parse("content://example/items/42")
        val intent = roundTrip(Intent().putExtra("uris", arrayOf<Parcelable>(Uri.EMPTY, uri)))

        Assert.assertArrayEquals(arrayOf<Parcelable>(Uri.EMPTY, uri), intent.getParcelableArrayExtraCompat<Uri>("uris"))
        Assert.assertArrayEquals(arrayOf<Parcelable>(Uri.EMPTY, uri), intent.getParcelableArrayExtraCompat(Uri::class.java, "uris"))
    }

    @Test
    fun parcelableArrayListsPreserveValuesAfterParceling() {
        val uri = Uri.parse("content://example/items/42")
        val intent = roundTrip(Intent().putParcelableArrayListExtra("uris", arrayListOf(Uri.EMPTY, uri)))

        Assert.assertEquals(listOf(Uri.EMPTY, uri), intent.getParcelableArrayListExtraCompat<Uri>("uris"))
        Assert.assertEquals(listOf(Uri.EMPTY, uri), intent.getParcelableArrayListExtraCompat(Uri::class.java, "uris"))
    }

    @Test
    fun emptyParcelableCollectionsRemainEmpty() {
        val intent = roundTrip(Intent().apply {
            putExtra("array", emptyArray<Parcelable>())
            putParcelableArrayListExtra("list", arrayListOf<Uri>())
        })

        Assert.assertArrayEquals(emptyArray<Parcelable>(), intent.getParcelableArrayExtraCompat<Uri>("array"))
        Assert.assertArrayEquals(emptyArray<Parcelable>(), intent.getParcelableArrayExtraCompat(Uri::class.java, "array"))
        Assert.assertEquals(emptyList<Uri>(), intent.getParcelableArrayListExtraCompat<Uri>("list"))
        Assert.assertEquals(emptyList<Uri>(), intent.getParcelableArrayListExtraCompat(Uri::class.java, "list"))
    }

    @Test
    fun missingAndNullParcelableCollectionsReturnNull() {
        val intent = Intent().apply {
            putExtra("null", null as Array<Parcelable>?)
        }

        for (name in listOf("missing", "null")) {
            Assert.assertNull(intent.getParcelableArrayExtraCompat<Uri>(name))
            Assert.assertNull(intent.getParcelableArrayExtraCompat(Uri::class.java, name))
            Assert.assertNull(intent.getParcelableArrayListExtraCompat<Uri>(name))
            Assert.assertNull(intent.getParcelableArrayListExtraCompat(Uri::class.java, name))
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 34)
    fun unparceledCollectionsRejectWrongElementTypes() {
        val intent = Intent().apply {
            putExtra("array", arrayOf<Parcelable>(Uri.EMPTY))
            putParcelableArrayListExtra("list", arrayListOf(Uri.EMPTY))
        }

        Assert.assertNull(roundTrip(intent).getParcelableArrayExtraCompat<Intent>("array"))
        Assert.assertNull(roundTrip(intent).getParcelableArrayExtraCompat(Intent::class.java, "array"))
        Assert.assertNull(roundTrip(intent).getParcelableArrayListExtraCompat<Intent>("list"))
        Assert.assertNull(roundTrip(intent).getParcelableArrayListExtraCompat(Intent::class.java, "list"))
    }

    private fun roundTrip(intent: Intent): Intent {
        val parcel = Parcel.obtain()
        try {
            intent.writeToParcel(parcel, 0)
            parcel.setDataPosition(0)
            return Intent.CREATOR.createFromParcel(parcel)
        } finally {
            parcel.recycle()
        }
    }
}