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
 * Checks intent suggestions, class tokens and non-overlapping fixes.
 */
class IntentUsageDetectorTest {

    @Test
    fun compatFamilies() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(i: Intent, type: Class<Foo>) {
                IntentCompat.getParcelableExtra(i, "p", type)
                IntentCompat.getSerializableExtra(i, "s", type)
                IntentCompat.getParcelableArrayExtra(i, "a", type)
                IntentCompat.getParcelableArrayListExtra<Foo>(i, "l", type)
            }
            """.trimIndent(),
            4,
            "getParcelableExtraCompat(name = \"p\", type = type)",
            "getSerializableExtraCompat(name = \"s\", type = type)",
            "getParcelableArrayExtraCompat(name = \"a\", type = type)",
            "getParcelableArrayListExtraCompat<Foo>(name = \"l\", type = type)"
        )
    }

    @Test
    fun constructors() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(context: Context, uri: Uri) {
                Intent(context, Foo::class.java)
                Intent("action", uri, context, Foo::class.java)
            }
            """.trimIndent(),
            2,
            "Intent<Foo>(context)",
            "Intent<Foo>(\"action\", uri, context)"
        )
    }

    @Test
    fun fullyQualifiedConstructorsReplaceTheCompleteReference() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(context: Context, uri: Uri) {
                val first = android.content.Intent(context, Foo::class.java)
                val second = android.content.Intent("action", uri, context, Foo::class.java)
            }
            """.trimIndent(),
            2,
            "val first = Intent<Foo>(context)",
            "val second = Intent<Foo>(\"action\", uri, context)"
        )
    }

    @Test
    fun legacyCastsUseTheirConcreteTarget() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(i: Intent) {
                val a = i.getParcelableExtra<Parcelable>("a") as Foo
                val b = i.getParcelableExtra<Parcelable>("b") as? Foo
                val c = i.getParcelableExtra<Foo>("c")!!
                val d = i.getSerializableExtra("d") as Foo
                val e = i.getSerializableExtra("e") as? Foo
            }
            """.trimIndent(),
            5,
            "getParcelableExtraCompat<Foo>(\"a\")!!",
            "getParcelableExtraCompat<Foo>(\"b\")",
            "getParcelableExtraCompat<Foo>(\"c\")!!",
            "getSerializableExtraCompat<Foo>(\"d\")!!",
            "getSerializableExtraCompat<Foo>(\"e\")"
        )
    }

    @Test
    fun mutableClassAndNonReifiedTypeStayExplicit() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun <T : Parcelable> test(i: Intent, type: Class<T>, change: Class<Foo>) {
                var mutable = Foo::class.java
                mutable = change
                IntentCompat.getParcelableExtra(i, "mutable", mutable)
                IntentCompat.getParcelableExtra<T>(i, "generic", type)
            }
            """.trimIndent(),
            2,
            "type = mutable",
            "getParcelableExtraCompat<T>(name = \"generic\", type = type)"
        )
    }

    @Test
    fun legacyNullableCastsAndMissingClassTokensAreOnlyReported() {
        ComponentUsageTestFiles.lint(
            IntentUsageDetector.ISSUE,
            ComponentUsageTestFiles.source("""
            interface Other
            typealias Maybe = Foo?
            fun <T : Parcelable> test(i: Intent): T? {
                val a = i.getParcelableExtra<Parcelable>("a") as Foo?
                val b = i.getSerializableExtra("b") as Foo?
                val c: Foo? = i.getParcelableExtra<Foo>("c")
                val d: Foo? = i.getParcelableExtra<Foo?>("d")
                val e = i.getParcelableExtra<Parcelable>("e") as? Other
                val alias = i.getParcelableExtra<Parcelable>("alias") as Maybe
                val nullableAlias = i.getParcelableExtra<Parcelable>("nullable-alias") as? Maybe?
                return i.getParcelableExtra<T>("generic")
            }
            inline fun <reified T : Parcelable?> nullableBound(i: Intent): T = i.getParcelableExtra<T>("nullable-bound")!!
            """.trimIndent())
        ).run().expectCount(9, Severity.INFORMATIONAL).expectFixDiffs("")
    }

    @Test
    fun legacyGenericTargetsAndSafeReceiverStayDirect() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            abstract class Box<T> : Parcelable, Serializable
            fun test(i: Intent?) {
                val a = (i?.getParcelableExtra<Parcelable>("a") as? Box<String?>)!!
                val b = i?.getSerializableExtra("b") as Box<List<Box<String?>>>
            }
            inline fun <reified T : Parcelable> generic(value: Intent): T = value.getParcelableExtra<T>("generic")!!
            fun <T> nested(value: Intent) = value.getParcelableExtra<Parcelable>("nested") as? Box<List<T?>>
            """.trimIndent(),
            4,
            "?.getParcelableExtraCompat<Box<String?>>(\"a\")",
            "?.getSerializableExtraCompat<Box<List<Box<String?>>>>(\"b\")!!",
            "getParcelableExtraCompat<T>(\"generic\")!!",
            "getParcelableExtraCompat<Box<List<T?>>>(\"nested\")"
        )
    }

    @Test
    fun legacyCastTargetOverridesOldGenericAndPreservesComments() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(i: Intent) = (i.getParcelableExtra<Bar>(/* key */ "target")) as? Foo
            """.trimIndent(),
            1,
            "getParcelableExtraCompat<Foo>(/* key */ \"target\")"
        )
    }

    @Test
    fun discardedLegacyValueDoesNotGainAnElementCast() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(i: Intent) { i.getParcelableExtra<Foo>("discarded") }
            """.trimIndent(),
            1,
            "getParcelableExtraCompat<Foo>(\"discarded\") }"
        )
    }

    @Test
    fun guardedPlatformSafeCall() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(i: Intent?, type: Class<Foo>) {
                if (AndroidVersion.isAtLeast(AndroidVersion.U)) {
                    i?.getParcelableExtra("safe", type)!!
                }
            }
            """.trimIndent(),
            1,
            "?.getParcelableExtraCompat(name = \"safe\", type = type)!!"
        )
    }

    @Test
    fun platformArrayKeepsConcreteContract() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(i: Intent, type: Class<Foo>): Array<Foo>? = i.getParcelableArrayExtra("a", type)
            """.trimIndent(),
            1,
            "getParcelableArrayExtraCompat",
            "as Array<Foo>?",
            minSdk = 34
        )
    }

    @Test
    fun platformNullableArrayInfersTargetTypeFromClass() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(i: Intent): Array<Foo?>? = i.getParcelableArrayExtra<Foo?>("nullable", Foo::class.java)
            """.trimIndent(),
            1,
            "getParcelableArrayExtraCompat(name = \"nullable\", type = Foo::class.java) as Array<Foo?>?",
            minSdk = 34
        )
    }

    @Test
    fun platformNullableInvariantTokenHasNoForcedClassCast() {
        ComponentUsageTestFiles.lint(
            IntentUsageDetector.ISSUE,
            ComponentUsageTestFiles.source("""
            fun test(i: Intent, type: Class<Foo?>): Array<Foo?>? = i.getParcelableArrayExtra("a", type)
            """.trimIndent()),
            minSdk = 34
        ).run().expectCount(1, Severity.INFORMATIONAL).expectFixDiffs("")
    }

    @Test
    fun platformProjectedNullableTokenRemainsFixable() {
        ComponentUsageTestFiles.checkFixes(
            IntentUsageDetector.ISSUE,
            """
            fun test(i: Intent, type: Class<out Foo?>): Array<out Foo?>? = i.getParcelableArrayExtra("a", type)
            """.trimIndent(),
            1,
            "getParcelableArrayExtraCompat(name = \"a\", type = type)",
            minSdk = 34
        )
    }

    @Test
    fun unsupportedTypesAndUnprovenPlatformAreNotFixed() {
        ComponentUsageTestFiles.lint(
            IntentUsageDetector.ISSUE,
            ComponentUsageTestFiles.source("""
            fun test(i: Intent, type: Class<Any>, narrow: Class<Bar>) {
                IntentCompat.getParcelableExtra(i, "unsupported", type)
                IntentCompat.getParcelableArrayListExtra<Parcelable>(i, "invariant", narrow)
                i.getParcelableExtra("unproven", Foo::class.java)
            }
            """.trimIndent())
        ).run().expectCount(3, Severity.INFORMATIONAL)
            .expectContains("Consider using Intent.getParcelableExtraCompat()")
            .expectContains("Consider using Intent.getParcelableArrayListExtraCompat()")
            .expectFixDiffs("")
    }

    @Test
    fun implementationDelegateIsNotRecommendedBackToItself() {
        ComponentUsageTestFiles.lint(
            IntentUsageDetector.ISSUE,
            TestFiles.kotlin(
                "src/com/highcapable/betterandroid/system/extension/component/Implementation.kt",
                """
                package com.highcapable.betterandroid.system.extension.component
                import android.content.Intent
                import android.os.Parcelable
                import androidx.core.content.IntentCompat
                fun <T : Parcelable> Intent.getParcelableExtraCompat(type: Class<T>, name: String, marker: Unit) =
                    IntentCompat.getParcelableExtra(this, name, type)
                """.trimIndent()
            )
        ).run().expectClean()
    }

    @Test
    fun constructorImplementationIsNotRecommendedBackToItself() {
        ComponentUsageTestFiles.lint(
            IntentUsageDetector.ISSUE,
            TestFiles.kotlin(
                "src/com/highcapable/betterandroid/system/extension/component/Constructor.kt",
                """
                package com.highcapable.betterandroid.system.extension.component
                import android.content.Context
                import android.content.Intent
                inline fun <reified T : Any> Intent(context: Context, marker: Unit): Intent =
                    Intent(context, T::class.java)
                """.trimIndent()
            )
        ).run().expectClean()
    }

    @Test
    fun javaCompatibilityIsNotReported() {
        ComponentUsageTestFiles.lint(
            IntentUsageDetector.ISSUE,
            TestFiles.java(
                """
                package test;
                import android.content.Intent;
                import android.os.Parcelable;
                import androidx.core.content.IntentCompat;
                class JavaCalls {
                    Parcelable read(Intent intent) {
                        return IntentCompat.getParcelableExtra(intent, "key", Parcelable.class);
                    }
                }
                """.trimIndent()
            )
        ).run().expectClean()
    }

    @Test
    fun unrelatedMethods() {
        ComponentUsageTestFiles.lint(
            IntentUsageDetector.ISSUE,
            ComponentUsageTestFiles.source("""
            object Other {
                fun getParcelableExtra(i: Intent, name: String, type: Class<Foo>): Foo? = null
            }
            fun test(i: Intent) { Other.getParcelableExtra(i, "p", Foo::class.java) }
            """.trimIndent())
        ).run().expectClean()
    }
}