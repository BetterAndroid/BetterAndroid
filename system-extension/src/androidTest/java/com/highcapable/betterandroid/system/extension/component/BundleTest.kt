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
 * This file is created by fankes on 2026/12/26.
 */
package com.highcapable.betterandroid.system.extension.component

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Parcel
import android.os.Parcelable
import android.util.SparseArray
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.highcapable.kavaref.extension.classOf
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date

/**
 * Checks typed Serializable and Parcelable reads from bundles.
 */
@RunWith(AndroidJUnit4::class)
class BundleTest {

    @Test
    fun serializableRequiresTheRequestedType() {
        val bundle = Bundle().apply { putSerializable("date", Date(1234)) }

        Assert.assertEquals(Date(1234), bundle.getSerializableCompat<Date>("date"))
        Assert.assertEquals(Date(1234), bundle.getSerializableCompat(Date::class.java, "date"))
        Assert.assertNull(bundle.getSerializableCompat<String>("date"))
        Assert.assertNull(bundle.getSerializableCompat(String::class.java, "date"))
    }

    @Test
    fun parcelableRequiresTheRequestedType() {
        val bundle = Bundle().apply { putParcelable("uri", Uri.EMPTY) }

        Assert.assertEquals(Uri.EMPTY, bundle.getParcelableCompat<Uri>("uri"))
        Assert.assertEquals(Uri.EMPTY, bundle.getParcelableCompat(Uri::class.java, "uri"))
        Assert.assertNull(bundle.getParcelableCompat<Intent>("uri"))
        Assert.assertNull(bundle.getParcelableCompat(Intent::class.java, "uri"))
    }

    @Test
    fun missingKeysReturnNull() {
        val bundle = Bundle()

        Assert.assertNull(bundle.getSerializableCompat<Date>("missing"))
        Assert.assertNull(bundle.getSerializableCompat(Date::class.java, "missing"))
        Assert.assertNull(bundle.getParcelableCompat<Uri>("missing"))
        Assert.assertNull(bundle.getParcelableCompat(Uri::class.java, "missing"))
    }

    @Test
    fun serializableBoxesReifiedTypesAndPreservesExplicitClasses() {
        val bundle = Bundle().apply {
            putInt("count", 42)
            putBoolean("enabled", false)
        }

        Assert.assertEquals(42, bundle.getSerializableCompat<Int>("count"))
        Assert.assertEquals(false, bundle.getSerializableCompat<Boolean>("enabled"))
        Assert.assertEquals(42, bundle.getSerializableCompat(classOf<Int>(primitiveType = false), "count"))
        Assert.assertEquals(false, bundle.getSerializableCompat(classOf<Boolean>(primitiveType = false), "enabled"))
        Assert.assertNull(bundle.getSerializableCompat(classOf<Int>(), "count"))
        Assert.assertNull(bundle.getSerializableCompat(classOf<Boolean>(), "enabled"))
    }

    @Test
    fun parcelableArraysPreserveValuesAfterParceling() {
        val uri = Uri.parse("content://example/items/42")
        val bundle = roundTrip(Bundle().apply { putParcelableArray("uris", arrayOf<Parcelable>(Uri.EMPTY, uri)) })

        Assert.assertArrayEquals(arrayOf<Parcelable>(Uri.EMPTY, uri), bundle.getParcelableArrayCompat<Uri>("uris"))
        Assert.assertArrayEquals(arrayOf<Parcelable>(Uri.EMPTY, uri), bundle.getParcelableArrayCompat(Uri::class.java, "uris"))
    }

    @Test
    fun parcelableArrayListsPreserveValuesAfterParceling() {
        val uri = Uri.parse("content://example/items/42")
        val bundle = roundTrip(Bundle().apply { putParcelableArrayList("uris", arrayListOf(Uri.EMPTY, uri)) })

        Assert.assertEquals(listOf(Uri.EMPTY, uri), bundle.getParcelableArrayListCompat<Uri>("uris"))
        Assert.assertEquals(listOf(Uri.EMPTY, uri), bundle.getParcelableArrayListCompat(Uri::class.java, "uris"))
    }

    @Test
    fun sparseParcelableArraysPreserveKeysAfterParceling() {
        val uri = Uri.parse("content://example/items/42")
        val values = SparseArray<Uri>().apply {
            put(3, Uri.EMPTY)
            put(42, uri)
        }
        val bundle = roundTrip(Bundle().apply { putSparseParcelableArray("uris", values) })

        val reified = bundle.getSparseParcelableArrayCompat<Uri>("uris")
        val explicit = bundle.getSparseParcelableArrayCompat(Uri::class.java, "uris")

        Assert.assertEquals(2, reified?.size())
        Assert.assertEquals(Uri.EMPTY, reified?.get(3))
        Assert.assertEquals(uri, reified?.get(42))
        Assert.assertEquals(2, explicit?.size())
        Assert.assertEquals(Uri.EMPTY, explicit?.get(3))
        Assert.assertEquals(uri, explicit?.get(42))
    }

    @Test
    fun emptyParcelableCollectionsRemainEmpty() {
        val bundle = roundTrip(Bundle().apply {
            putParcelableArray("array", emptyArray<Parcelable>())
            putParcelableArrayList("list", arrayListOf<Uri>())
            putSparseParcelableArray("sparse", SparseArray<Uri>())
        })

        Assert.assertArrayEquals(emptyArray<Parcelable>(), bundle.getParcelableArrayCompat<Uri>("array"))
        Assert.assertArrayEquals(emptyArray<Parcelable>(), bundle.getParcelableArrayCompat(Uri::class.java, "array"))
        Assert.assertEquals(emptyList<Uri>(), bundle.getParcelableArrayListCompat<Uri>("list"))
        Assert.assertEquals(emptyList<Uri>(), bundle.getParcelableArrayListCompat(Uri::class.java, "list"))
        Assert.assertEquals(0, bundle.getSparseParcelableArrayCompat<Uri>("sparse")?.size())
        Assert.assertEquals(0, bundle.getSparseParcelableArrayCompat(Uri::class.java, "sparse")?.size())
    }

    @Test
    fun missingAndNullParcelableCollectionsReturnNull() {
        val bundle = Bundle().apply { putParcelableArray("null", null) }

        for (name in listOf("missing", "null")) {
            Assert.assertNull(bundle.getParcelableArrayCompat<Uri>(name))
            Assert.assertNull(bundle.getParcelableArrayCompat(Uri::class.java, name))
            Assert.assertNull(bundle.getParcelableArrayListCompat<Uri>(name))
            Assert.assertNull(bundle.getParcelableArrayListCompat(Uri::class.java, name))
            Assert.assertNull(bundle.getSparseParcelableArrayCompat<Uri>(name))
            Assert.assertNull(bundle.getSparseParcelableArrayCompat(Uri::class.java, name))
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 34)
    fun unparceledCollectionsRejectWrongElementTypes() {
        val bundle = Bundle().apply {
            putParcelableArray("array", arrayOf<Parcelable>(Uri.EMPTY))
            putParcelableArrayList("list", arrayListOf(Uri.EMPTY))
            putSparseParcelableArray("sparse", SparseArray<Uri>().apply { put(42, Uri.EMPTY) })
        }

        Assert.assertNull(roundTrip(bundle).getParcelableArrayCompat<Intent>("array"))
        Assert.assertNull(roundTrip(bundle).getParcelableArrayCompat(Intent::class.java, "array"))
        Assert.assertNull(roundTrip(bundle).getParcelableArrayListCompat<Intent>("list"))
        Assert.assertNull(roundTrip(bundle).getParcelableArrayListCompat(Intent::class.java, "list"))
        Assert.assertNull(roundTrip(bundle).getSparseParcelableArrayCompat<Intent>("sparse"))
        Assert.assertNull(roundTrip(bundle).getSparseParcelableArrayCompat(Intent::class.java, "sparse"))
    }

    private fun roundTrip(bundle: Bundle): Bundle {
        val parcel = Parcel.obtain()
        try {
            bundle.writeToParcel(parcel, 0)
            parcel.setDataPosition(0)
            return Bundle.CREATOR.createFromParcel(parcel)
        } finally {
            parcel.recycle()
        }
    }
}