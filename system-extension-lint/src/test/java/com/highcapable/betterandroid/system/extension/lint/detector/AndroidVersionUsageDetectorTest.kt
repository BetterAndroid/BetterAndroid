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
package com.highcapable.betterandroid.system.extension.lint.detector

import com.android.tools.lint.checks.ApiDetector
import com.android.tools.lint.checks.infrastructure.TestFiles
import com.android.tools.lint.checks.infrastructure.TestLintTask
import com.android.tools.lint.checks.infrastructure.TestMode
import com.android.tools.lint.detector.api.Severity
import org.junit.Assert
import org.junit.Test

/**
 * Checks SDK guards, callback boundaries and version usage fixes.
 */
class AndroidVersionUsageDetectorTest {

    companion object {

        private val annotations = arrayOf(
            TestFiles.java(
                """
                package androidx.annotation;
                import java.lang.annotation.*;
                @Retention(RetentionPolicy.CLASS)
                @Target({ElementType.METHOD, ElementType.FIELD})
                public @interface ChecksSdkIntAtLeast {
                    int api() default -1;
                    String codename() default "";
                    int parameter() default -1;
                    int lambda() default -1;
                    int extension() default 0;
                }
                """
            ).indented(),
            TestFiles.java(
                """
                package androidx.annotation;
                import java.lang.annotation.*;
                @Retention(RetentionPolicy.CLASS)
                public @interface RequiresApi { int value() default 1; int api() default 1; }
                """
            ).indented()
        )

        private val androidVersion = TestFiles.kotlin(
            """
            package com.highcapable.betterandroid.system.extension.utils

            import android.os.Build
            import androidx.annotation.ChecksSdkIntAtLeast

            object AndroidVersion {
                const val R = 30
                const val S = 31
                const val BAKLAVA = 36

                object Full {
                    const val B = 100000
                    const val BAKLAVA = 3600000
                    const val BAKLAVA_1 = 3600001
                }

                @JvmStatic
                @get:JvmName("SDK_INT")
                inline val code get() = Build.VERSION.SDK_INT

                @JvmStatic
                @get:JvmName("SDK_INT_FULL")
                inline val fullCode
                    get() = if (code >= BAKLAVA) Build.VERSION.SDK_INT_FULL else code * 100000

                @JvmStatic
                @ChecksSdkIntAtLeast(parameter = 0)
                fun isAtLeast(target: Int) = if (target >= Full.B) fullCode >= target else code >= target

                @JvmStatic
                @ChecksSdkIntAtLeast(parameter = 0, lambda = 1)
                fun require(target: Int, callback: () -> Unit) {
                    if (isAtLeast(target)) callback()
                }

                @JvmStatic
                @ChecksSdkIntAtLeast(parameter = 0, lambda = 2)
                fun <T : Any> require(target: Int, defaultValue: T, callback: () -> T): T =
                    if (isAtLeast(target)) callback() else defaultValue

                @JvmStatic
                @ChecksSdkIntAtLeast(parameter = 0, lambda = 2)
                fun <T> requireOrNull(target: Int, defaultValue: T?, callback: () -> T?): T? =
                    if (isAtLeast(target)) (callback() ?: defaultValue) else defaultValue
            }
            """
        ).indented()

        private val androidVersionBytecode = TestFiles.bytecode(
            "libs/system-extension.jar",
            androidVersion,
            0x883a1a27,
            """
            META-INF/main.kotlin_module:
            H4sIAAAAAAAC/2NgYGBmYGBgAmJWBihQYtBiAACKwJx0GAAAAA==
            """,
            """
            com/highcapable/betterandroid/system/extension/utils/AndroidVersion＄Full.class:
            H4sIAAAAAAAC/61SXU8TQRQ9M9uP7VKgICIFv0EFVBZ48EU0KY3E1VoTII2G
            BzNtJzCw3TU7U4Jv9YXfYfwHxAcSTUyDb/4Yf4LxTqkR5dVNZu69Z2bPuTl3
            vv/8/BXAIywxPG3ELX9Hbe80xFtRD6Vfl8bIRETNJFZNX7/TRrZ8eWBkpFUc
            +W2jQu2XTo9rMrHgzFo7DLNgDIVdsS/8UETb/sv6rmyYLByGzIqKlHnM4MzO
            1fJII+MhhSxDyuwozfCs8r+aeMjgrjTCnpwHbjXcoLqxWaqWn+QxCC9H4BDD
            dCVOtv1daeqJUJH2RRTFRhii0X41NtVTKrZKK3DADj8wZFdLzyulWsnBgx8d
            hly/fLNkgfcMI5W92JCy/0Ia0RRGEAFv7TtkNLdb2m4gwj2bkFf8QNlskbIm
            DWKn2xnz+AT3eKHb8bjrUOJS5O63Qz7R7SzzRbaac/nJx0zK5QVnfaiQmuSL
            6Vcnh5uEca/bIShzHsr+A1m9ZWZbKf8H27O4RXO03pMFfx8t7BmGqfV2ZFRL
            BtG+0opESn+sZhgsUzAiMjURtiURleMmheGKimS13arLZNM2xjBaiRsirIlE
            2boP5oMokkk5FFpLIvM24nbSkGvKnhX7urVzqliiN5Ai51Mo2idBRsxRlaFY
            oFjECEYpn7eDwwWqx87UF6keP1NfosXtiybkLiG+nbCd9vwx3KPelXt9cmAA
            92nPn15AjqQBl9DfP1sy+w18AX99jPwnDB/1AAcLtNtOOW7jDvXg96hnsUix
            TPgEERa34ASYDDAV4DKuBLiKawGu48YWmMZNTG/B1fA0ZjTSGhmNkV4+pjH+
            C875nCITBAAA
            """,
            """
            com/highcapable/betterandroid/system/extension/utils/AndroidVersion.class:
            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
            """
        )

        private val calls = TestFiles.java(
            """
            package test;
            import androidx.annotation.RequiresApi;
            public class Calls {
                @RequiresApi(30) public static void api30() {}
                @RequiresApi(31) public static void api31() {}
                @RequiresApi(36) public static void api36() {}
                @RequiresApi(3600001) public static void api36_1() {}
                @RequiresApi(3600002) public static void api36_2() {}
                @RequiresApi(37) public static void api37() {}
                @RequiresApi(3700001) public static void api37_1() {}
                @RequiresApi(3700002) public static void api37_2() {}
                @RequiresApi(3600001) public static String value36_1() { return "value"; }
                @RequiresApi(30) public static String value30() { return "value"; }
            }
            """
        ).indented()
    }

    @Test
    fun codeComparisonsAndNegatedBranches() {
        checkGuard("AndroidVersion.code < AndroidVersion.R", setOf(1, 2, 4))
        checkGuard("AndroidVersion.code <= AndroidVersion.R", setOf(1, 2))
        checkGuard("AndroidVersion.code > AndroidVersion.R", setOf(3, 4))
        checkGuard("AndroidVersion.code >= AndroidVersion.R", setOf(2, 3, 4))
        checkGuard("!(AndroidVersion.code < AndroidVersion.R)", setOf(2, 3, 4))
        checkGuard("!(AndroidVersion.code <= AndroidVersion.R)", setOf(3, 4))
        checkGuard("!(AndroidVersion.code > AndroidVersion.R)", setOf(1, 2))
        checkGuard("!(AndroidVersion.code >= AndroidVersion.R)", setOf(1, 2, 4))
        checkGuard("AndroidVersion.code >= 31", setOf(3, 4))
        checkGuard("AndroidVersion.code >= AndroidVersion.S", setOf(3, 4))
    }

    @Test
    fun minimumVersionBoundaries() {
        checkGuard("AndroidVersion.isAtLeast(AndroidVersion.R)", setOf(2, 3, 4))
        checkGuard("AndroidVersion.isAtLeast(AndroidVersion.S)", setOf(3, 4))
        checkGuard("AndroidVersion.isAtLeast(AndroidVersion.R + 1)", setOf(3, 4))
        checkGuard("!AndroidVersion.isAtLeast(AndroidVersion.R)", setOf(1, 2, 4))
        checkGuard("!AndroidVersion.isAtLeast(AndroidVersion.S)", setOf(1, 2))
    }

    @Test
    fun earlyReturnAndBoundedRange() = checkApis(
        """
        fun earlyReturn() {
            if (AndroidVersion.code < AndroidVersion.R) return
            Calls.api30()
            Calls.api31() // error
        }
        fun boundedRange() {
            if (AndroidVersion.code >= AndroidVersion.R && AndroidVersion.code < AndroidVersion.S) {
                Calls.api30()
                Calls.api31() // error
            }
        }
        """.trimIndent()
    )

    @Test
    fun callbackAndDefaultEvaluationBoundaries() = checkApis(
        """
        fun callbacks() {
            AndroidVersion.require(AndroidVersion.R) {
                Calls.api30()
                Calls.api31() // error
            }
            Calls.api30() // error
            AndroidVersion.require(AndroidVersion.R, "default") {
                Calls.api30()
                Calls.api31() // error
                "value"
            }
            Calls.api30() // error
            AndroidVersion.requireOrNull<String>(AndroidVersion.R, null) {
                Calls.api30()
                Calls.api31() // error
                null
            }
            Calls.api30() // error
            AndroidVersion.require(
                AndroidVersion.R,
                Calls.value30() // error
            ) { "value" }
            AndroidVersion.requireOrNull(
                AndroidVersion.R,
                Calls.value30() // error
            ) { null }
        }
        """.trimIndent()
    )

    @Test
    fun comparisonFixesPreserveOperatorsAndRightOperands() {
        checkFix("<", "Build.VERSION_CODES.R", "AndroidVersion.code < AndroidVersion.R")
        checkFix("<=", "Build.VERSION_CODES.R", "AndroidVersion.code <= AndroidVersion.R")
        checkFix(">", "Build.VERSION_CODES.R", "AndroidVersion.code > AndroidVersion.R")
        checkFix(">=", "Build.VERSION_CODES.R", "AndroidVersion.isAtLeast(AndroidVersion.R)")
        checkFix("<", "(nextVersion() + 1)", "AndroidVersion.code < (nextVersion() + 1)")
        checkFix("<=", "Build.VERSION_CODES.R + nextVersion()", "AndroidVersion.code <= Build.VERSION_CODES.R + nextVersion()")
        checkFix(
            "<",
            "Build.VERSION_CODES.R + Build.VERSION_CODES.S",
            "AndroidVersion.code < Build.VERSION_CODES.R + Build.VERSION_CODES.S"
        )
        checkFix(">", "(nextVersion() and 31)", "AndroidVersion.code > (nextVersion() and 31)")
        checkFix(">=", "(nextVersion() + 1)", "AndroidVersion.isAtLeast((nextVersion() + 1))")
    }

    @Test
    fun fullVersionComparisonsAndSharedMinimumChecks() {
        val apis = listOf("36", "36_1", "36_2", "37")
        checkGuard("AndroidVersion.isAtLeast(AndroidVersion.BAKLAVA)", setOf(2, 3, 4, 5, 6, 7, 8), apis)
        checkGuard("AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA)", setOf(2, 3, 4, 5, 6, 7, 8), apis)
        checkGuard("AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1)", setOf(3, 4, 5, 6, 7, 8), apis)
        checkGuard("AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1 + 1)", setOf(4, 5, 6, 7, 8), apis)
        checkGuard("!AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1)", setOf(1, 2, 3, 4, 7, 8), apis)
        checkGuard("AndroidVersion.fullCode < AndroidVersion.Full.BAKLAVA_1", setOf(1, 2, 3, 4, 7, 8), apis)
        checkGuard("AndroidVersion.fullCode > AndroidVersion.Full.BAKLAVA_1", setOf(4, 5, 6, 7, 8), apis)
        checkGuard("AndroidVersion.fullCode >= AndroidVersion.Full.BAKLAVA_1", setOf(3, 4, 5, 6, 7, 8), apis)
        checkGuard("!(AndroidVersion.fullCode >= AndroidVersion.Full.BAKLAVA_1)", setOf(1, 2, 3, 4, 7, 8), apis)
        checkGuard("AndroidVersion.fullCode >= 3600001", setOf(3, 4, 5, 6, 7, 8), apis)
        checkGuard("Build.VERSION.SDK_INT_FULL < Build.VERSION_CODES_FULL.BAKLAVA_1", setOf(1, 2, 3, 4, 7, 8), apis)
        checkGuard("Build.VERSION.SDK_INT_FULL > Build.VERSION_CODES_FULL.BAKLAVA_1", setOf(4, 5, 6, 7, 8), apis)
        checkGuard("Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1", setOf(3, 4, 5, 6, 7, 8), apis)
        checkGuard("AndroidVersion.isAtLeast(Build.VERSION_CODES.CUR_DEVELOPMENT)", setOf(5, 6, 7, 8), apis)
    }

    @Test
    fun cinnamonBunMinimumVersionBoundaries() {
        val apis = listOf("37", "37_1", "37_2")
        checkGuard("AndroidVersion.isAtLeast(Build.VERSION_CODES.CINNAMON_BUN)", setOf(2, 3, 4, 5, 6), apis)
        checkGuard("AndroidVersion.isAtLeast(Build.VERSION_CODES_FULL.CINNAMON_BUN_1)", setOf(3, 4, 5, 6), apis)
        checkGuard("AndroidVersion.isAtLeast(Build.VERSION_CODES_FULL.CINNAMON_BUN_2)", setOf(4, 5, 6), apis)
        checkGuard("!AndroidVersion.isAtLeast(Build.VERSION_CODES_FULL.CINNAMON_BUN_1)", setOf(1, 2, 3, 6), apis)
    }

    @Test
    fun fullVersionAtMostMatchesPlatformKnownFalseNegative() {
        val apis = listOf("36", "36_1", "36_2", "37")
        checkGuard("Build.VERSION.SDK_INT_FULL <= Build.VERSION_CODES_FULL.BAKLAVA_1", setOf(1, 2, 3, 4, 8), apis)
        checkGuard("AndroidVersion.fullCode <= AndroidVersion.Full.BAKLAVA_1", setOf(1, 2, 3, 4, 8), apis)
    }

    @Test
    fun fullVersionControlFlowAndDynamicTargets() = checkApis(
        """
        fun earlyReturn() {
            if (!AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1)) return
            Calls.api36()
            Calls.api36_1()
            Calls.api36_2() // error
            Calls.api37() // error
        }
        fun boundedRange() {
            if (AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1) && AndroidVersion.fullCode < 3700000) {
                Calls.api36_1()
                Calls.api36_2() // error
                Calls.api37() // error
            }
        }
        fun dynamicTarget(target: Int) {
            if (AndroidVersion.isAtLeast(target)) {
                Calls.api36() // error
                Calls.api36_1() // error
            }
            AndroidVersion.require(target) { Calls.api36_1() } // error
            AndroidVersion.require(target, "default") { Calls.value36_1() } // error
            AndroidVersion.requireOrNull(target, null) { Calls.value36_1() } // error
        }
        """.trimIndent()
    )

    @Test
    fun fullVersionCallbacksAndDefaultEvaluation() = checkApis(
        """
        fun callbacks() {
            AndroidVersion.require(AndroidVersion.BAKLAVA) {
                Calls.api36()
                Calls.api36_1() // error
            }
            AndroidVersion.require(AndroidVersion.Full.BAKLAVA_1) {
                Calls.api36()
                Calls.api36_1()
                Calls.api36_2() // error
                Calls.api37() // error
            }
            Calls.api36_1() // error
            AndroidVersion.require(AndroidVersion.Full.BAKLAVA_1, "default") {
                Calls.api36_1()
                Calls.api36_2() // error
                "value"
            }
            Calls.api36_1() // error
            AndroidVersion.requireOrNull<String>(AndroidVersion.Full.BAKLAVA_1, null) {
                Calls.api36_1()
                Calls.api36_2() // error
                null
            }
            Calls.api36_1() // error
            AndroidVersion.require(
                AndroidVersion.Full.BAKLAVA_1,
                Calls.value36_1() // error
            ) { Calls.value36_1() }
            AndroidVersion.requireOrNull(
                AndroidVersion.Full.BAKLAVA_1,
                Calls.value36_1() // error
            ) { Calls.value36_1() }
        }
        """.trimIndent()
    )

    @Test
    fun fullVersionComparisonFixes() {
        checkFix("<", "Build.VERSION_CODES_FULL.BAKLAVA_1", "AndroidVersion.fullCode < AndroidVersion.Full.BAKLAVA_1", "SDK_INT_FULL")
        checkFix("<=", "Build.VERSION_CODES_FULL.BAKLAVA", "AndroidVersion.fullCode <= AndroidVersion.Full.BAKLAVA", "SDK_INT_FULL")
        checkFix(">", "Build.VERSION_CODES_FULL.TIRAMISU", "AndroidVersion.fullCode > AndroidVersion.Full.T", "SDK_INT_FULL")
        checkFix(">=", "Build.VERSION_CODES_FULL.BAKLAVA_1", "AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1)", "SDK_INT_FULL")
        checkFix("<", "(nextVersion() + 1)", "AndroidVersion.fullCode < (nextVersion() + 1)", "SDK_INT_FULL", true)
        checkFix(">", "(nextVersion() and 3600001)", "AndroidVersion.fullCode > (nextVersion() and 3600001)", "SDK_INT_FULL")
        checkFix(">=", "(nextVersion() + 1)", "AndroidVersion.isAtLeast((nextVersion() + 1))", "SDK_INT_FULL", true)
        checkFix(
            "<=",
            "Build.VERSION_CODES_FULL.BAKLAVA + nextVersion()",
            "AndroidVersion.fullCode <= Build.VERSION_CODES_FULL.BAKLAVA + nextVersion()",
            "SDK_INT_FULL"
        )
        checkFix(
            "in",
            "Build.VERSION_CODES_FULL.BAKLAVA..Build.VERSION_CODES_FULL.BAKLAVA_1",
            "AndroidVersion.fullCode in AndroidVersion.Full.BAKLAVA..AndroidVersion.Full.BAKLAVA_1",
            "SDK_INT_FULL"
        )
        checkFix("in", "3600000 until nextVersion()", "AndroidVersion.fullCode in 3600000 until nextVersion()", "SDK_INT_FULL")
        checkFix(
            ">=",
            "Build.VERSION_CODES_FULL.CINNAMON_BUN_1",
            "AndroidVersion.isAtLeast(AndroidVersion.Full.CINNAMON_BUN_1)",
            "SDK_INT_FULL"
        )
        checkFix(
            ">=",
            "Build.VERSION_CODES_FULL.CINNAMON_BUN_2",
            "AndroidVersion.isAtLeast(AndroidVersion.Full.CINNAMON_BUN_2)",
            "SDK_INT_FULL"
        )
        checkFix(
            "<",
            "Build.VERSION_CODES_FULL.CINNAMON_BUN_2",
            "AndroidVersion.fullCode < AndroidVersion.Full.CINNAMON_BUN_2",
            "SDK_INT_FULL"
        )
        checkFix(
            "in",
            "Build.VERSION_CODES_FULL.CINNAMON_BUN_1..Build.VERSION_CODES_FULL.CINNAMON_BUN_2",
            "AndroidVersion.fullCode in AndroidVersion.Full.CINNAMON_BUN_1..AndroidVersion.Full.CINNAMON_BUN_2",
            "SDK_INT_FULL"
        )
        checkFix(
            "in",
            "Build.VERSION_CODES_FULL.CINNAMON_BUN_1 until Build.VERSION_CODES_FULL.CINNAMON_BUN_2",
            "AndroidVersion.fullCode in AndroidVersion.Full.CINNAMON_BUN_1 until AndroidVersion.Full.CINNAMON_BUN_2",
            "SDK_INT_FULL"
        )
    }

    @Test
    fun versionAccessAndConstantFixes() {
        checkAccessFix("Build.VERSION.SDK_INT", "AndroidVersion.code")
        checkAccessFix("Build.VERSION.SDK_INT_FULL", "AndroidVersion.fullCode")
        checkAccessFix("Build.VERSION_CODES.BAKLAVA", "AndroidVersion.BAKLAVA")
        checkAccessFix("Build.VERSION_CODES_FULL.BAKLAVA", "AndroidVersion.Full.BAKLAVA")
        checkAccessFix("Build.VERSION_CODES_FULL.BAKLAVA_1", "AndroidVersion.Full.BAKLAVA_1")
        checkAccessFix("Build.VERSION_CODES_FULL.CINNAMON_BUN_1", "AndroidVersion.Full.CINNAMON_BUN_1")
        checkAccessFix("Build.VERSION_CODES_FULL.CINNAMON_BUN_2", "AndroidVersion.Full.CINNAMON_BUN_2")
        checkAccessFix("Build.VERSION_CODES_FULL.BASE", "AndroidVersion.Full.B")
        checkAccessFix("Build.VERSION_CODES_FULL.LOLLIPOP_MR1", "AndroidVersion.Full.L_MR1")
        checkAccessFix("Build.VERSION_CODES_FULL.TIRAMISU", "AndroidVersion.Full.T")
    }

    @Test
    fun sdkVersionExtractionFixes() {
        checkAccessFix("Build.getMajorSdkVersion(nextVersion())", "AndroidVersion.majorSdk(nextVersion())", "AndroidVersion.majorSdk")
        checkAccessFix("Build.getMinorSdkVersion(nextVersion())", "AndroidVersion.minorSdk(nextVersion())", "AndroidVersion.minorSdk")
        checkAccessFix("Build.getMajorSdkVersion((nextVersion() + 1))", "AndroidVersion.majorSdk((nextVersion() + 1))", "AndroidVersion.majorSdk")
        checkAccessFix("Build.getMinorSdkVersion((nextVersion() and 3700002))", "AndroidVersion.minorSdk((nextVersion() and 3700002))", "AndroidVersion.minorSdk")
        checkAccessFix("android.os.Build.getMajorSdkVersion(nextVersion())", "AndroidVersion.majorSdk(nextVersion())", "AndroidVersion.majorSdk")
        checkAccessFix("android.os.Build.getMinorSdkVersion(nextVersion())", "AndroidVersion.minorSdk(nextVersion())", "AndroidVersion.minorSdk")
    }

    @Test
    fun sdkVersionExtractionIgnoresUnrelatedMethods() {
        TestLintTask.lint().issues(AndroidVersionUsageDetector.ISSUE)
            .files(
                TestFiles.kotlin(
                    """
                    package test
                    object Other {
                        fun getMajorSdkVersion(value: Int) = value
                        fun getMinorSdkVersion(value: Int) = value
                    }
                    fun example() {
                        Other.getMajorSdkVersion(3700002)
                        Other.getMinorSdkVersion(3700002)
                    }
                    """
                ).indented()
            )
            .testModes(TestMode.DEFAULT)
            .run()
            .expectClean()
    }

    private fun checkGuard(condition: String, unsafeCalls: Set<Int>, apis: List<String> = listOf("30", "31")) {
        val thenCalls = apis.mapIndexed { index, api ->
            "Calls.api$api()" + if (index + 1 in unsafeCalls) " // error" else ""
        }.joinToString("\n")
        val elseCalls = apis.mapIndexed { index, api ->
            "Calls.api$api()" + if (apis.size + index + 1 in unsafeCalls) " // error" else ""
        }.joinToString("\n")
        val body = buildString {
            appendLine("fun example() {")
            appendLine("    if ($condition) {")
            appendLine(thenCalls.prependIndent("        "))
            appendLine("    } else {")
            appendLine(elseCalls.prependIndent("        "))
            appendLine("    }")
            append("}")
        }

        checkApis(body)
    }

    private fun checkApis(body: String) {
        val source = """
            package test
            import com.highcapable.betterandroid.system.extension.utils.AndroidVersion
            import android.os.Build
        """.trimIndent() + "\n" + body
        val expectedLines = source.lines().mapIndexedNotNull { index, line ->
            (index + 1).takeIf { line.endsWith("// error") }
        }.toSet()
        listOf(androidVersion, androidVersionBytecode).forEach { dependency ->
            TestLintTask.lint().issues(ApiDetector.UNSUPPORTED)
                .files(TestFiles.manifest().minSdk(21), *annotations, calls, dependency, TestFiles.kotlin("src/test/Example.kt", source))
                .testModes(TestMode.DEFAULT, TestMode.PARTIAL)
                .run().check({ output ->
                    val actualLines = Regex("src/test/Example\\.kt:(\\d+): Error:.*\\[NewApi]")
                        .findAll(output).map { it.groupValues[1].toInt() }.toSet()
                    Assert.assertEquals(output, expectedLines, actualLines)
                    Assert.assertFalse(output, output.contains("[LintError]"))
                })
        }
    }

    private fun checkFix(
        operator: String,
        right: String,
        replacement: String,
        sdkField: String = "SDK_INT",
        parenthesized: Boolean = false
    ) {
        val left = "Build.VERSION.$sdkField".let { if (parenthesized) "($it)" else it }
        val before = "$left $operator $right"
        val member = if (operator == ">=") "isAtLeast" else if (sdkField == "SDK_INT_FULL") "fullCode" else "code"

        checkAccessFix(before, replacement, "AndroidVersion.$member")
    }

    private fun checkAccessFix(before: String, replacement: String, fixName: String = replacement) {
        val source = """
            package test

            import android.os.Build

            fun nextVersion(): Int = 30
            fun example() = $before
        """.trimIndent()

        TestLintTask.lint().issues(AndroidVersionUsageDetector.ISSUE)
            .files(TestFiles.kotlin("src/test/Example.kt", source))
            .testModes(TestMode.DEFAULT)
            .run()
            .expectCount(1, Severity.INFORMATIONAL)
            .expectFixDiffs(
                """
                Fix for src/test/Example.kt line 6: Replace with '$fixName':
                @@ -4 +4
                + import com.highcapable.betterandroid.system.extension.utils.AndroidVersion
                @@ -6 +7
                - fun example() = $before
                + fun example() = $replacement
                """
            )
    }
}