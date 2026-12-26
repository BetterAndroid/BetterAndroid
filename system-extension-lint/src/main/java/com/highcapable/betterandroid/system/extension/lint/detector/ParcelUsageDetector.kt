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

class ParcelUsageDetector : Detector(), Detector.UastScanner {

    companion object {

        val ISSUE = Issue.create(
            id = "ReplaceWithParcelExtension",
            briefDescription = "Use system-extension's parcel extensions instead",
            explanation = """
                Using `ParcelCompat` or typed `Parcel` access APIs can be simplified by using extensions from \
                BetterAndroid system-extension library.

                See the documentation for more details:
                - English: https://betterandroid.github.io/BetterAndroid/en/library/system-extension#parcel-extension
                - 简体中文: https://betterandroid.github.io/BetterAndroid/zh-cn/library/system-extension#parcel-extension

                The `Parcel.kt` provides:
                - Parcelable and Serializable reads with explicit ClassLoader support
                - Array, ArrayList, SparseArray, List and Map reads
                - Parcelable array, List and Creator reads
                - Compatible Boolean reads and writes

                Examples:
                ```kotlin
                // Before
                ParcelCompat.readParcelable<DemoParcelable>(parcel, loader, type)
                ParcelCompat.readSerializable<DemoSerializable>(parcel, loader, serializableType)
                ParcelCompat.readArray<DemoParcelable>(parcel, loader, type)
                ParcelCompat.readArrayList<DemoParcelable>(parcel, loader, type)
                ParcelCompat.readSparseArray<DemoParcelable>(parcel, loader, type)
                ParcelCompat.readHashMap<String, DemoParcelable>(parcel, loader, keyType, valueType)
                ParcelCompat.readList<DemoParcelable>(parcel, list, loader, type)
                ParcelCompat.readMap<String, DemoParcelable>(parcel, map, loader, keyType, valueType)
                ParcelCompat.readParcelableArrayTyped<DemoParcelable>(parcel, loader, type)
                ParcelCompat.readParcelableList<DemoParcelable>(parcel, list, loader, type)
                ParcelCompat.readParcelableCreator<DemoParcelable>(parcel, loader, type)
                ParcelCompat.readBoolean(parcel)
                ParcelCompat.writeBoolean(parcel, value)

                // After
                parcel.readParcelableCompat<DemoParcelable>(loader = loader, type = type)
                parcel.readSerializableCompat<DemoSerializable>(loader = loader, type = serializableType)
                parcel.readArrayCompat<DemoParcelable>(loader = loader, type = type)
                parcel.readArrayListCompat<DemoParcelable>(loader = loader, type = type)
                parcel.readSparseArrayCompat<DemoParcelable>(loader = loader, type = type)
                parcel.readHashMapCompat<String, DemoParcelable>(loader = loader, keyType = keyType, valueType = valueType)
                parcel.readListCompat<DemoParcelable>(outVal = list, loader = loader, type = type)
                parcel.readMapCompat<String, DemoParcelable>(outVal = map, loader = loader, keyType = keyType, valueType = valueType)
                parcel.readParcelableArrayTypedCompat<DemoParcelable>(loader = loader, type = type)
                parcel.readParcelableListCompat<DemoParcelable>(list = list, loader = loader, type = type)
                parcel.readParcelableCreatorCompat<DemoParcelable>(loader = loader, type = type)
                parcel.readBooleanCompat()
                parcel.writeBooleanCompat(value = value)
                ```
            """.trimIndent(),
            category = Category.PRODUCTIVITY,
            priority = 5,
            severity = Severity.INFORMATIONAL,
            implementation = Implementation(ParcelUsageDetector::class.java, Scope.JAVA_FILE_SCOPE)
        )
    }

    override fun getApplicableUastTypes() = listOf(UCallExpression::class.java)

    override fun createUastHandler(context: JavaContext) = context.createKotlinOnlyUastHandler(object : UElementHandler() {

        override fun visitCallExpression(node: UCallExpression) {
            val call = node.sourcePsi as? KtCallExpression ?: return
            val match = analyze(call) {
                ComponentUsageMatcher(context, this).match(node, ComponentUsageMatcher.Component.PARCEL)
            } ?: return
            val replacement = match.replacement
            val message = if (replacement == null)
                "Consider using `Parcel.${match.function}()`"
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