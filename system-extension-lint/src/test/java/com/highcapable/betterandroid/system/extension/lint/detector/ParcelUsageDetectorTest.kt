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
package com.highcapable.betterandroid.system.extension.lint.detector

import com.android.tools.lint.checks.infrastructure.TestFiles
import com.android.tools.lint.detector.api.Severity
import com.highcapable.betterandroid.system.extension.lint.detector.fixture.ComponentUsageTestFiles
import org.junit.Test

/**
 * Checks parcel fixes, evaluation order and platform boundaries.
 */
class ParcelUsageDetectorTest {

    @Test
    fun booleanFixHasExactRangeAndImport() {
        ComponentUsageTestFiles.lint(
            ParcelUsageDetector.ISSUE,
            TestFiles.kotlin(
                "src/test/Exact.kt",
                """
                package test
                import android.os.Parcel
                import androidx.core.os.ParcelCompat
                fun read(p: Parcel) = ParcelCompat.readBoolean(p)
                """.trimIndent()
            )
        ).run().expectCount(1, Severity.INFORMATIONAL).expectFixDiffs(
            """
            Fix for src/test/Exact.kt line 4: Replace with 'readBooleanCompat':
            @@ -4 +4,2 @@
            -fun read(p: Parcel) = ParcelCompat.readBoolean(p)
            +import com.highcapable.betterandroid.system.extension.component.readBooleanCompat
            +fun read(p: Parcel) = (p).readBooleanCompat()
            """
        )
    }

    @Test
    fun allCompatFamilies() {
        ComponentUsageTestFiles.checkFixes(
            ParcelUsageDetector.ISSUE,
            """
            fun test(p: Parcel, loader: ClassLoader?, type: Class<Foo>, list: MutableList<Foo>, map: MutableMap<String, Foo>) {
                ParcelCompat.readParcelable(p, loader, type)
                ParcelCompat.readSerializable(p, loader, type)
                ParcelCompat.readArray(p, loader, type)
                ParcelCompat.readArrayList<Foo>(p, loader, type)
                ParcelCompat.readSparseArray<Foo>(p, loader, type)
                ParcelCompat.readHashMap<String, Foo>(p, loader, String::class.java, type)
                ParcelCompat.readList(p, list, loader, type)
                ParcelCompat.readMap(p, map, loader, String::class.java, type)
                ParcelCompat.readParcelableArrayTyped(p, loader, type)
                ParcelCompat.readParcelableList(p, list, loader, type)
                ParcelCompat.readParcelableCreator(p, loader, type)
                ParcelCompat.readBoolean(p)
                ParcelCompat.writeBoolean(p, true)
            }
            """.trimIndent(),
            13,
            "readParcelableCompat(loader = loader, type = type)",
            "readArrayCompat",
            "readArrayListCompat<Foo>",
            "readSparseArrayCompat<Foo>",
            "readHashMapCompat<String, Foo>",
            "readListCompat(outVal = list, loader = loader, type = type)",
            "readMapCompat",
            "readParcelableArrayTypedCompat",
            "readParcelableListCompat(list = list, loader = loader, type = type)",
            "readParcelableCreatorCompat",
            "readBooleanCompat()",
            "writeBooleanCompat(value = true)"
        )
    }

    @Test
    fun sourceEvaluationOrderAndPrimitiveToken() {
        ComponentUsageTestFiles.checkFixes(
            ParcelUsageDetector.ISSUE,
            """
            fun parcel(): Parcel = TODO()
            fun output(): MutableMap<String, Foo> = TODO()
            fun loader(): ClassLoader? = TODO()
            fun key(): Class<String> = TODO()
            fun value(): Class<Foo> = TODO()
            fun test(p: Parcel) {
                ParcelCompat.readMap<String, Foo>(parcel(), output(), loader(), key(), value())
                ParcelCompat.readSerializable(p, null, Int::class.javaPrimitiveType!!)
            }
            """.trimIndent(),
            2,
            "readMapCompat<String, Foo>(outVal = output(), loader = loader(), keyType = key(), valueType = value())",
            "type = Int::class.javaPrimitiveType!!"
        )
    }

    @Test
    fun typedPlatformFamilies() {
        ComponentUsageTestFiles.checkFixes(
            ParcelUsageDetector.ISSUE,
            """
            fun test(p: Parcel, loader: ClassLoader?, type: Class<Foo>, list: MutableList<Foo>, map: MutableMap<String, Foo>) {
                p.readParcelable(loader, type)
                p.readSerializable(loader, type)
                p.readArrayList(loader, type)
                p.readSparseArray(loader, type)
                p.readHashMap(loader, String::class.java, type)
                p.readList(list, loader, type)
                p.readMap(map, loader, String::class.java, type)
                p.readParcelableList(list, loader, type)
                p.readParcelableCreator(loader, type)
            }
            """.trimIndent(),
            9,
            "readParcelableCompat",
            "readSerializableCompat",
            "readArrayListCompat",
            "readSparseArrayCompat",
            "readHashMapCompat",
            "readListCompat",
            "readMapCompat",
            "readParcelableListCompat",
            "readParcelableCreatorCompat",
            minSdk = 34
        )
    }

    @Test
    fun typedArraysKeepResultType() {
        ComponentUsageTestFiles.checkFixes(
            ParcelUsageDetector.ISSUE,
            """
            fun test(p: Parcel, loader: ClassLoader?, type: Class<Foo>) {
                val a: Array<Foo>? = p.readArray(loader, type)
                val b: Array<Foo>? = p.readParcelableArray(loader, type)
            }
            """.trimIndent(),
            2,
            "readArrayCompat",
            "readParcelableArrayTypedCompat",
            "as Array<Foo>?",
            minSdk = 34
        )
    }

    @Test
    fun serializableHasApi33Boundary() {
        ComponentUsageTestFiles.checkFixes(
            ParcelUsageDetector.ISSUE,
            """
            fun test(p: Parcel, type: Class<Foo>) {
                if (AndroidVersion.isAtLeast(AndroidVersion.T)) p.readSerializable(null, type)
            }
            """.trimIndent(),
            1,
            "readSerializableCompat(loader = null, type = type)"
        )
    }

    @Test
    fun nestedPrimitiveArrayKeepsConcreteContract() {
        ComponentUsageTestFiles.checkFixes(
            ParcelUsageDetector.ISSUE,
            """
            fun test(p: Parcel): Array<IntArray>? = p.readArray(null, IntArray::class.java)
            """.trimIndent(),
            1,
            "readArrayCompat(loader = null, type = IntArray::class.java)",
            "as Array<IntArray>?",
            minSdk = 34
        )
    }

    @Test
    fun nullableArrayElementTypeIsNotErased() {
        ComponentUsageTestFiles.checkFixes(
            ParcelUsageDetector.ISSUE,
            """
            fun test(p: Parcel): Array<Foo?>? = p.readArray<Foo?>(null, Foo::class.java)
            """.trimIndent(),
            1,
            "readArrayCompat<Foo?>(loader = null, type = Foo::class.java)",
            "as Array<Foo?>?",
            minSdk = 34
        )
    }

    @Test
    fun noProtocolOrDeprecatedMigration() {
        ComponentUsageTestFiles.lint(
            ParcelUsageDetector.ISSUE,
            ComponentUsageTestFiles.source("""
            fun test(p: Parcel, list: MutableList<Foo>, type: Class<Foo>) {
                p.readParcelable(null, type)
                p.readList(list, null, type)
                p.readInt()
                p.writeInt(1)
                ParcelCompat.readParcelableArray<Foo>(p, null, type)
            }
            """.trimIndent())
        ).run().expectCount(2, Severity.INFORMATIONAL)
            .expectContains("Consider using Parcel.readParcelableCompat()")
            .expectContains("Consider using Parcel.readListCompat()")
            .expectFixDiffs("")
    }
}