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

class BundleUsageDetector : Detector(), Detector.UastScanner {

    companion object {

        val ISSUE = Issue.create(
            id = "ReplaceWithBundleExtension",
            briefDescription = "Use system-extension's bundle extensions instead",
            explanation = """
                Using `BundleCompat` or typed `Bundle` access APIs can be simplified by using extensions from \
                BetterAndroid system-extension library.

                See the documentation for more details:
                - English: https://betterandroid.github.io/BetterAndroid/en/library/system-extension#bundle-extension
                - 简体中文: https://betterandroid.github.io/BetterAndroid/zh-cn/library/system-extension#bundle-extension

                The `Bundle.kt` provides:
                - Parcelable and Serializable access extensions
                - Parcelable array, ArrayList and SparseArray access extensions

                Examples:
                ```kotlin
                // Before
                BundleCompat.getParcelable(bundle, "parcelable", type)
                BundleCompat.getSerializable(bundle, "serializable", serializableType)
                BundleCompat.getParcelableArray(bundle, "array", type)
                BundleCompat.getParcelableArrayList<DemoParcelable>(bundle, "list", type)
                BundleCompat.getSparseParcelableArray<DemoParcelable>(bundle, "sparse", type)
                bundle.getParcelable<DemoParcelable>("typed", DemoParcelable::class.java)
                bundle.getSerializable<DemoSerializable>("typed", DemoSerializable::class.java)
                bundle.getParcelable<Parcelable>("required") as DemoParcelable
                bundle.getParcelable<Parcelable>("optional") as? DemoParcelable
                bundle.getParcelable<DemoParcelable>("asserted")!!
                bundle.getSerializable("required") as DemoSerializable
                bundle.getSerializable("optional") as? DemoSerializable

                // After
                bundle.getParcelableCompat(name = "parcelable", type = type)
                bundle.getSerializableCompat(name = "serializable", type = serializableType)
                bundle.getParcelableArrayCompat(name = "array", type = type)
                bundle.getParcelableArrayListCompat<DemoParcelable>(name = "list", type = type)
                bundle.getSparseParcelableArrayCompat<DemoParcelable>(name = "sparse", type = type)
                bundle.getParcelableCompat<DemoParcelable>(name = "typed", type = DemoParcelable::class.java)
                bundle.getSerializableCompat<DemoSerializable>(name = "typed", type = DemoSerializable::class.java)
                bundle.getParcelableCompat<DemoParcelable>("required")!!
                bundle.getParcelableCompat<DemoParcelable>("optional")
                bundle.getParcelableCompat<DemoParcelable>("asserted")!!
                bundle.getSerializableCompat<DemoSerializable>("required")!!
                bundle.getSerializableCompat<DemoSerializable>("optional")
                ```
            """.trimIndent(),
            category = Category.PRODUCTIVITY,
            priority = 5,
            severity = Severity.INFORMATIONAL,
            implementation = Implementation(BundleUsageDetector::class.java, Scope.JAVA_FILE_SCOPE)
        )
    }

    override fun getApplicableUastTypes() = listOf(UCallExpression::class.java)

    override fun createUastHandler(context: JavaContext) = context.createKotlinOnlyUastHandler(object : UElementHandler() {

        override fun visitCallExpression(node: UCallExpression) {
            val call = node.sourcePsi as? KtCallExpression ?: return
            val match = analyze(call) {
                ComponentUsageMatcher(context, this).match(node, ComponentUsageMatcher.Component.BUNDLE)
            } ?: return
            val replacement = match.replacement
            val message = if (replacement == null)
                "Consider using `Bundle.${match.function}()`"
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