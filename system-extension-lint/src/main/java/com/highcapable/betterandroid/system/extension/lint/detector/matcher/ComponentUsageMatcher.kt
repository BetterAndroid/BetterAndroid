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
package com.highcapable.betterandroid.system.extension.lint.detector.matcher

import com.android.tools.lint.detector.api.ApiConstraint
import com.android.tools.lint.detector.api.JavaContext
import com.android.tools.lint.detector.api.VersionChecks
import com.highcapable.betterandroid.system.extension.lint.DeclaredSymbol
import com.highcapable.betterandroid.system.extension.lint.detector.extension.displayShortName
import com.highcapable.betterandroid.system.extension.lint.detector.extension.resolveStaticClassLiteralType
import com.highcapable.betterandroid.system.extension.lint.detector.extension.unwrapParenthesized
import com.intellij.psi.PsiArrayType
import com.intellij.psi.PsiClassType
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiMethod
import com.intellij.psi.PsiType
import com.intellij.psi.PsiWildcardType
import com.intellij.psi.util.PsiTreeUtil
import org.jetbrains.kotlin.analysis.api.KaExperimentalApi
import org.jetbrains.kotlin.analysis.api.KaSession
import org.jetbrains.kotlin.analysis.api.renderer.types.impl.KaTypeRendererForSource
import org.jetbrains.kotlin.analysis.api.types.KaClassType
import org.jetbrains.kotlin.analysis.api.types.KaFlexibleType
import org.jetbrains.kotlin.analysis.api.types.KaType
import org.jetbrains.kotlin.analysis.api.types.KaTypeArgumentWithVariance
import org.jetbrains.kotlin.analysis.api.types.KaTypeParameterType
import org.jetbrains.kotlin.lexer.KtTokens
import org.jetbrains.kotlin.name.ClassId
import org.jetbrains.kotlin.name.FqName
import org.jetbrains.kotlin.psi.KtBinaryExpressionWithTypeRHS
import org.jetbrains.kotlin.psi.KtCallExpression
import org.jetbrains.kotlin.psi.KtExpression
import org.jetbrains.kotlin.psi.KtFile
import org.jetbrains.kotlin.psi.KtNamedFunction
import org.jetbrains.kotlin.psi.KtNullableType
import org.jetbrains.kotlin.psi.KtParenthesizedExpression
import org.jetbrains.kotlin.psi.KtPostfixExpression
import org.jetbrains.kotlin.psi.KtQualifiedExpression
import org.jetbrains.kotlin.psi.KtSafeQualifiedExpression
import org.jetbrains.kotlin.psi.KtTypeReference
import org.jetbrains.kotlin.types.Variance
import org.jetbrains.uast.UCallExpression
import org.jetbrains.uast.UClassLiteralExpression
import org.jetbrains.uast.UExpression
import org.jetbrains.uast.UQualifiedReferenceExpression
import org.jetbrains.uast.toUElementOfType

/**
 * Matches component calls and derives extension replacements.
 */
internal class ComponentUsageMatcher(private val context: JavaContext, private val session: KaSession) {

    private companion object {

        const val INTENT_CLASS = "android.content.Intent"
        const val BUNDLE_CLASS = "android.os.Bundle"
        const val PARCEL_CLASS = "android.os.Parcel"
        const val PARCELABLE_CLASS = "android.os.Parcelable"
        const val SERIALIZABLE_CLASS = "java.io.Serializable"

        const val INTENT_COMPAT_CLASS = "androidx.core.content.IntentCompat"
        const val BUNDLE_COMPAT_CLASS = "androidx.core.os.BundleCompat"
        const val PARCEL_COMPAT_CLASS = "androidx.core.os.ParcelCompat"

        const val STRING_CLASS = "java.lang.String"
        const val CLASS_CLASS = "java.lang.Class"
        const val ARRAY_CLASS = "kotlin.Array"
        const val CLASS_LOADER_CLASS = "java.lang.ClassLoader"
        const val MAP_CLASS = "java.util.Map"
        const val LIST_CLASS = "java.util.List"

        const val ANDROIDX_REQUIRES_API_CLASS = "androidx.annotation.RequiresApi"
        const val REQUIRES_API_CLASS = "android.annotation.RequiresApi"

        const val BOOLEAN_TYPE = "boolean"
        const val INTENT_FUNCTION = "Intent"

        const val GET_PARCELABLE_EXTRA_METHOD = "getParcelableExtra"
        const val GET_SERIALIZABLE_EXTRA_METHOD = "getSerializableExtra"
        const val GET_PARCELABLE_ARRAY_EXTRA_METHOD = "getParcelableArrayExtra"
        const val GET_PARCELABLE_ARRAY_LIST_EXTRA_METHOD = "getParcelableArrayListExtra"
        const val GET_PARCELABLE_METHOD = "getParcelable"
        const val GET_SERIALIZABLE_METHOD = "getSerializable"
        const val GET_PARCELABLE_ARRAY_METHOD = "getParcelableArray"
        const val GET_PARCELABLE_ARRAY_LIST_METHOD = "getParcelableArrayList"
        const val GET_SPARSE_PARCELABLE_ARRAY_METHOD = "getSparseParcelableArray"
        const val READ_PARCELABLE_METHOD = "readParcelable"
        const val READ_SERIALIZABLE_METHOD = "readSerializable"
        const val READ_ARRAY_METHOD = "readArray"
        const val READ_ARRAY_LIST_METHOD = "readArrayList"
        const val READ_SPARSE_ARRAY_METHOD = "readSparseArray"
        const val READ_HASH_MAP_METHOD = "readHashMap"
        const val READ_LIST_METHOD = "readList"
        const val READ_MAP_METHOD = "readMap"
        const val READ_PARCELABLE_ARRAY_TYPED_METHOD = "readParcelableArrayTyped"
        const val READ_PARCELABLE_ARRAY_METHOD = "readParcelableArray"
        const val READ_PARCELABLE_LIST_METHOD = "readParcelableList"
        const val READ_PARCELABLE_CREATOR_METHOD = "readParcelableCreator"
        const val READ_BOOLEAN_METHOD = "readBoolean"
        const val WRITE_BOOLEAN_METHOD = "writeBoolean"

        const val NAME_PARAMETER = "name"
        const val TYPE_PARAMETER = "type"
        const val KEY_TYPE_PARAMETER = "keyType"
        const val VALUE_TYPE_PARAMETER = "valueType"
        const val LOADER_PARAMETER = "loader"
        const val LIST_PARAMETER = "list"
        const val OUT_VAL_PARAMETER = "outVal"
        const val VALUE_PARAMETER = "value"

        const val TYPED_SERIALIZABLE_API = 33
        const val TYPED_COMPONENT_API = 34

        val rules = mapOf(
            Component.INTENT to Rule(
                INTENT_CLASS,
                INTENT_COMPAT_CLASS,
                mapOf(
                    GET_PARCELABLE_EXTRA_METHOD to listOf(NAME_PARAMETER, TYPE_PARAMETER),
                    GET_SERIALIZABLE_EXTRA_METHOD to listOf(NAME_PARAMETER, TYPE_PARAMETER),
                    GET_PARCELABLE_ARRAY_EXTRA_METHOD to listOf(NAME_PARAMETER, TYPE_PARAMETER),
                    GET_PARCELABLE_ARRAY_LIST_EXTRA_METHOD to listOf(NAME_PARAMETER, TYPE_PARAMETER)
                )
            ),
            Component.BUNDLE to Rule(
                BUNDLE_CLASS,
                BUNDLE_COMPAT_CLASS,
                mapOf(
                    GET_PARCELABLE_METHOD to listOf(NAME_PARAMETER, TYPE_PARAMETER),
                    GET_SERIALIZABLE_METHOD to listOf(NAME_PARAMETER, TYPE_PARAMETER),
                    GET_PARCELABLE_ARRAY_METHOD to listOf(NAME_PARAMETER, TYPE_PARAMETER),
                    GET_PARCELABLE_ARRAY_LIST_METHOD to listOf(NAME_PARAMETER, TYPE_PARAMETER),
                    GET_SPARSE_PARCELABLE_ARRAY_METHOD to listOf(NAME_PARAMETER, TYPE_PARAMETER)
                )
            ),
            Component.PARCEL to Rule(
                PARCEL_CLASS,
                PARCEL_COMPAT_CLASS,
                mapOf(
                    READ_PARCELABLE_METHOD to listOf(LOADER_PARAMETER, TYPE_PARAMETER),
                    READ_SERIALIZABLE_METHOD to listOf(LOADER_PARAMETER, TYPE_PARAMETER),
                    READ_ARRAY_METHOD to listOf(LOADER_PARAMETER, TYPE_PARAMETER),
                    READ_ARRAY_LIST_METHOD to listOf(LOADER_PARAMETER, TYPE_PARAMETER),
                    READ_SPARSE_ARRAY_METHOD to listOf(LOADER_PARAMETER, TYPE_PARAMETER),
                    READ_HASH_MAP_METHOD to listOf(LOADER_PARAMETER, KEY_TYPE_PARAMETER, VALUE_TYPE_PARAMETER),
                    READ_LIST_METHOD to listOf(OUT_VAL_PARAMETER, LOADER_PARAMETER, TYPE_PARAMETER),
                    READ_MAP_METHOD to listOf(OUT_VAL_PARAMETER, LOADER_PARAMETER, KEY_TYPE_PARAMETER, VALUE_TYPE_PARAMETER),
                    READ_PARCELABLE_ARRAY_TYPED_METHOD to listOf(LOADER_PARAMETER, TYPE_PARAMETER),
                    READ_PARCELABLE_LIST_METHOD to listOf(LIST_PARAMETER, LOADER_PARAMETER, TYPE_PARAMETER),
                    READ_PARCELABLE_CREATOR_METHOD to listOf(LOADER_PARAMETER, TYPE_PARAMETER),
                    READ_BOOLEAN_METHOD to emptyList(),
                    WRITE_BOOLEAN_METHOD to listOf(VALUE_PARAMETER)
                )
            )
        )
    }

    enum class Component { INTENT, BUNDLE, PARCEL }

    data class Match(
        val expression: PsiElement,
        val function: String,
        val replacement: String? = null,
        val displayReplacement: String? = replacement,
        val imports: List<String> = emptyList()
    )

    fun match(node: UCallExpression, component: Component): Match? {
        val method = node.resolve() ?: return null
        if (component == Component.INTENT && method.isConstructor) return matchIntentConstructor(node, method)
        val rule = rules.getValue(component)
        val owner = method.containingClass?.qualifiedName ?: return null
        val compat = owner == rule.compatClass
        if (!compat && owner != rule.platformClass) return null

        // The typed platform array reader maps to the non-deprecated Compat family.
        val platformName = method.name
        val name = if (!compat && platformName == READ_PARCELABLE_ARRAY_METHOD) READ_PARCELABLE_ARRAY_TYPED_METHOD else platformName
        val parameters = rule.methods[name] ?: return null
        val function = "${name}Compat"
        val call = node.sourcePsi as? KtCallExpression ?: return null
        if (call.isComponentImplementation(function)) return null

        val legacy = !compat && component != Component.PARCEL && method.parameterList.parametersCount == 1 &&
            name in setOf(GET_PARCELABLE_EXTRA_METHOD, GET_PARCELABLE_METHOD, GET_SERIALIZABLE_EXTRA_METHOD, GET_SERIALIZABLE_METHOD)
        if (legacy) return matchLegacyUsage(call, name, function)

        if (!method.matchesComponentSignature(rule, parameters, compat)) return null
        val sourceArguments = call.valueArguments
        val offset = if (compat) 1 else 0
        if (sourceArguments.size != parameters.size + offset || sourceArguments.any { it.isNamed() || it.isSpread }) return null

        val fullCall = call.fullComponentCall()
        val arguments = sourceArguments.map { it.getArgumentExpression() ?: return null }
        val supported = component == Component.PARCEL || isSupportedComponentType(node, arguments, offset, name)
        // Require the same typed decoding path, except for `Boolean` reads and writes.
        val version = if (component == Component.PARCEL && name == READ_SERIALIZABLE_METHOD)
            TYPED_SERIALIZABLE_API else TYPED_COMPONENT_API
        val effectiveVersion = compat || component == Component.PARCEL && name in setOf(READ_BOOLEAN_METHOD, WRITE_BOOLEAN_METHOD) ||
            isComponentVersionAvailable(node, version)
        if (!supported || !effectiveVersion) return Match(fullCall, function)

        val argumentList = call.valueArgumentList ?: return null
        val original = argumentList.text
        val base = argumentList.textRange.startOffset
        var body = original.substring(1, original.length - 1)
        // Name arguments in source order so loaders, destinations and class tokens keep their evaluation order.
        for (index in sourceArguments.lastIndex downTo offset) {
            val insertion = sourceArguments[index].textRange.startOffset - base - 1
            body = body.substring(0, insertion) + parameters[index - offset] + " = " + body.substring(insertion)
        }

        val receiver: String
        val access: String
        if (compat) {
            // Promote the first static argument to the receiver without losing its surrounding comments.
            val first = sourceArguments.first()
            receiver = "(" + original.substring(1, first.textRange.endOffset - base) + ")"
            val cut = if (sourceArguments.size > 1) {
                argumentList.node.getChildren(null).firstOrNull { it.elementType == KtTokens.COMMA }
                    ?.textRange?.endOffset?.minus(base + 1) ?: return null
            } else first.textRange.endOffset - base - 1
            body = body.substring(cut)
            access = "."
        } else {
            val qualified = fullCall as? KtQualifiedExpression
            receiver = qualified?.receiverExpression?.text.orEmpty()
            access = if (qualified is KtSafeQualifiedExpression) "?." else if (qualified != null) "." else ""
        }

        // Infer the bounded target type from `Class` instead of forwarding a nullable platform type argument.
        val inferArrayType = !compat && component == Component.INTENT && name == GET_PARCELABLE_ARRAY_EXTRA_METHOD
        val typeArguments = if (inferArrayType) "" else call.typeArgumentList?.text.orEmpty()
        var replacement = "$receiver$access$function$typeArguments($body)"
        // Keep the original concrete array contract for assignments, runtime checks and overload selection.
        if (!compat && method.returnType is PsiArrayType) {
            val componentType = fullCall.renderArrayElementType() ?: return null
            replacement = "($replacement as Array<$componentType>?)"
        }
        if (!fullCall.preservesComponentComments(replacement)) return null

        return Match(fullCall, function, replacement)
    }

    private data class Rule(
        val platformClass: String,
        val compatClass: String,
        val methods: Map<String, List<String>>
    )

    private fun matchLegacyUsage(
        call: KtCallExpression,
        name: String,
        function: String
    ): Match? {
        val fullCall = call.fullComponentCall()
        var expression: PsiElement = fullCall
        while (expression.parent is KtParenthesizedExpression) expression = expression.parent
        val cast = expression.parent as? KtBinaryExpressionWithTypeRHS
        val parcelable = name == GET_PARCELABLE_EXTRA_METHOD || name == GET_PARCELABLE_METHOD
        if (cast == null && (!parcelable || call.typeArgumentList == null)) return null
        val key = call.valueArguments.singleOrNull()?.getArgumentExpression() ?: return null
        if (key.isNullableComponentKey()) return null

        // An outer cast determines the target, even when the legacy getter has a different type argument.
        val replaced = cast ?: fullCall
        val target = cast?.right ?: call.typeArguments.singleOrNull()?.typeReference ?: return Match(replaced, function)
        if (with(session) { target.type.isMarkedNullable } && target.typeElement !is KtNullableType)
            return Match(replaced, function)
        // Removing a written question mark does not make a nullable alias or nullable type parameter non-null.
        val supported = with(session) {
            val original = target.type
            val type = original.withNullability(false)
            val required = if (parcelable) PARCELABLE_CLASS else SERIALIZABLE_CLASS
            val bound = buildClassType(ClassId.topLevel(FqName(required)))
            val nullableAlias = original.abbreviation != null && original.isNullable
            !nullableAlias && type.isSubtypeOf(bound) && type.supportsReifiedRead() &&
                (original !is KaTypeParameterType || original.isSubtypeOf(bound))
        }
        if (!supported) return Match(replaced, function)

        // A nullable hard cast still throws on a wrong type, whereas a typed Compat read returns null.
        val nullableCast = cast != null && with(session) { target.type.isNullable }
        if (cast?.operationReference?.getReferencedNameElementType() == KtTokens.AS_KEYWORD && nullableCast)
            return Match(replaced, function)
        // Without an outer cast, keep a used result's failure behavior through an existing !! rather than another cast.
        if (cast == null && with(session) { fullCall.isUsedAsExpression } &&
            (expression.parent as? KtPostfixExpression)?.operationToken != KtTokens.EXCLEXCL
        ) return Match(replaced, function)

        val qualified = fullCall as? KtQualifiedExpression
        val receiver = qualified?.receiverExpression?.text.orEmpty()
        val access = if (qualified is KtSafeQualifiedExpression) "?." else if (qualified != null) "." else ""
        val type = target.nonNullableSource()
        // Express the actual target through T and preserve the non-null requirement of a hard cast.
        val assertion = if (cast?.operationReference?.getReferencedNameElementType() == KtTokens.AS_KEYWORD)
            KtTokens.EXCLEXCL.value else ""
        val replacement = "$receiver$access$function<$type>${call.valueArgumentList?.text ?: return null}$assertion"
        if (!replaced.preservesComponentComments(replacement)) return Match(replaced, function)

        return Match(replaced, function, replacement)
    }

    private fun KtTypeReference.nonNullableSource() =
        (typeElement as? KtNullableType)?.innerType?.text ?: text

    private fun KaType.supportsReifiedRead(): Boolean = when (this) {
        is KaTypeParameterType -> symbol.isReified
        is KaFlexibleType -> lowerBound.supportsReifiedRead()
        // `Box<T>` only needs Box at runtime, but `Array<T>` also needs a reifiable component type.
        is KaClassType -> classId.asFqNameString() != ARRAY_CLASS ||
            (typeArguments.singleOrNull() as? KaTypeArgumentWithVariance)?.type?.supportsReifiedRead() == true
        else -> false
    }

    private fun PsiMethod.matchesComponentSignature(rule: Rule, names: List<String>, compat: Boolean): Boolean {
        val types = parameterList.parameters.map { it.type.erasureComponentName() }
        val expected = names.map {
            when (it) {
                NAME_PARAMETER -> STRING_CLASS
                TYPE_PARAMETER, KEY_TYPE_PARAMETER, VALUE_TYPE_PARAMETER -> CLASS_CLASS
                LOADER_PARAMETER -> CLASS_LOADER_CLASS
                LIST_PARAMETER, OUT_VAL_PARAMETER -> if (name == READ_MAP_METHOD) MAP_CLASS else LIST_CLASS
                else -> BOOLEAN_TYPE
            }
        }

        return types == if (compat) listOf(rule.platformClass) + expected else expected
    }

    private fun PsiType.erasureComponentName() = (this as? PsiClassType)?.rawType()?.canonicalText ?: canonicalText

    private fun isSupportedComponentType(
        node: UCallExpression,
        arguments: List<KtExpression>,
        offset: Int,
        name: String
    ): Boolean {
        if (arguments[offset].isNullableComponentKey()) return false
        // An invariant `Class<Foo?>` cannot satisfy the target bound, unlike a supported projected token.
        if (name == GET_PARCELABLE_ARRAY_EXTRA_METHOD && with(session) {
                val token = arguments[offset + 1].expressionType as? KaClassType
                val element = token?.typeArguments?.singleOrNull() as? KaTypeArgumentWithVariance
                element?.variance == Variance.INVARIANT && element.type.isNullable
            }
        ) return false
        val token = arguments[offset + 1].toUElementOfType<UExpression>()?.getExpressionType() as? PsiClassType ?: return false
        val type = token.parameters.singleOrNull()?.let { if (it is PsiWildcardType) it.bound else it } ?: return false
        val required = if (name == GET_SERIALIZABLE_EXTRA_METHOD || name == GET_SERIALIZABLE_METHOD)
            SERIALIZABLE_CLASS else PARCELABLE_CLASS
        val resolved = (type as? PsiClassType)?.resolve() ?: return false
        if (!context.evaluator.inheritsFrom(resolved, required, false)) return false

        // `ArrayList` and `SparseArray` results cannot be widened through an invariant target type.
        if (name in setOf(
                GET_PARCELABLE_ARRAY_LIST_EXTRA_METHOD,
                GET_PARCELABLE_ARRAY_LIST_METHOD,
                GET_SPARSE_PARCELABLE_ARRAY_METHOD
            )
        ) {
            val result = node.getExpressionType() as? PsiClassType ?: return false
            val element = result.parameters.singleOrNull()?.let { if (it is PsiWildcardType) it.bound else it } ?: return false
            if (element.canonicalText != type.canonicalText) return false
        }

        return true
    }

    private fun KtExpression.isNullableComponentKey() = with(session) {
        expressionType?.isNullable == true
    }

    private fun isComponentVersionAvailable(node: UCallExpression, api: Int): Boolean {
        if (context.mainProject.minSdk >= api) return true
        val required = ApiConstraint.atLeast(api)
        if (VersionChecks.isWithinVersionCheckConditional(context, node, required)) return true
        if (VersionChecks.isPrecededByVersionCheckExit(context, node, required)) return true

        val constraint = VersionChecks.getTargetApiAnnotation(context.evaluator, node) {
            it == ANDROIDX_REQUIRES_API_CLASS || it == REQUIRES_API_CLASS
        }.second

        return constraint?.isAtLeast(required) == true
    }

    private fun KtCallExpression.fullComponentCall(): KtExpression =
        (parent as? KtQualifiedExpression)?.takeIf { it.selectorExpression == this } ?: this

    private fun KtCallExpression.isComponentImplementation(function: String): Boolean {
        // Exclude only the actual extension delegate, not consumers in the same package.
        var element: PsiElement? = this
        while (element != null && element !is KtFile) {
            if (element is KtNamedFunction && element.parent is KtFile &&
                element.fqName?.asString() == "${DeclaredSymbol.COMPONENT_PACKAGE}.$function"
            ) return true
            element = element.parent
        }

        return false
    }

    private fun PsiElement.preservesComponentComments(replacement: String) =
        PsiTreeUtil.findChildrenOfType(this, PsiComment::class.java).all {
            text.split(it.text).size == replacement.split(it.text).size
        }

    private fun matchIntentConstructor(node: UCallExpression, method: PsiMethod): Match? {
        if (method.containingClass?.qualifiedName != INTENT_CLASS) return null
        val call = node.sourcePsi as? KtCallExpression ?: return null
        if (call.isComponentImplementation(INTENT_FUNCTION)) return null

        // Only a direct class literal can be removed without erasing a mutable or evaluated Class expression.
        val literal = node.valueArguments.lastOrNull()?.unwrapParenthesized()
        if (literal !is UClassLiteralExpression &&
            (literal !is UQualifiedReferenceExpression || literal.receiver !is UClassLiteralExpression)
        ) return null

        return when (node.valueArguments.size) {
            2 -> {
                val contextText = node.valueArguments[0].asSourceString()
                val type = node.valueArguments[1].resolveStaticClassLiteralType() ?: return null
                Match(
                    expression = call.fullComponentCall(),
                    function = INTENT_FUNCTION,
                    replacement = "$INTENT_FUNCTION<$type>($contextText)",
                    displayReplacement = "$INTENT_FUNCTION<${type.displayShortName()}>($contextText)"
                )
            }
            4 -> {
                val action = node.valueArguments[0].asSourceString()
                val uri = node.valueArguments[1].asSourceString()
                val contextText = node.valueArguments[2].asSourceString()
                val type = node.valueArguments[3].resolveStaticClassLiteralType() ?: return null
                Match(
                    expression = call.fullComponentCall(),
                    function = INTENT_FUNCTION,
                    replacement = "$INTENT_FUNCTION<$type>($action, $uri, $contextText)",
                    displayReplacement = "$INTENT_FUNCTION<${type.displayShortName()}>($action, $uri, $contextText)"
                )
            }
            else -> null
        }
    }

    @OptIn(KaExperimentalApi::class)
    private fun KtExpression.renderArrayElementType() = with(session) {
        // The source renderer preserves nullable elements and nested types that Java PSI types cannot express.
        val element = expressionType?.arrayElementType ?: return@with null
        val type = if (element is KaFlexibleType) element.lowerBound else element

        type.render(KaTypeRendererForSource.WITH_QUALIFIED_NAMES, Variance.INVARIANT)
    }
}