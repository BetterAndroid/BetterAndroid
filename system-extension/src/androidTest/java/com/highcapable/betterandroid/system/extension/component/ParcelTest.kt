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

import android.graphics.Point
import android.os.BadParcelableException
import android.os.Bundle
import android.os.Parcel
import android.os.Parcelable
import android.util.SparseArray
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import com.highcapable.betterandroid.system.extension.utils.AndroidVersion
import com.highcapable.kavaref.extension.classOf
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import java.io.Serializable
import java.util.Date

/**
 * Checks compatible Parcel reads, container mutations and Boolean encoding.
 */
@RunWith(AndroidJUnit4::class)
class ParcelTest {

    @Test
    fun singleValuesPreserveParcelableAndSerializableData() = withParcel {
        writeParcelable(Point(3, 42), 0)
        writeSerializable(Date(1234))
        writeSerializable(42)
        writeSerializable(false)
        setDataPosition(0)

        Assert.assertEquals(Point(3, 42), readParcelableCompat<Point>())
        Assert.assertEquals(Date(1234), readSerializableCompat<Date>())
        Assert.assertEquals(42, readSerializableCompat<Int>())
        Assert.assertEquals(false, readSerializableCompat<Boolean>())
        setDataPosition(0)
        Assert.assertEquals(Point(3, 42), readParcelableCompat(classOf<Point>(), loader = classOf<Point>().classLoader))
        Assert.assertEquals(Date(1234), readSerializableCompat(classOf<Date>(), loader = classOf<Date>().classLoader))
        Assert.assertEquals(42, readSerializableCompat(classOf<Int>(primitiveType = false)))
        Assert.assertEquals(false, readSerializableCompat(classOf<Boolean>(primitiveType = false)))
    }

    @Test
    @SdkSuppress(minSdkVersion = AndroidVersion.T)
    fun serializableReadsUseTheSuppliedApplicationClassLoader() = withParcel {
        val loader = classOf<LoaderValue>().classLoader
        writeSerializable(LoaderValue(42))
        setDataPosition(0)

        Assert.assertNotNull(loader)
        Assert.assertEquals(LoaderValue(42), readSerializableCompat<LoaderValue>(loader = loader))
        setDataPosition(0)
        Assert.assertEquals(LoaderValue(42), readSerializableCompat(classOf<LoaderValue>(), loader = loader))
    }

    @Test
    fun encodedNullSingleValuesReturnNull() = withParcel {
        writeParcelable(null, 0)
        writeSerializable(null)
        setDataPosition(0)

        Assert.assertNull(readParcelableCompat<Point>())
        Assert.assertNull(readSerializableCompat<Date>())
        setDataPosition(0)
        Assert.assertNull(readParcelableCompat(classOf<Point>()))
        Assert.assertNull(readSerializableCompat(classOf<Date>()))
    }

    @Test
    fun parcelableTypeMismatchThrowsInsteadOfReturningNull() = withParcel {
        writeParcelable(Point(3, 42), 0)
        setDataPosition(0)

        Assert.assertThrows(classOf<BadParcelableException>()) { readParcelableCompat<Bundle>() }
        setDataPosition(0)
        Assert.assertThrows(classOf<BadParcelableException>()) { readParcelableCompat(classOf<Bundle>()) }
    }

    @Test
    @SdkSuppress(minSdkVersion = AndroidVersion.T)
    fun typedSerializableReadsRejectMismatchesAndExplicitPrimitiveClasses() = withParcel {
        writeSerializable(42)
        setDataPosition(0)

        Assert.assertThrows(classOf<BadParcelableException>()) { readSerializableCompat<String>() }
        setDataPosition(0)
        Assert.assertThrows(classOf<BadParcelableException>()) { readSerializableCompat(classOf<String>()) }
        setDataPosition(0)
        Assert.assertThrows(classOf<BadParcelableException>()) { readSerializableCompat(classOf<Int>()) }
    }

    @Test
    fun generalCollectionsPreserveNullableBoxedPrimitiveElements() = withParcel {
        writeArray(arrayOf(42, null))
        writeList(listOf(false, null, true))
        writeSparseArray(SparseArray<Int?>().apply {
            put(3, 42)
            put(7, null)
        })
        writeMap(mapOf(42 to false, null to true, 7 to null))
        setDataPosition(0)

        Assert.assertArrayEquals(arrayOf<Any?>(42, null), readArrayCompat<Int?>())
        Assert.assertEquals(listOf(false, null, true), readArrayListCompat<Boolean?>())
        val reifiedSparse = readSparseArrayCompat<Int?>()
        val reifiedMap = readHashMapCompat<Int?, Boolean?>()

        Assert.assertEquals(2, reifiedSparse?.size())
        Assert.assertEquals(3, reifiedSparse?.keyAt(0))
        Assert.assertEquals(42, reifiedSparse?.valueAt(0))
        Assert.assertEquals(7, reifiedSparse?.keyAt(1))
        Assert.assertNull(reifiedSparse?.valueAt(1))
        Assert.assertEquals(mapOf(42 to false, null to true, 7 to null), reifiedMap)
        setDataPosition(0)
        Assert.assertArrayEquals(arrayOf<Any?>(42, null), readArrayCompat(classOf<Int>(primitiveType = false)))
        Assert.assertEquals(listOf(false, null, true), readArrayListCompat<Boolean?>(classOf<Boolean>(primitiveType = false)))
        val explicitSparse = readSparseArrayCompat<Int?>(classOf<Int>(primitiveType = false))
        val explicitMap = readHashMapCompat<Int?, Boolean?>(
            classOf<Int>(primitiveType = false),
            classOf<Boolean>(primitiveType = false)
        )

        Assert.assertEquals(2, explicitSparse?.size())
        Assert.assertEquals(3, explicitSparse?.keyAt(0))
        Assert.assertEquals(42, explicitSparse?.valueAt(0))
        Assert.assertEquals(7, explicitSparse?.keyAt(1))
        Assert.assertNull(explicitSparse?.valueAt(1))
        Assert.assertEquals(mapOf(42 to false, null to true, 7 to null), explicitMap)
    }

    @Test
    fun encodedNullGeneralCollectionsReturnNull() = withParcel {
        writeArray(null)
        writeList(null)
        writeSparseArray<Int>(null)
        writeMap(null)
        setDataPosition(0)

        Assert.assertNull(readArrayCompat<Int?>())
        Assert.assertNull(readArrayListCompat<Boolean?>())
        Assert.assertNull(readSparseArrayCompat<Int?>())
        Assert.assertNull(readHashMapCompat<Int?, Boolean?>())
        setDataPosition(0)
        Assert.assertNull(readArrayCompat(classOf<Int>(primitiveType = false)))
        Assert.assertNull(readArrayListCompat(classOf<Boolean>(primitiveType = false)))
        Assert.assertNull(readSparseArrayCompat(classOf<Int>(primitiveType = false)))
        Assert.assertNull(readHashMapCompat(classOf<Int>(primitiveType = false), classOf<Boolean>(primitiveType = false)))
    }

    @Test
    fun emptyGeneralCollectionsRemainEmpty() = withParcel {
        writeArray(emptyArray<Any?>())
        writeList(emptyList<Int>())
        writeSparseArray(SparseArray<Int>())
        writeMap(emptyMap<Int, Boolean>())
        setDataPosition(0)

        Assert.assertArrayEquals(emptyArray<Any?>(), readArrayCompat<Int?>())
        Assert.assertEquals(emptyList<Int?>(), readArrayListCompat<Int?>())
        Assert.assertEquals(0, readSparseArrayCompat<Int?>()?.size())
        Assert.assertEquals(emptyMap<Int?, Boolean?>(), readHashMapCompat<Int?, Boolean?>())
        setDataPosition(0)
        Assert.assertArrayEquals(emptyArray<Any?>(), readArrayCompat(classOf<Int>(primitiveType = false)))
        Assert.assertEquals(emptyList<Int>(), readArrayListCompat(classOf<Int>(primitiveType = false)))
        Assert.assertEquals(0, readSparseArrayCompat(classOf<Int>(primitiveType = false))?.size())
        Assert.assertEquals(
            emptyMap<Int, Boolean>(),
            readHashMapCompat(classOf<Int>(primitiveType = false), classOf<Boolean>(primitiveType = false))
        )
    }

    @Test
    fun listReadsAppendToTheSuppliedContainer() = withParcel {
        writeList(listOf(42, null))
        writeList(null)
        writeList(emptyList<Int>())
        setDataPosition(0)
        val reified = mutableListOf<Any?>("existing")
        val explicit = mutableListOf<Any?>("existing")

        readListCompat<Int?>(reified)
        Assert.assertEquals(listOf("existing", 42, null), reified)
        readListCompat<Int?>(reified)
        readListCompat<Int?>(reified)
        Assert.assertEquals(listOf("existing", 42, null), reified)
        setDataPosition(0)
        readListCompat(explicit, classOf<Int>(primitiveType = false))
        Assert.assertEquals(listOf("existing", 42, null), explicit)
        readListCompat(explicit, classOf<Int>(primitiveType = false))
        readListCompat(explicit, classOf<Int>(primitiveType = false))
        Assert.assertEquals(listOf("existing", 42, null), explicit)
    }

    @Test
    fun mapReadsMergeIntoTheSuppliedContainer() = withParcel {
        writeMap(mapOf(42 to false, null to true, 7 to null))
        writeMap(null)
        writeMap(emptyMap<Int, Boolean>())
        setDataPosition(0)
        val reified = mutableMapOf<Any?, Any?>("existing" to "retained", 42 to true)
        val explicit = mutableMapOf<Any?, Any?>("existing" to "retained", 42 to true)
        val expected = mapOf("existing" to "retained", 42 to false, null to true, 7 to null)

        readMapCompat<Int?, Boolean?>(reified)
        Assert.assertEquals(expected, reified)
        readMapCompat<Int?, Boolean?>(reified)
        readMapCompat<Int?, Boolean?>(reified)
        Assert.assertEquals(expected, reified)
        setDataPosition(0)
        readMapCompat(explicit, classOf<Int>(primitiveType = false), classOf<Boolean>(primitiveType = false))
        Assert.assertEquals(expected, explicit)
        readMapCompat(explicit, classOf<Int>(primitiveType = false), classOf<Boolean>(primitiveType = false))
        readMapCompat(explicit, classOf<Int>(primitiveType = false), classOf<Boolean>(primitiveType = false))
        Assert.assertEquals(expected, explicit)
    }

    @Test
    fun parcelableArraysPreserveValuesNullAndEmptyArrays() {
        for (values in listOf(arrayOf<Parcelable>(Point(3, 42), Point(7, 9)), emptyArray(), null)) {
            withParcel {
                writeParcelableArray(values, 0)
                setDataPosition(0)

                Assert.assertArrayEquals(values, readParcelableArrayTypedCompat<Point>())
                setDataPosition(0)
                Assert.assertArrayEquals(values, readParcelableArrayTypedCompat(classOf<Point>()))
            }
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = AndroidVersion.Q)
    fun parcelableListReadsReplaceAndReturnTheSuppliedContainer() {
        for (values in listOf(listOf(Point(3, 42), Point(7, 9)), emptyList(), null)) {
            withParcel {
                writeParcelableList(values, 0)
                setDataPosition(0)
                val reified = mutableListOf(Point(-1, -1), Point(-2, -2), Point(-3, -3))
                val explicit = mutableListOf(Point(-1, -1), Point(-2, -2), Point(-3, -3))

                Assert.assertSame(reified, readParcelableListCompat(reified))
                Assert.assertEquals(values.orEmpty(), reified)
                setDataPosition(0)
                Assert.assertSame(explicit, readParcelableListCompat(explicit, classOf<Point>()))
                Assert.assertEquals(values.orEmpty(), explicit)
            }
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = AndroidVersion.R)
    fun parcelableCreatorsReadCreatorProtocolWithoutConsumingThePayload() = withParcel {
        val point = Point(3, 42)
        writeParcelableCreator(point)
        point.writeToParcel(this, 0)
        writeString(null)
        setDataPosition(0)

        val reified = readParcelableCreatorCompat<Point>()

        Assert.assertNotNull(reified)
        Assert.assertEquals(Point(3, 42), reified?.createFromParcel(this))
        Assert.assertNull(readParcelableCreatorCompat<Point>())
        setDataPosition(0)
        val explicit = readParcelableCreatorCompat(classOf<Point>(), loader = classOf<Point>().classLoader)

        Assert.assertNotNull(explicit)
        Assert.assertEquals(Point(3, 42), explicit?.createFromParcel(this))
        Assert.assertNull(readParcelableCreatorCompat(classOf<Point>()))
    }

    @Test
    fun booleansUseIntEncodingAndTreatEveryNonzeroIntAsTrue() = withParcel {
        writeBooleanCompat(false)
        writeBooleanCompat(true)
        writeInt(-7)
        writeInt(0)
        setDataPosition(0)

        Assert.assertEquals(0, readInt())
        Assert.assertEquals(1, readInt())
        setDataPosition(0)
        Assert.assertFalse(readBooleanCompat())
        Assert.assertTrue(readBooleanCompat())
        Assert.assertTrue(readBooleanCompat())
        Assert.assertFalse(readBooleanCompat())
    }

    @Test
    @SdkSuppress(minSdkVersion = AndroidVersion.U)
    fun typedGeneralCollectionReadsRejectWrongElementTypes() {
        withParcel {
            writeArray(arrayOf(42))
            setDataPosition(0)

            Assert.assertThrows(classOf<BadParcelableException>()) { readArrayCompat<String>() }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) { readArrayCompat(classOf<String>()) }
        }
        withParcel {
            writeList(listOf(42))
            setDataPosition(0)

            Assert.assertThrows(classOf<BadParcelableException>()) { readArrayListCompat<String>() }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) { readArrayListCompat(classOf<String>()) }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) { readListCompat<String>(mutableListOf()) }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) { readListCompat(mutableListOf(), classOf<String>()) }
        }
        withParcel {
            writeSparseArray(SparseArray<Int>().apply { put(3, 42) })
            setDataPosition(0)

            Assert.assertThrows(classOf<BadParcelableException>()) { readSparseArrayCompat<String>() }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) { readSparseArrayCompat(classOf<String>()) }
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = AndroidVersion.U)
    fun typedMapReadsRejectWrongKeyAndValueTypes() {
        withParcel {
            writeMap(mapOf(42 to true))
            setDataPosition(0)

            Assert.assertThrows(classOf<BadParcelableException>()) { readHashMapCompat<String, Boolean>() }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) {
                readHashMapCompat(classOf<String>(), classOf<Boolean>(primitiveType = false))
            }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) { readMapCompat<String, Boolean>(mutableMapOf()) }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) {
                readMapCompat(mutableMapOf(), classOf<String>(), classOf<Boolean>(primitiveType = false))
            }
        }
        withParcel {
            writeMap(mapOf(42 to true))
            setDataPosition(0)

            Assert.assertThrows(classOf<BadParcelableException>()) { readHashMapCompat<Int, String>() }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) {
                readHashMapCompat(classOf<Int>(primitiveType = false), classOf<String>())
            }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) { readMapCompat<Int, String>(mutableMapOf()) }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) {
                readMapCompat(mutableMapOf(), classOf<Int>(primitiveType = false), classOf<String>())
            }
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = AndroidVersion.U)
    fun typedParcelableCollectionsAndCreatorsRejectWrongTypes() {
        withParcel {
            writeParcelableArray(arrayOf<Parcelable>(Point(3, 42)), 0)
            setDataPosition(0)

            Assert.assertThrows(classOf<BadParcelableException>()) { readParcelableArrayTypedCompat<Bundle>() }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) { readParcelableArrayTypedCompat(classOf<Bundle>()) }
        }
        withParcel {
            writeParcelableList(listOf(Point(3, 42)), 0)
            setDataPosition(0)

            Assert.assertThrows(classOf<BadParcelableException>()) { readParcelableListCompat(mutableListOf<Bundle>()) }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) {
                readParcelableListCompat(mutableListOf(), classOf<Bundle>())
            }
        }
        withParcel {
            writeParcelableCreator(Point(3, 42))
            setDataPosition(0)

            Assert.assertThrows(classOf<BadParcelableException>()) { readParcelableCreatorCompat<Bundle>() }
            setDataPosition(0)
            Assert.assertThrows(classOf<BadParcelableException>()) { readParcelableCreatorCompat(classOf<Bundle>()) }
        }
    }

    private data class LoaderValue(val count: Int) : Serializable

    private fun withParcel(block: Parcel.() -> Unit) {
        val parcel = Parcel.obtain()
        try {
            parcel.block()
        } finally {
            parcel.recycle()
        }
    }
}