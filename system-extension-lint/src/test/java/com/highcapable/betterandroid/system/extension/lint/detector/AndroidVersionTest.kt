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
class AndroidVersionTest {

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
            @file:Suppress("NOTHING_TO_INLINE")

            package com.highcapable.betterandroid.system.extension.utils

            import android.os.Build
            import androidx.annotation.ChecksSdkIntAtLeast

            object AndroidVersion {
                const val R = 30
                const val S = 31

                @JvmStatic
                @get:JvmName("SDK_INT")
                inline val code get() = Build.VERSION.SDK_INT

                @JvmStatic
                @ChecksSdkIntAtLeast(parameter = 0)
                inline fun isAtLeast(target: Int) = code >= target

                @JvmStatic
                @ChecksSdkIntAtLeast(parameter = 0, lambda = 1)
                inline fun require(target: Int, callback: () -> Unit) {
                    if (isAtLeast(target)) callback()
                }

                @JvmStatic
                @ChecksSdkIntAtLeast(parameter = 0, lambda = 2)
                inline fun <T : Any> require(target: Int, defaultValue: T, callback: () -> T): T =
                    if (isAtLeast(target)) callback() else defaultValue

                @JvmStatic
                @ChecksSdkIntAtLeast(parameter = 0, lambda = 2)
                inline fun <T> requireOrNull(target: Int, defaultValue: T?, callback: () -> T?): T? =
                    if (isAtLeast(target)) (callback() ?: defaultValue) else defaultValue
            }
            """
        ).indented()

        private val androidVersionBytecode = TestFiles.bytecode(
            "libs/system-extension.jar",
            androidVersion,
            0xe13f3334,
            """
            META-INF/main.kotlin_module:
            H4sIAAAAAAAA/2NgYGBmYGBgAmJWBijgEuRiKUktLhHidK1IzC3ISfUuUWLQ
            YgAADlnRBisAAAA=
            """,
            """
            com/highcapable/betterandroid/system/extension/utils/AndroidVersion.class:
            H4sIAAAAAAAA/+1WXVMbyRW9PTOSRiMBg/iWDWaN1ubD3kECs9hgYozxIixj
            B2FsL0k2I2mAMdLI0YwoJy9x5WH9G/Zx85KXfYiTh90kVSkXfkglPyT/Itmc
            7hkJgahQqXLyFChNd9/pPvfcc7tvz9/++cc/E9Ft2me0UqxWjH17b79ovjQL
            ZcsoWJ5n1UynVKvaJcP9uetZFcN65VmOa1cdo+7ZZddY9l9vWzVujBBjpL8w
            D02jbDp7xqPCC6voRUhmFF60HdtbYiSPT2zHKURhjRSKMFK8fdtltJr7AP4X
            GEXy9x58kd3YEo6yjHpzB1WvbDvGi8OKsX5Y2TArFqYpDlpGgw34qmvcrdvl
            Ump7dTOffbQRoS5GLBunGHVHSacEo3jKTu2mmvA9QS9lOk7VMz24Rxj9p9zl
            +ZsiHEZtd9nLWabrwfl4duJzRhO5wPsr4xjDWNm3igduvnSQdbxgBV/+0qyB
            MQSRkTBi1CnYtICGPbO2Z6ETqVk/q9s1RJcaz7bS2a07RUHTuB/0phcmthnN
            nDttsfH+CXK4sCRWhctmpVAyOR0kfSxXre0ZLyyvUDNtLG0Rxdioehv1chlR
            qEWzXC6YxQOVUoxGWpzaDkJzzLKBqGsAsItuhK4w6ityOQKExw0NGF0dz53e
            ZgstljwH2VvgO22cJjS6SpMn/Z0RZISuISrbOaweQLve8Yl2D3H6hIwYXadp
            ZMTXO2UfNrZGU/fR81Rn9Bk0bw/gvGS1L8HBWdy61W5fGs9ubZ0HuDiFOcgm
            njyNEgIpWbtmvextm+W6pdI8o8RZPjuCUB/VeFqw0f5d9jGDn2csS7TK1Fir
            LhbLojRoJPF6oGY38lvLGyurcbpDWhTGZZzETU5wBJ0871xi1N2I7aHlmSXT
            M4EvVQ752xCmHWD0yuYjpEoqpRn7+7vXi5o0KGmS/u61JqkyOirakDByU9Do
            scZIUvls6XgYUt9/KQ2+e52RptndqCod/TqsqJIur4/pnUlpuisT1nW0obWj
            N2pBUjsKcbU7oaqJhKLK8Lq+pPfgdW9jWiau9yXVhJKAbbq/uaj/xCJ0B0RX
            ev8dA8YTjrE2eFlV373WByfBpAkX1of4q2PYtcHzYRUBi0gkPbn+VL+QVAYZ
            4BUB34RWAS1eZDoBriXCCTH6z+A3O3WFoz07+nKLWyAsTOHTput6hJvm37+R
            nh29UWpA/0VcjQEyDkh1PIqJoqfLSUWN6trRr6SIFlKPvspMM57tDOMVUilW
            SxbfwMFGaT1+DAVcP137IwRrJLgAsMNO3i2fHKC2TubOqln5ar1WtO5Zhfre
            auN+gpPQIT9FjLn5h8uPtTY07YGA0ibzo43efW1qND3aPvMDXI3aZE5Lj6Wv
            zdy4ldbSs2PpWzNzWnqet58G4/lgfNMfz07749lg/mzmmKqI9b/Pd96nmZnx
            afrtvJa56dMULWjOzPo0Zxo0VzVGFzbrjmdXrKxzaLs2WCy33tMdK2g80/Er
            HTbLitgsXTnbsTbqlYJV2+LM+fap4tLaNms2HwdG7Z71smYVTc8qMRoKHG2f
            5Qb3f/HgofkyWBjN23uO6dXF7XyaYPN6OwERzzqOVVspm65rYaj5m+2+zeF6
            z9p5lEbNVFD5ZBriJRRHYQejMNoxtEO0Qt3o/4hXfLqH8WrL+D6peIbE7B/D
            YqBlvKZOfkvqWzHlJwEYYeoXeMb9CRSFKw4fg0USi6eDxWF54XfU882J1RJ1
            Nldzur0gQYJoDJYO/oXjUkyPUh+mywKug/w/9lY0PxVPM8DrF74HaDCYvAtU
            Xv675UX5Nrwnv6aI8htS5G+EMgU8cbf8A5957A4TrDphligBLimKoOXsRmFT
            8OPsJPx30UUhFnBpWDBu9d9gP4RfMksX0BmhS5CGE3qL5WG0V6cSH39HU/Lt
            5JI8p8hzIZAbbpD7irSpP1Ca0dO3TZq9JH8PrDCL0HWGP6I7LCoYJwGoIuYO
            +hifqFeoB+1FjK9ABc5+Ce/1gH0Is3z2CvKUoAx6MlZfohkRG4gFEfFeimYR
            Q1FkbLQtRl3EKPkxfpSly1Tickriw9TfYyN0I4j7r/xaR5uZStxE3Nf86JeS
            InZ5Lozw+5Tj+OPXRPwYTP22KcEFUr4HcAQSKC0qxO5gLJToh7NO8O8F9wF8
            8iVFDMNChTW4HwhUCOOpCxVC+PUIFRSsTAkV+H7JNFXI0DzdErnOCD2kQI+5
            Nj16YW3V41MhAtekS25q0lBmoV2Z8zRJ+Jo8/wtFn06docxwmzLdJ5RRkaFO
            mkBck+A6geRcbirT3VSms6lMrKmMihW3P6gyiyeVWWwqo4rt6ledAbEhcZj+
            RNLzb+kHv6e7/pkPkYUnL2k6PaFtHOFd4fkp7QHn/xft//6iFSn/JRLyGZKz
            tkMykpylLM/3Oq8MD7KUo4c7SA5t0KMduuiS5tJjl0IuhV1aEf1Vl37oUh8K
            vktxlzpcXvz7XRoQb4ddGnIp6dKIGKZc2nTpI5fyLs27dMPFkdoR9ZvRM/ye
            C2ef/wv8expM3BAAAA==
            """
        )

        private val calls = TestFiles.java(
            """
            package test;
            import androidx.annotation.RequiresApi;
            public class Calls {
                @RequiresApi(30) public static void api30() {}
                @RequiresApi(31) public static void api31() {}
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

    private fun checkGuard(condition: String, unsafeCalls: Set<Int>) {
        val body = """
            fun example() {
                if ($condition) {
                    Calls.api30()${if (1 in unsafeCalls) " // error" else ""}
                    Calls.api31()${if (2 in unsafeCalls) " // error" else ""}
                } else {
                    Calls.api30()${if (3 in unsafeCalls) " // error" else ""}
                    Calls.api31()${if (4 in unsafeCalls) " // error" else ""}
                }
            }
        """.trimIndent()
        checkApis(body)
    }

    private fun checkApis(body: String) {
        val source = """
            package test
            import com.highcapable.betterandroid.system.extension.utils.AndroidVersion
        """.trimIndent() + "\n" + body
        val expectedLines = source.lines().mapIndexedNotNull { index, line ->
            (index + 1).takeIf { line.endsWith("// error") }
        }.toSet()
        listOf(androidVersion, androidVersionBytecode).forEach { dependency ->
            TestLintTask.lint().issues(ApiDetector.UNSUPPORTED)
                .files(TestFiles.manifest().minSdk(21), *annotations, calls, dependency, TestFiles.kotlin("src/test/Example.kt", source))
                .testModes(TestMode.DEFAULT)
                .run().check({ output ->
                    val actualLines = Regex("src/test/Example\\.kt:(\\d+): Error:.*\\[NewApi]")
                        .findAll(output).map { it.groupValues[1].toInt() }.toSet()
                    Assert.assertEquals(output, expectedLines, actualLines)
                    Assert.assertFalse(output, output.contains("[LintError]"))
                })
        }
    }

    private fun checkFix(operator: String, right: String, replacement: String) {
        val before = "Build.VERSION.SDK_INT $operator $right"
        val member = if (operator == ">=") "isAtLeast" else "code"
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
                Fix for src/test/Example.kt line 6: Replace with 'AndroidVersion.$member':
                @@ -4 +4
                + import com.highcapable.betterandroid.system.extension.utils.AndroidVersion
                @@ -6 +7
                - fun example() = $before
                + fun example() = $replacement
                """
            )
    }
}