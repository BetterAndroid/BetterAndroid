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
 * This file is created by fankes on 2025/12/16.
 */
package com.highcapable.betterandroid.system.extension.lint.detector

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.highcapable.betterandroid.system.extension.lint.DeclaredSymbol
import com.highcapable.betterandroid.system.extension.lint.detector.extension.buildReplaceFix
import com.highcapable.betterandroid.system.extension.lint.detector.extension.createKotlinOnlyUastHandler
import com.highcapable.betterandroid.system.extension.lint.detector.extension.unwrapParenthesized
import com.intellij.psi.PsiField
import org.jetbrains.uast.UBinaryExpression
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UExpression
import org.jetbrains.uast.UParenthesizedExpression
import org.jetbrains.uast.UQualifiedReferenceExpression
import org.jetbrains.uast.UReferenceExpression
import org.jetbrains.uast.UastBinaryOperator

class AndroidVersionUsageDetector : Detector(), Detector.UastScanner {

    companion object {

        private const val BUILD_CLASS = "android.os.Build"
        private const val GET_MAJOR_SDK_VERSION_METHOD = "getMajorSdkVersion"
        private const val GET_MINOR_SDK_VERSION_METHOD = "getMinorSdkVersion"

        private const val BUILD_VERSION_NAME = "Build.VERSION"
        private const val BUILD_VERSION_CLASS = "android.os.$BUILD_VERSION_NAME"
        private const val BUILD_VERSION_CODES_NAME = "Build.VERSION_CODES"
        private const val BUILD_VERSION_CODES_CLASS = "android.os.$BUILD_VERSION_CODES_NAME"
        private const val BUILD_VERSION_CODES_FULL_NAME = "Build.VERSION_CODES_FULL"
        private const val BUILD_VERSION_CODES_FULL_CLASS = "android.os.$BUILD_VERSION_CODES_FULL_NAME"
        private const val SDK_INT_FIELD = "SDK_INT"
        private const val SDK_INT_FULL_FIELD = "SDK_INT_FULL"
        private const val RELEASE_FIELD = "RELEASE"

        private const val ANDROID_VERSION_NAME = "AndroidVersion"
        private const val ANDROID_VERSION_CLASS = "${DeclaredSymbol.UTILS_PACKAGE}.$ANDROID_VERSION_NAME"
        private const val ANDROID_VERSION_CODE_FIELD = "code"
        private const val ANDROID_VERSION_FULL_CODE_FIELD = "fullCode"
        private const val ANDROID_VERSION_FULL_NAME = "$ANDROID_VERSION_NAME.Full"
        private const val ANDROID_VERSION_NAME_FIELD = "name"

        private const val IS_AT_LEAST_FUNCTION = "isAtLeast"
        private const val MAJOR_SDK_FUNCTION = "majorSdk"
        private const val MINOR_SDK_FUNCTION = "minorSdk"

        private val VERSION_CODE_MAPPING = mapOf(
            "BASE" to "B",
            "BASE_1_1" to "B_1_1",
            "CUPCAKE" to "C",
            "DONUT" to "D",
            "ECLAIR" to "E",
            "ECLAIR_0_1" to "E_0_1",
            "ECLAIR_MR1" to "E_MR1",
            "FROYO" to "FROYO",
            "GINGERBREAD" to "G",
            "GINGERBREAD_MR1" to "G_MR1",
            "HONEYCOMB" to "H",
            "HONEYCOMB_MR1" to "H_MR1",
            "HONEYCOMB_MR2" to "H_MR2",
            "ICE_CREAM_SANDWICH" to "I",
            "ICE_CREAM_SANDWICH_MR1" to "I_MR1",
            "JELLY_BEAN" to "J",
            "JELLY_BEAN_MR1" to "J_MR1",
            "JELLY_BEAN_MR2" to "J_MR2",
            "KITKAT" to "K",
            "KITKAT_WATCH" to "K_W",
            "LOLLIPOP" to "L",
            "LOLLIPOP_MR1" to "L_MR1",
            "M" to "M",
            "N" to "N",
            "N_MR1" to "N_MR1",
            "O" to "O",
            "O_MR1" to "O_MR1",
            "P" to "P",
            "Q" to "Q",
            "R" to "R",
            "S" to "S",
            "S_V2" to "S_V2",
            "TIRAMISU" to "T",
            "UPSIDE_DOWN_CAKE" to "U",
            "VANILLA_ICE_CREAM" to "V",
            "BAKLAVA" to "BAKLAVA",
            "CINNAMON_BUN" to "CINNAMON_BUN"
        )

        private val VERSION_CODE_FULL_MAPPING = VERSION_CODE_MAPPING + mapOf(
            "BAKLAVA_1" to "BAKLAVA_1",
            "CINNAMON_BUN_1" to "CINNAMON_BUN_1",
            "CINNAMON_BUN_2" to "CINNAMON_BUN_2"
        )

        val ISSUE = Issue.create(
            id = "ReplaceWithAndroidVersion",
            briefDescription = "Use system-extension's AndroidVersion instead",
            explanation = """
                Using direct `Build.VERSION` access, SDK version extraction or `SDK_INT` / `SDK_INT_FULL` comparisons can be \
                simplified by using `AndroidVersion` from BetterAndroid system-extension library.

                See the documentation for more details:
                - English: https://betterandroid.github.io/BetterAndroid/en/library/system-extension#system-information
                - 简体中文: https://betterandroid.github.io/BetterAndroid/zh-cn/library/system-extension#system-information

                The `AndroidVersion` provides:
                - Direct version name, version code and full version code access
                - Major and minor SDK version extraction
                - Type-safe version constants (AndroidVersion.T, AndroidVersion.Full.BAKLAVA_1, etc.)
                - Minimum major/full version checks with isAtLeast and other comparisons with code or fullCode
                - Better readability and maintainability

                Examples:
                ```kotlin
                // Before
                val versionCode = Build.VERSION.SDK_INT
                val fullVersionCode = Build.VERSION.SDK_INT_FULL
                val versionName = Build.VERSION.RELEASE
                val major = Build.getMajorSdkVersion(fullVersionCode)
                val minor = Build.getMinorSdkVersion(fullVersionCode)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    // Do something for Android T (API 33) and above.
                }
                if (Build.VERSION.SDK_INT_FULL >= Build.VERSION_CODES_FULL.BAKLAVA_1) {
                    // Do something for Android BAKLAVA_1 (API 36.1) and above.
                }

                // After
                val versionCode = AndroidVersion.code
                val fullVersionCode = AndroidVersion.fullCode
                val versionName = AndroidVersion.name
                val major = AndroidVersion.majorSdk(fullVersionCode)
                val minor = AndroidVersion.minorSdk(fullVersionCode)
                if (AndroidVersion.isAtLeast(AndroidVersion.T)) {
                    // Do something for Android T (API 33) and above.
                }
                if (AndroidVersion.isAtLeast(AndroidVersion.Full.BAKLAVA_1)) {
                    // Do something for Android BAKLAVA_1 (API 36.1) and above.
                }
                ```
            """.trimIndent(),
            category = Category.PRODUCTIVITY,
            priority = 5,
            severity = Severity.INFORMATIONAL,
            implementation = Implementation(
                AndroidVersionUsageDetector::class.java,
                Scope.JAVA_FILE_SCOPE
            )
        )
    }

    override fun getApplicableUastTypes() = listOf(
        UBinaryExpression::class.java,
        UQualifiedReferenceExpression::class.java,
        UCallExpression::class.java
    )

    override fun createUastHandler(context: JavaContext) = context.createKotlinOnlyUastHandler(object : UElementHandler() {

        private val visitedBinaryExpressions = hashSetOf<Any>()

        override fun visitCallExpression(node: UCallExpression) {
            val function = when (node.methodName) {
                GET_MAJOR_SDK_VERSION_METHOD -> MAJOR_SDK_FUNCTION
                GET_MINOR_SDK_VERSION_METHOD -> MINOR_SDK_FUNCTION
                else -> return
            }
            val method = node.resolve() ?: return
            if (!context.evaluator.isMemberInClass(method, BUILD_CLASS)) return

            val argument = node.valueArguments.singleOrNull()?.let { it.sourcePsi?.text ?: it.asSourceString() } ?: return
            val replacement = "$ANDROID_VERSION_NAME.$function($argument)"

            reportAndFix(node, replacement, "$ANDROID_VERSION_NAME.$function")
        }

        override fun visitBinaryExpression(node: UBinaryExpression) {
            node.sourcePsi?.let { if (!visitedBinaryExpressions.add(it)) return }

            // Detect comparison expressions on `Build.VERSION.SDK_INT` or `SDK_INT_FULL`.
            val leftOperand = node.leftOperand
            val rightOperand = node.rightOperand

            val codeField = buildVersionCodeField(leftOperand) ?: return

            val operator = node.operator

            // Handle Kotlin's `in` operator for range checks.
            if (operator.text == "in") {
                val receiverText = rightOperand.asSourceString()
                val convertedRange = convertVersionCodesInRange(receiverText)
                val replacement = "$ANDROID_VERSION_NAME.$codeField in $convertedRange"
                reportAndFix(node, replacement, "$ANDROID_VERSION_NAME.$codeField")
                return
            }

            if (operator != UastBinaryOperator.GREATER_OR_EQUALS && operator != UastBinaryOperator.GREATER &&
                operator != UastBinaryOperator.LESS_OR_EQUALS && operator != UastBinaryOperator.LESS
            ) return

            val rightValue = convertVersionCode(rightOperand.sourcePsi?.text ?: rightOperand.asSourceString())
            val usesFunction = operator == UastBinaryOperator.GREATER_OR_EQUALS
            val member = if (usesFunction) IS_AT_LEAST_FUNCTION else codeField
            val replacement = if (usesFunction) "$ANDROID_VERSION_NAME.$member($rightValue)"
            else "$ANDROID_VERSION_NAME.$member ${operator.text} $rightValue"

            reportAndFix(node, replacement, "$ANDROID_VERSION_NAME.$member")
        }

        override fun visitQualifiedReferenceExpression(node: UQualifiedReferenceExpression) {
            // Exclude cases already in binary expressions (those will be handled in `visitBinaryExpression`).
            var parent = node.uastParent
            while (parent is UParenthesizedExpression) parent = parent.uastParent
            if (parent is UBinaryExpression) return

            val selector = node.selector
            val resolved = (selector as? UReferenceExpression)?.resolve()
            val containingClass = (resolved as? PsiField)?.containingClass

            if (containingClass?.qualifiedName == BUILD_VERSION_CLASS) when (selector.resolvedName) {
                SDK_INT_FIELD, SDK_INT_FULL_FIELD -> {
                    val codeField = if (selector.resolvedName == SDK_INT_FULL_FIELD) ANDROID_VERSION_FULL_CODE_FIELD
                    else ANDROID_VERSION_CODE_FIELD

                    reportAndFix(
                        node = node,
                        replacement = "$ANDROID_VERSION_NAME.$codeField",
                        fixName = "$ANDROID_VERSION_NAME.$codeField"
                    )
                    return
                }
                RELEASE_FIELD -> {
                    reportAndFix(
                        node = node,
                        replacement = "$ANDROID_VERSION_NAME.$ANDROID_VERSION_NAME_FIELD",
                        fixName = "$ANDROID_VERSION_NAME.$ANDROID_VERSION_NAME_FIELD"
                    )
                    return
                }
            }

            val isFull = when (containingClass?.qualifiedName) {
                BUILD_VERSION_CODES_CLASS -> false
                BUILD_VERSION_CODES_FULL_CLASS -> true
                else -> return
            }
            val fieldName = selector.resolvedName ?: return
            val mapping = if (isFull) VERSION_CODE_FULL_MAPPING else VERSION_CODE_MAPPING
            val mappedName = mapping[fieldName] ?: return
            val owner = if (isFull) ANDROID_VERSION_FULL_NAME else ANDROID_VERSION_NAME
            val replacement = "$owner.$mappedName"

            reportAndFix(node, replacement, replacement)
        }

        private fun reportAndFix(node: UExpression, replacement: String, fixName: String) {
            val message = "Can be replaced with `$replacement`"

            context.report(
                issue = ISSUE,
                scope = node,
                location = context.getLocation(node),
                message = message,
                quickfixData = buildReplaceFix(
                    name = "Replace with '$fixName'",
                    replacement = replacement,
                    imports = arrayOf(ANDROID_VERSION_CLASS)
                )
            )
        }

        private fun buildVersionCodeField(expression: UExpression): String? {
            val reference = expression.unwrapParenthesized() as? UQualifiedReferenceExpression ?: return null
            val field = (reference.selector as? UReferenceExpression)?.resolve() as? PsiField ?: return null
            if (field.containingClass?.qualifiedName != BUILD_VERSION_CLASS) return null

            return when (field.name) {
                SDK_INT_FIELD -> ANDROID_VERSION_CODE_FIELD
                SDK_INT_FULL_FIELD -> ANDROID_VERSION_FULL_CODE_FIELD
                else -> null
            }
        }

        private fun convertVersionCode(code: String): String {
            val isFull = code.startsWith("$BUILD_VERSION_CODES_FULL_NAME.")
            val prefix = if (isFull) "$BUILD_VERSION_CODES_FULL_NAME." else "$BUILD_VERSION_CODES_NAME."
            if (!code.startsWith(prefix)) return code

            val mapping = if (isFull) VERSION_CODE_FULL_MAPPING else VERSION_CODE_MAPPING
            val owner = if (isFull) ANDROID_VERSION_FULL_NAME else ANDROID_VERSION_NAME

            return mapping[code.removePrefix(prefix)]?.let { "$owner.$it" } ?: code
        }

        private fun convertVersionCodesInRange(rangeText: String): String {
            // Handle ranges like `33..36` or `Build.VERSION_CODES.TIRAMISU..Build.VERSION_CODES.BAKLAVA`.
            val [bounds, separator] = when {
                rangeText.contains("..") -> rangeText.split("..") to ".."
                rangeText.contains("until") -> rangeText.split("until") to " until "
                else -> return rangeText
            }
            if (bounds.size != 2) return rangeText

            val start = convertVersionCode(bounds[0].trim())
            val end = convertVersionCode(bounds[1].trim())

            return "$start$separator$end"
        }
    })
}