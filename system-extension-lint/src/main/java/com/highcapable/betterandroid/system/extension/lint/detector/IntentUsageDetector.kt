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
 * This file is created by fankes on 2026/5/13.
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
import com.highcapable.betterandroid.system.extension.lint.detector.matcher.ComponentUsageMatcher
import org.jetbrains.kotlin.analysis.api.analyze
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.uast.UCallExpression

class IntentUsageDetector : Detector(), Detector.UastScanner {

    companion object {

        val ISSUE = Issue.create(
            id = "ReplaceWithIntentExtension",
            briefDescription = "Use system-extension's intent extensions instead",
            explanation = """
                Using component-targeted `Intent` constructors, `IntentCompat` or typed `Intent` access APIs can be simplified \
                by using extensions from BetterAndroid system-extension library.

                See the documentation for more details:
                - English: https://betterandroid.github.io/BetterAndroid/en/library/system-extension#intent-extension
                - 简体中文: https://betterandroid.github.io/BetterAndroid/zh-cn/library/system-extension#intent-extension

                The `Intent.kt` provides:
                - Generic component-targeted `Intent(...)` helpers
                - Parcelable and Serializable extra access extensions
                - Parcelable array and ArrayList access extensions

                Examples:
                ```kotlin
                // Before
                Intent(context, DemoActivity::class.java)
                Intent(Intent.ACTION_VIEW, uri, context, DemoActivity::class.java)
                IntentCompat.getParcelableExtra(intent, "parcelable", type)
                IntentCompat.getSerializableExtra(intent, "serializable", serializableType)
                IntentCompat.getParcelableArrayExtra(intent, "array", type)
                IntentCompat.getParcelableArrayListExtra<DemoParcelable>(intent, "list", type)
                intent.getParcelableExtra<DemoParcelable>("typed", DemoParcelable::class.java)
                intent.getSerializableExtra<DemoSerializable>("typed", DemoSerializable::class.java)
                intent.getParcelableExtra<Parcelable>("required") as DemoParcelable
                intent.getParcelableExtra<Parcelable>("optional") as? DemoParcelable
                intent.getParcelableExtra<DemoParcelable>("asserted")!!
                intent.getSerializableExtra("required") as DemoSerializable
                intent.getSerializableExtra("optional") as? DemoSerializable

                // After
                Intent<DemoActivity>(context)
                Intent<DemoActivity>(Intent.ACTION_VIEW, uri, context)
                intent.getParcelableExtraCompat(name = "parcelable", type = type)
                intent.getSerializableExtraCompat(name = "serializable", type = serializableType)
                intent.getParcelableArrayExtraCompat(name = "array", type = type)
                intent.getParcelableArrayListExtraCompat<DemoParcelable>(name = "list", type = type)
                intent.getParcelableExtraCompat<DemoParcelable>(name = "typed", type = DemoParcelable::class.java)
                intent.getSerializableExtraCompat<DemoSerializable>(name = "typed", type = DemoSerializable::class.java)
                intent.getParcelableExtraCompat<DemoParcelable>("required")!!
                intent.getParcelableExtraCompat<DemoParcelable>("optional")
                intent.getParcelableExtraCompat<DemoParcelable>("asserted")!!
                intent.getSerializableExtraCompat<DemoSerializable>("required")!!
                intent.getSerializableExtraCompat<DemoSerializable>("optional")
                ```
            """.trimIndent(),
            category = Category.PRODUCTIVITY,
            priority = 5,
            severity = Severity.INFORMATIONAL,
            implementation = Implementation(IntentUsageDetector::class.java, Scope.JAVA_FILE_SCOPE)
        )
    }

    override fun getApplicableUastTypes() = listOf(UCallExpression::class.java)

    override fun createUastHandler(context: JavaContext) = context.createKotlinOnlyUastHandler(object : UElementHandler() {

        override fun visitCallExpression(node: UCallExpression) {
            val call = node.sourcePsi as? KtCallExpression ?: return
            val match = analyze(call) {
                ComponentUsageMatcher(context, this).match(node, ComponentUsageMatcher.Component.INTENT)
            } ?: return
            val replacement = match.replacement
            val message = if (replacement == null)
                "Consider using `Intent.${match.function}()`"
            else "Can be replaced with `${match.displayReplacement}`"

            context.report(
                issue = ISSUE,
                scope = node,
                location = context.getLocation(match.expression),
                message = message,
                quickfixData = replacement?.let {
                    buildReplaceFix(
                        "Replace with '${match.function}'",
                        it,
                        "${DeclaredSymbol.COMPONENT_PACKAGE}.${match.function}",
                        *match.imports.toTypedArray()
                    )
                }
            )
        }
    })
}