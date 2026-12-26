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
 * Checks bundle suggestions, direct generic targets and restricted fixes.
 */
class BundleUsageDetectorTest {

    @Test
    fun compatFamilies() {
        ComponentUsageTestFiles.checkFixes(
            BundleUsageDetector.ISSUE,
            """
            fun test(b: Bundle, type: Class<Foo>) {
                BundleCompat.getParcelable(b, "p", type)
                BundleCompat.getSerializable(b, "s", type)
                BundleCompat.getParcelableArray(b, "a", type)
                BundleCompat.getParcelableArrayList<Foo>(b, "l", type)
                BundleCompat.getSparseParcelableArray<Foo>(b, "sp", type)
            }
            """.trimIndent(),
            5,
            "getParcelableCompat(name = \"p\", type = type)",
            "getSerializableCompat(name = \"s\", type = type)",
            "getParcelableArrayCompat(name = \"a\", type = type)",
            "getParcelableArrayListCompat<Foo>",
            "getSparseParcelableArrayCompat<Foo>"
        )
    }

    @Test
    fun legacyCastsUseTheirConcreteTarget() {
        ComponentUsageTestFiles.checkFixes(
            BundleUsageDetector.ISSUE,
            """
            fun test(b: Bundle) {
                val a = b.getParcelable<Parcelable>("a") as Foo
                val safe = b.getParcelable<Parcelable>("b") as? Foo
                val c = b.getParcelable<Foo>("c")!!
                val d = b.getSerializable("d") as Foo
                val e = b.getSerializable("e") as? Foo
            }
            """.trimIndent(),
            5,
            "getParcelableCompat<Foo>(\"a\")!!",
            "getParcelableCompat<Foo>(\"b\")",
            "getParcelableCompat<Foo>(\"c\")!!",
            "getSerializableCompat<Foo>(\"d\")!!",
            "getSerializableCompat<Foo>(\"e\")"
        )
    }

    @Test
    fun legacyNullableCastsAndMissingClassTokensAreOnlyReported() {
        ComponentUsageTestFiles.lint(
            BundleUsageDetector.ISSUE,
            ComponentUsageTestFiles.source("""
            interface Other
            typealias Maybe = Foo?
            fun <T : Parcelable> test(b: Bundle): T? {
                val a = b.getParcelable<Parcelable>("a") as Foo?
                val safe = b.getSerializable("b") as Foo?
                val c: Foo? = b.getParcelable<Foo>("c")
                val d: Foo? = b.getParcelable<Foo?>("d")
                val e = b.getParcelable<Parcelable>("e") as? Other
                val alias = b.getParcelable<Parcelable>("alias") as Maybe
                val nullableAlias = b.getParcelable<Parcelable>("nullable-alias") as? Maybe?
                return b.getParcelable<T>("generic")
            }
            inline fun <reified T : Parcelable?> nullableBound(b: Bundle): T = b.getParcelable<T>("nullable-bound")!!
            """.trimIndent())
        ).run().expectCount(9, Severity.INFORMATIONAL).expectFixDiffs("")
    }

    @Test
    fun legacyGenericTargetsAndSafeReceiverStayDirect() {
        ComponentUsageTestFiles.checkFixes(
            BundleUsageDetector.ISSUE,
            """
            abstract class Box<T> : Parcelable, Serializable
            fun test(b: Bundle?) {
                val a = (b?.getParcelable<Parcelable>("a") as? Box<String?>)!!
                val required = b?.getSerializable("b") as Box<List<Box<String?>>>
            }
            inline fun <reified T : Parcelable> generic(value: Bundle): T = value.getParcelable<T>("generic")!!
            fun <T> nested(value: Bundle) = value.getParcelable<Parcelable>("nested") as? Box<List<T?>>
            """.trimIndent(),
            4,
            "?.getParcelableCompat<Box<String?>>(\"a\")",
            "?.getSerializableCompat<Box<List<Box<String?>>>>(\"b\")!!",
            "getParcelableCompat<T>(\"generic\")!!",
            "getParcelableCompat<Box<List<T?>>>(\"nested\")"
        )
    }

    @Test
    fun legacyCastTargetOverridesOldGenericAndPreservesComments() {
        ComponentUsageTestFiles.checkFixes(
            BundleUsageDetector.ISSUE,
            """
            fun test(b: Bundle) = (b.getParcelable<Bar>(/* key */ "target")) as? Foo
            """.trimIndent(),
            1,
            "getParcelableCompat<Foo>(/* key */ \"target\")"
        )
    }

    @Test
    fun smartCastKeyAndDynamicClass() {
        ComponentUsageTestFiles.checkFixes(
            BundleUsageDetector.ISSUE,
            """
            fun test(b: Bundle, key: String?, type: Class<Foo>) {
                if (key != null) BundleCompat.getParcelable(b, key, type)
            }
            """.trimIndent(),
            1,
            "getParcelableCompat(name = key, type = type)"
        )
    }

    @Test
    fun unsupportedNullableKeyAndInvariantContainers() {
        ComponentUsageTestFiles.lint(
            BundleUsageDetector.ISSUE,
            ComponentUsageTestFiles.source("""
            fun test(b: Bundle, key: String?, type: Class<Bar>, any: Class<Any>) {
                BundleCompat.getParcelable(b, key, type)
                BundleCompat.getParcelable(b, "any", any)
                BundleCompat.getParcelableArrayList<Parcelable>(b, "list", type)
                BundleCompat.getSparseParcelableArray<Parcelable>(b, "sparse", type)
            }
            """.trimIndent())
        ).run().expectCount(4, Severity.INFORMATIONAL)
            .expectContains("Consider using Bundle.getParcelableCompat()")
            .expectContains("Consider using Bundle.getParcelableArrayListCompat()")
            .expectContains("Consider using Bundle.getSparseParcelableArrayCompat()")
            .expectFixDiffs("")
    }

    @Test
    fun platformArrayAndSafeCall() {
        ComponentUsageTestFiles.checkFixes(
            BundleUsageDetector.ISSUE,
            """
            fun test(b: Bundle?, type: Class<Foo>) {
                b?.getParcelable("p", type)
                b?.getParcelableArray("a", type)?.size
            }
            """.trimIndent(),
            2,
            "?.getParcelableCompat(name = \"p\", type = type)",
            "getParcelableArrayCompat",
            "as Array<Foo>?",
            minSdk = 34
        )
    }

    @Test
    fun aliasAndComments() {
        ComponentUsageTestFiles.checkFixes(
            BundleUsageDetector.ISSUE,
            """
            fun test(b: Bundle, type: Class<Foo>) {
                androidx.core.os.BundleCompat.getParcelable(/* receiver */ b, /* key */ "p", /* type */ type /* tail */)
            }
            """.trimIndent(),
            1,
            "/* receiver */",
            "/* key */",
            "/* type */",
            "/* tail */",
            "getParcelableCompat"
        )
    }

    @Test
    fun oldIntentSuppressionDoesNotHideNewIssue() {
        ComponentUsageTestFiles.checkFixes(
            BundleUsageDetector.ISSUE,
            """
            @Suppress("ReplaceWithIntentExtension")
            fun test(b: Bundle, type: Class<Foo>) { BundleCompat.getParcelable(b, "p", type) }
            """.trimIndent(),
            1,
            "getParcelableCompat"
        )
    }

    @Test
    fun staticImportAndAliasResolveToOfficialOwner() {
        ComponentUsageTestFiles.lint(
            BundleUsageDetector.ISSUE,
            TestFiles.kotlin(
                "src/test/Aliases.kt",
                """
                package test
                import android.os.Bundle
                import android.os.Parcelable
                import androidx.core.os.BundleCompat.getParcelable as readValue
                import androidx.core.os.BundleCompat.getParcelable
                import androidx.core.os.BundleCompat as BC
                fun test(b: Bundle, type: Class<Parcelable>) {
                    readValue(b, "alias", type)
                    getParcelable(b, "import", type)
                    BC.getParcelable(b, "class", type)
                }
                """.trimIndent()
            )
        ).run().expectCount(3, Severity.INFORMATIONAL).verifyFixes()
    }

    @Test
    fun newBundleSuppression() {
        ComponentUsageTestFiles.lint(
            BundleUsageDetector.ISSUE,
            ComponentUsageTestFiles.source("""
            @Suppress("ReplaceWithBundleExtension")
            fun test(b: Bundle, type: Class<Foo>) { BundleCompat.getParcelable(b, "p", type) }
            """.trimIndent())
        ).run().expectClean()
    }
}