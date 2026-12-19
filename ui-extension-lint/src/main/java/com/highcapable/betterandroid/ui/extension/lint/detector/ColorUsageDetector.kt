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
 * This file is created by fankes on 2026/12/19.
 */
package com.highcapable.betterandroid.ui.extension.lint.detector

import com.android.tools.lint.client.api.UElementHandler
import com.android.tools.lint.detector.api.Category
import com.android.tools.lint.detector.api.ConstantEvaluator
import com.android.tools.lint.detector.api.Detector
import com.android.tools.lint.detector.api.Implementation
import com.android.tools.lint.detector.api.Issue
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.Scope
import com.android.tools.lint.detector.api.Severity
import com.highcapable.betterandroid.ui.extension.lint.DeclaredSymbol
import com.highcapable.betterandroid.ui.extension.lint.detector.extension.asCall
import com.highcapable.betterandroid.ui.extension.lint.detector.extension.asPropertyAccess
import com.highcapable.betterandroid.ui.extension.lint.detector.extension.buildReplaceFix
import com.highcapable.betterandroid.ui.extension.lint.detector.extension.createKotlinOnlyUastHandler
import com.highcapable.betterandroid.ui.extension.lint.detector.extension.findContainingStatement
import com.highcapable.betterandroid.ui.extension.lint.detector.extension.unwrapParenthesized
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiMethod
import com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.analysis.api.analyze
import org.jetbrains.kotlin.analysis.api.resolution.singleFunctionCallOrNull
import org.jetbrains.kotlin.analysis.api.resolution.symbol
import org.jetbrains.kotlin.analysis.api.symbols.KaConstructorSymbol
import org.jetbrains.kotlin.idea.references.mainReference
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.name.Name
import org.jetbrains.kotlin.psi.KtBlockExpression
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtConstantExpression
import org.jetbrains.kotlin.psi.KtDotQualifiedExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNameReferenceExpression
import org.jetbrains.kotlin.psi.KtNamedDeclaration
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtParenthesizedExpression
import org.jetbrains.kotlin.psi.KtProperty
import org.jetbrains.kotlin.psi.KtReferenceExpression
import org.jetbrains.kotlin.psi.KtThisExpression
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UExpression
import org.jetbrains.uast.toUElementOfType

class ColorUsageDetector : Detector(), Detector.UastScanner {

    companion object {

        private const val COLOR_CLASS = "android.graphics.Color"
        private const val COLOR_UTILS_CLASS = "androidx.core.graphics.ColorUtils"
        private const val COLOR_STATE_LIST_CLASS = "android.content.res.ColorStateList"

        private const val VALUE_OF_METHOD = "valueOf"
        private const val COMPOSITE_COLORS_METHOD = "compositeColors"
        private const val CALCULATE_CONTRAST_METHOD = "calculateContrast"
        private const val CALCULATE_MINIMUM_ALPHA_METHOD = "calculateMinimumAlpha"
        private const val SET_ALPHA_COMPONENT_METHOD = "setAlphaComponent"
        private const val BLEND_ARGB_METHOD = "blendARGB"
        private const val HSL_TO_COLOR_METHOD = "HSLToColor"
        private const val COLOR_TO_HSL_METHOD = "colorToHSL"
        private const val LUMINANCE_METHOD = "luminance"
        private const val RGB_METHOD = "rgb"
        private const val ARGB_METHOD = "argb"
        private const val HSV_TO_COLOR_METHOD = "HSVToColor"
        private const val COLOR_TO_HSV_METHOD = "colorToHSV"
        private const val COERCE_IN_METHOD = "coerceIn"

        private const val TO_COLOR_STATE_LIST_FUNCTION = "toColorStateList"
        private const val COMPOSITE_COLOR_OVER_FUNCTION = "compositeColorOver"
        private const val CALCULATE_COLOR_CONTRAST_FUNCTION = "calculateColorContrast"
        private const val MINIMUM_COLOR_ALPHA_FUNCTION = "minimumColorAlpha"
        private const val LUMINANCE_COMPAT_PROPERTY = "luminanceCompat"
        private const val RGB_COMPAT_FUNCTION = "rgbCompat"
        private const val ARGB_COMPAT_FUNCTION = "argbCompat"
        private const val WITH_ALPHA_COLOR_FUNCTION = "withAlphaColor"
        private const val BLEND_ARGB_FUNCTION = "blendArgb"
        private const val HSL_COLOR_FUNCTION = "hslColor"
        private const val HSV_COLOR_FUNCTION = "hsvColor"
        private const val TO_HSL_COLOR_FUNCTION = "toHslColor"
        private const val TO_HSV_COLOR_FUNCTION = "toHsvColor"

        private const val INT_TYPE = "int"
        private const val FLOAT_TYPE = "float"
        private const val FLOAT_ARRAY_TYPE = "float[]"
        private const val FLOAT_ARRAY_CLASS = "kotlin.FloatArray"
        private const val FLOAT_ARRAY_OF_FUNCTION = "kotlin.floatArrayOf"
        private const val RANGES_KT_CLASS_PREFIX = "kotlin.ranges.RangesKt"

        private val COLOR_EXTENSION_NAMES = setOf(
            TO_COLOR_STATE_LIST_FUNCTION,
            COMPOSITE_COLOR_OVER_FUNCTION,
            CALCULATE_COLOR_CONTRAST_FUNCTION,
            MINIMUM_COLOR_ALPHA_FUNCTION,
            LUMINANCE_COMPAT_PROPERTY,
            RGB_COMPAT_FUNCTION,
            ARGB_COMPAT_FUNCTION,
            WITH_ALPHA_COLOR_FUNCTION,
            BLEND_ARGB_FUNCTION,
            HSL_COLOR_FUNCTION,
            HSV_COLOR_FUNCTION,
            TO_HSL_COLOR_FUNCTION,
            TO_HSV_COLOR_FUNCTION
        )

        val ISSUE = Issue.create(
            id = "ReplaceWithColorExtension",
            briefDescription = "Use ui-extension's color extensions instead",
            explanation = """
                Using `Color`, `ColorStateList` or `ColorUtils` color APIs can be simplified by using \
                color extensions from BetterAndroid ui-extension library.

                See the documentation for more details:
                - English: https://betterandroid.github.io/BetterAndroid/en/library/ui-extension#color-extension
                - 简体中文: https://betterandroid.github.io/BetterAndroid/zh-cn/library/ui-extension#color-extension

                The `Color.kt` provides:
                - Color composition, contrast and component conversion extensions
                - Compatibility APIs for luminance and normalized RGB / ARGB creation
                - Alpha and ARGB blending helpers with clamped input ranges

                Unknown alpha or blend ratio ranges are reported without a Quick Fix because the \
                original methods have different boundary behavior.

                Examples:
                ```kotlin
                // Before
                ColorStateList.valueOf(color)
                ColorUtils.compositeColors(foreground, background)
                ColorUtils.calculateContrast(foreground, background)
                ColorUtils.calculateMinimumAlpha(foreground, background, 4.5f)
                Color.luminance(color)
                Color.rgb(0.2f, 0.4f, 0.6f)
                Color.argb(1f, 0.2f, 0.4f, 0.6f)
                ColorUtils.setAlphaComponent(color, 128)
                ColorUtils.blendARGB(color1, color2, 0.5f)
                ColorUtils.HSLToColor(floatArrayOf(hue, saturation, lightness))
                Color.HSVToColor(floatArrayOf(hue, saturation, value))
                val hsl = FloatArray(3)
                ColorUtils.colorToHSL(color, hsl)
                val hsv = FloatArray(3)
                Color.colorToHSV(color, hsv)

                // After
                color.toColorStateList()
                foreground.compositeColorOver(background)
                foreground.calculateColorContrast(background)
                foreground.minimumColorAlpha(background, 4.5f)
                color.luminanceCompat
                rgbCompat(0.2f, 0.4f, 0.6f)
                argbCompat(1f, 0.2f, 0.4f, 0.6f)
                color.withAlphaColor(128)
                blendArgb(color1, color2, 0.5f)
                hslColor(hue, saturation, lightness)
                hsvColor(hue, saturation, value)
                val hsl = color.toHslColor()
                val hsv = color.toHsvColor()
                ```
            """.trimIndent(),
            category = Category.PRODUCTIVITY,
            priority = 5,
            severity = Severity.INFORMATIONAL,
            implementation = Implementation(
                ColorUsageDetector::class.java,
                Scope.JAVA_FILE_SCOPE
            )
        )
    }

    override fun getApplicableUastTypes() = listOf(UCallExpression::class.java)

    override fun createUastHandler(context: JavaContext) = context.createKotlinOnlyUastHandler(object : UElementHandler() {

        override fun visitCallExpression(node: UCallExpression) {
            val method = node.resolve() ?: return
            val owner = method.containingClass?.qualifiedName ?: return
            if (owner !in setOf(COLOR_CLASS, COLOR_UTILS_CLASS, COLOR_STATE_LIST_CLASS)) return

            val call = node.sourcePsi as? KtCallExpression ?: return
            if (call.isInsideImplementation()) return

            val target = resolveColorExtension(method, owner) ?: return
            val arguments = method.parameterList.parameters.indices.map { node.getArgumentForParameter(it) ?: return }
            if (!call.hasOrderedArguments(arguments)) return

            val fullCall = call.fullCall()

            if (target == WITH_ALPHA_COLOR_FUNCTION || target == BLEND_ARGB_FUNCTION) {
                val rangeArgument = arguments.last()
                val value = ConstantEvaluator.evaluate(context, rangeArgument)
                    ?: call.valueArguments.last().getArgumentExpression()?.let { expression ->
                        analyze(expression) { expression.evaluate()?.value }
                    }

                val safe = when (target) {
                    WITH_ALPHA_COLOR_FUNCTION -> when (value) {
                        is Int -> if (value !in 0..255) return else true
                        else -> rangeArgument.isClampedInt(context)
                    }
                    else -> when (value) {
                        is Number -> if (!value.toFloat().isFinite() || value.toFloat() !in 0f..1f) return else true
                        else -> false
                    }
                }

                if (!safe) {
                    reportUnknownRange(node, call, target)
                    return
                }
            }

            if (call.hasConflict(target)) return

            when (target) {
                TO_HSL_COLOR_FUNCTION, TO_HSV_COLOR_FUNCTION -> reportArrayInitialization(node, call, target)
                HSL_COLOR_FUNCTION, HSV_COLOR_FUNCTION -> reportReplacement(
                    node = node,
                    replaced = fullCall,
                    replacement = createArrayFactoryReplacement(call, target) ?: return,
                    target = target
                )
                RGB_COMPAT_FUNCTION, ARGB_COMPAT_FUNCTION, BLEND_ARGB_FUNCTION -> reportReplacement(
                    node = node,
                    replaced = fullCall,
                    replacement = target + (call.valueArgumentList?.text ?: return),
                    target = target
                )
                else -> reportReplacement(
                    node = node,
                    replaced = fullCall,
                    replacement = call.createExtensionReplacement(target, target == LUMINANCE_COMPAT_PROPERTY) ?: return,
                    target = target
                )
            }
        }

        private fun resolveColorExtension(method: PsiMethod, owner: String) = when (owner) {
            COLOR_STATE_LIST_CLASS -> if (method.matches(VALUE_OF_METHOD, INT_TYPE)) TO_COLOR_STATE_LIST_FUNCTION else null
            COLOR_UTILS_CLASS -> when {
                method.matches(COMPOSITE_COLORS_METHOD, INT_TYPE, INT_TYPE) -> COMPOSITE_COLOR_OVER_FUNCTION
                method.matches(CALCULATE_CONTRAST_METHOD, INT_TYPE, INT_TYPE) -> CALCULATE_COLOR_CONTRAST_FUNCTION
                method.matches(CALCULATE_MINIMUM_ALPHA_METHOD, INT_TYPE, INT_TYPE, FLOAT_TYPE) -> MINIMUM_COLOR_ALPHA_FUNCTION
                method.matches(SET_ALPHA_COMPONENT_METHOD, INT_TYPE, INT_TYPE) -> WITH_ALPHA_COLOR_FUNCTION
                method.matches(BLEND_ARGB_METHOD, INT_TYPE, INT_TYPE, FLOAT_TYPE) -> BLEND_ARGB_FUNCTION
                method.matches(HSL_TO_COLOR_METHOD, FLOAT_ARRAY_TYPE) -> HSL_COLOR_FUNCTION
                method.matches(COLOR_TO_HSL_METHOD, INT_TYPE, FLOAT_ARRAY_TYPE) -> TO_HSL_COLOR_FUNCTION
                else -> null
            }
            else -> when {
                method.matches(LUMINANCE_METHOD, INT_TYPE) && method.returnType?.canonicalText == FLOAT_TYPE -> LUMINANCE_COMPAT_PROPERTY
                method.matches(RGB_METHOD, FLOAT_TYPE, FLOAT_TYPE, FLOAT_TYPE) -> RGB_COMPAT_FUNCTION
                method.matches(ARGB_METHOD, FLOAT_TYPE, FLOAT_TYPE, FLOAT_TYPE, FLOAT_TYPE) -> ARGB_COMPAT_FUNCTION
                method.matches(HSV_TO_COLOR_METHOD, FLOAT_ARRAY_TYPE) -> HSV_COLOR_FUNCTION
                method.matches(COLOR_TO_HSV_METHOD, INT_TYPE, FLOAT_ARRAY_TYPE) -> TO_HSV_COLOR_FUNCTION
                else -> null
            }
        }

        private fun reportUnknownRange(node: UCallExpression, call: KtCallExpression, target: String) {
            val message = if (target == WITH_ALPHA_COLOR_FUNCTION)
                "$WITH_ALPHA_COLOR_FUNCTION clamps alpha to 0–255, while $SET_ALPHA_COMPONENT_METHOD throws for out-of-range values. " +
                    "Review the range before migrating."
            else "$BLEND_ARGB_FUNCTION clamps ratio to 0–1, while $BLEND_ARGB_METHOD does not clamp it. Review the range before migrating."

            context.report(
                issue = ISSUE,
                scope = node,
                location = context.getLocation(call.fullCall()),
                message = message
            )
        }

        private fun createArrayFactoryReplacement(call: KtCallExpression, target: String): String? {
            val array = call.valueArguments.singleOrNull()?.getArgumentExpression()?.resolveCallExpression() ?: return null
            if (array.callableId() != FLOAT_ARRAY_OF_FUNCTION) return null
            if (array.valueArguments.size != 3 || array.valueArguments.any { it.getSpreadElement() != null }) return null
            if (array.valueArguments.any {
                    it.getArgumentExpression()?.toUElementOfType<UExpression>()?.getExpressionType()?.canonicalText != FLOAT_TYPE
                }) return null

            val inner = array.valueArgumentList ?: return null
            val outerArgument = call.valueArguments.single().getArgumentExpression() ?: return null
            val outerList = call.valueArgumentList ?: return null
            val outerComma = outerList.node.getChildren(null).firstOrNull { it.elementType == KtTokens.COMMA }
            val suffix = outerList.text.substring(
                outerArgument.textRange.endOffset - outerList.textRange.startOffset,
                outerList.text.length - 1
            )
            val trailing = if (outerComma != null) suffix.removeRange(
                outerComma.startOffset - outerArgument.textRange.endOffset,
                outerComma.startOffset - outerArgument.textRange.endOffset + 1
            ) else suffix

            return target + "(" +
                outerList.text.substring(1, outerArgument.textRange.startOffset - outerList.textRange.startOffset) +
                inner.text.substring(1, inner.text.length - 1) + trailing + ")"
        }

        private fun reportReplacement(node: UCallExpression, replaced: PsiElement, replacement: String, target: String) {
            if (!replaced.preservesComments(replacement)) return

            val location = context.getLocation(replaced)
            context.report(
                issue = ISSUE,
                scope = node,
                location = location,
                message = "Can be replaced with `$target`",
                quickfixData = buildReplaceFix(
                    name = "Replace with '$target'",
                    replacement = replacement,
                    imports = arrayOf("${DeclaredSymbol.GRAPHICS_PACKAGE}.$target"),
                    range = location,
                    shortenNames = false
                )
            )
        }

        private fun reportArrayInitialization(node: UCallExpression, call: KtCallExpression, target: String) {
            val statement = node.findContainingStatement()?.sourcePsi as? KtExpression ?: return
            if (statement != call.fullCall()) return

            val block = statement.parent as? KtBlockExpression ?: return
            val index = block.statements.indexOf(statement)
            val property = block.statements.getOrNull(index - 1) as? KtProperty ?: return
            if (property.isVar || property.hasDelegate() || property.annotationEntries.isNotEmpty() || property.modifierList != null) return

            val initializer = property.initializer ?: return
            val array = initializer.resolveCallExpression() ?: return
            if (array.callableId() != FLOAT_ARRAY_CLASS || array.lambdaArguments.isNotEmpty()) return

            val size = array.valueArguments.singleOrNull()?.getArgumentExpression()?.toUElementOfType<UExpression>() ?: return
            if (ConstantEvaluator.evaluate(context, size) != 3) return

            val outputReference = call.valueArguments[1].getArgumentExpression() as? KtReferenceExpression ?: return
            if (analyze(outputReference) { outputReference.mainReference.resolveToSymbol()?.psi } != property) return

            val color = call.valueArguments.first().getArgumentExpression() ?: return
            val references = PsiTreeUtil.findChildrenOfType(color, KtNameReferenceExpression::class.java)
            if (analyze(color) { references.any { it.mainReference.resolveToSymbol()?.psi == property } }) return

            val start = property.textRange.startOffset
            val end = statement.textRange.endOffset
            val source = context.getContents() ?: return
            val replacement = property.text.substring(0, initializer.textRange.startOffset - start) +
                (call.createExtensionReplacement(target, false, 1) ?: return) +
                source.substring(property.textRange.endOffset, statement.textRange.startOffset).takeIf { it.isNotBlank() }?.let { gap ->
                    if (gap.contains("//") || gap.contains("/*")) gap.trimEnd() else ""
                }.orEmpty()

            val original = source.substring(start, end)
            val comments = PsiTreeUtil.findChildrenOfType(block, PsiComment::class.java)
                .filter { it.textRange.startOffset >= start && it.textRange.endOffset <= end }
            if (comments.any { original.countOccurrences(it.text) != replacement.countOccurrences(it.text) }) return

            val location = context.getRangeLocation(property, 0, statement, 0)
            context.report(
                issue = ISSUE,
                scope = node,
                location = location,
                message = "Can be replaced with `$target`",
                quickfixData = buildReplaceFix(
                    name = "Replace with '$target'",
                    replacement = replacement,
                    imports = arrayOf("${DeclaredSymbol.GRAPHICS_PACKAGE}.$target"),
                    range = location,
                    shortenNames = false
                )
            )
        }

        private fun KtCallExpression.callableId() = analyze(this) {
            val symbol = resolveToCall()?.singleFunctionCallOrNull()?.symbol

            if (symbol is KaConstructorSymbol) symbol.containingClassId?.asSingleFqName()?.asString()
            else symbol?.callableId?.asSingleFqName()?.asString()
        }

        private fun PsiMethod.matches(name: String, vararg types: String) =
            this.name == name && parameterList.parameters.map { it.type.canonicalText } == types.toList()

        private fun KtCallExpression.hasOrderedArguments(arguments: List<UExpression>): Boolean {
            return valueArguments.size == arguments.size && valueArguments.none { it.isNamed() || it.getSpreadElement() != null } &&
                valueArguments.zip(arguments).all { [written, bound] ->
                    val expression = written.getArgumentExpression() ?: return false
                    val range = bound.sourcePsi?.textRange ?: return false

                    expression.textRange == range
                }
        }

        private fun KtCallExpression.fullCall(): KtExpression {
            val qualified = parent as? KtDotQualifiedExpression
            return if (qualified?.selectorExpression == this) qualified else this
        }

        private fun KtExpression.resolveCallExpression() =
            toUElementOfType<UExpression>().unwrapParenthesized().asCall()?.sourcePsi as? KtCallExpression

        private fun KtCallExpression.createExtensionReplacement(target: String, property: Boolean, droppedArguments: Int = 0): String? {
            val list = valueArgumentList ?: return null
            val receiver = valueArguments.firstOrNull()?.getArgumentExpression() ?: return null

            val source = list.text
            val offset = list.textRange.startOffset
            val comma = list.node.getChildren(null).firstOrNull { it.elementType == KtTokens.COMMA }
            val prefix = source.substring(1, receiver.textRange.startOffset - offset)
            val trailing = source.substring(receiver.textRange.endOffset - offset, comma?.startOffset?.minus(offset) ?: (source.length - 1))
            val receiverText = receiver.text + trailing

            val simple = receiver is KtConstantExpression || receiver is KtNameReferenceExpression ||
                receiver is KtCallExpression || receiver is KtDotQualifiedExpression ||
                receiver is KtThisExpression || receiver is KtParenthesizedExpression
            val access = if (simple && prefix.isBlank() && '\n' !in prefix && trailing.isBlank()) {
                if (receiver is KtThisExpression) "${receiver.text}.$target"
                else receiver.toUElementOfType<UExpression>()?.asPropertyAccess(target) ?: return null
            } else "($prefix$receiverText).$target"

            val rest = if (comma != null && droppedArguments == 0)
                source.substring(comma.startOffset + 1 - offset, source.length - 1).trimStart()
            else ""

            return access + if (property) "" else "($rest)"
        }

        private fun UExpression.isClampedInt(context: JavaContext): Boolean {
            val call = unwrapParenthesized().asCall() ?: return false
            val method = call.resolve() ?: return false

            return method.matches(COERCE_IN_METHOD, INT_TYPE, INT_TYPE, INT_TYPE) &&
                method.containingClass?.qualifiedName?.startsWith(RANGES_KT_CLASS_PREFIX) == true &&
                ConstantEvaluator.evaluate(context, call.getArgumentForParameter(1) ?: return false) == 0 &&
                ConstantEvaluator.evaluate(context, call.getArgumentForParameter(2) ?: return false) == 255
        }

        private fun KtCallExpression.isInsideImplementation(): Boolean {
            var element: PsiElement? = this

            while (element != null && element !is KtFile) {
                val declaration = element as? KtNamedDeclaration
                if ((declaration is KtNamedFunction || declaration is KtProperty) && declaration.parent is KtFile &&
                    declaration.fqName?.asString() in COLOR_EXTENSION_NAMES.map { "${DeclaredSymbol.GRAPHICS_PACKAGE}.$it" }
                ) return true

                element = element.parent
            }

            return false
        }

        private fun KtCallExpression.hasConflict(target: String): Boolean {
            val file = containingKtFile
            val expected = "${DeclaredSymbol.GRAPHICS_PACKAGE}.$target"

            return file.importDirectives.any {
                val importedName = it.aliasName ?: it.importedFqName?.shortName()?.asString()
                importedName == target && (it.importedFqName?.asString() != expected || it.aliasName != null)
            } || analyze(this) {
                file.scopeContext(this@hasConflict).compositeScope().callables(Name.identifier(target)).any {
                    it.callableId?.asSingleFqName()?.asString() != expected
                }
            }
        }

        private fun PsiElement.preservesComments(replacement: String) =
            PsiTreeUtil.findChildrenOfType(this, PsiComment::class.java)
                .all { text.countOccurrences(it.text) == replacement.countOccurrences(it.text) }

        private fun String.countOccurrences(value: String) = split(value).size - 1
    })
}