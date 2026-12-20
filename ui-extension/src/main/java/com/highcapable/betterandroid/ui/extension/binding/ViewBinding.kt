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
 * This file is created by fankes on 2022/11/3.
 */
@file:Suppress("unused", "FunctionName", "MemberVisibilityCanBePrivate", "UNCHECKED_CAST")
@file:JvmName("ViewBindingUtils")

package com.highcapable.betterandroid.ui.extension.binding

import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.Observer
import androidx.viewbinding.ViewBinding
import com.highcapable.betterandroid.ui.extension.component.addObserver
import com.highcapable.betterandroid.ui.extension.view.layoutInflater
import com.highcapable.kavaref.KavaRef.Companion.resolve
import com.highcapable.kavaref.extension.classOf
import com.highcapable.kavaref.extension.genericSuperclassTypeArguments
import com.highcapable.kavaref.extension.isSubclassOf
import com.highcapable.kavaref.extension.toClassOrNull
import com.highcapable.kavaref.resolver.MethodResolver
import java.lang.reflect.Type
import java.lang.reflect.TypeVariable
import java.util.concurrent.ConcurrentHashMap

/**
 * Creates a [ViewBinding] instance.
 *
 * Usage:
 *
 * ```kotlin
 * // Directly inflate the view binding.
 * val binding = ViewBinding<ActivityMainBinding>().inflate(layoutInflater)
 * // Or create the builder at first.
 * val builder = ViewBinding<ActivityMainBinding>()
 * // Then inflate the view binding when you need it.
 * val binding = builder.inflate(layoutInflater)
 * ```
 *
 * - Note: You need to keep the [ViewBinding] class not to be obfuscated,
 *   edit the `proguard-rules.pro` in your project:
 *
 * ```proguard
 * -keep class * implements androidx.viewbinding.ViewBinding {
 *     <init>();
 *     *** bind(***);
 *     *** inflate(...);
 * }
 * ```
 * @see Context.viewBinding
 * @return [ViewBindingBuilder]<[VB]>
 */
inline fun <reified VB : ViewBinding> ViewBinding() = ViewBinding(classOf<VB>())

/**
 * Creates a [ViewBinding] instance.
 * @see ViewBinding
 * @see Context.viewBinding
 * @param bindingClass the [ViewBinding] class.
 * @return [ViewBindingBuilder]<[VB]>
 */
fun <VB : ViewBinding> ViewBinding(bindingClass: Class<VB>) = ViewBindingBuilder(bindingClass)

/**
 * Creates a delegate for [ViewBinding].
 *
 * Usage:
 *
 * ```kotlin
 * class YourActivity : Activity() {
 *
 *     val binding: ActivityMainBinding by viewBinding()
 *
 *     override fun onCreate(savedInstanceState: Bundle?) {
 *         super.onCreate(savedInstanceState)
 *         setContentView(binding.root)
 *     }
 * }
 * ```
 *
 * - Note: You need to keep the [ViewBinding] class not to be obfuscated,
 *   edit the `proguard-rules.pro` in your project:
 *
 * ```proguard
 * -keep class * implements androidx.viewbinding.ViewBinding {
 *     <init>();
 *     *** bind(***);
 *     *** inflate(...);
 * }
 * ```
 * @see Fragment.viewBinding
 * @param parent the parent view, default is null.
 * @param attachToParent whether to attach the parent view, default false.
 * @return [ViewBindingDelegate]<[VB]>
 */
inline fun <reified VB : ViewBinding> Context.viewBinding(parent: ViewGroup? = null, attachToParent: Boolean = false) =
    viewBinding(classOf<VB>(), parent, attachToParent)

/**
 * Creates a delegate for [ViewBinding].
 * @see Context.viewBinding
 * @see Fragment.viewBinding
 * @param bindingClass the [ViewBinding] class.
 * @param parent the parent view, default is null.
 * @param attachToParent whether to attach the parent view, default false.
 * @return [ViewBindingDelegate]<[VB]>
 */
fun <VB : ViewBinding> Context.viewBinding(bindingClass: Class<VB>, parent: ViewGroup? = null, attachToParent: Boolean = false) =
    ViewBindingDelegate(bindingClass, { layoutInflater }, parent, attachToParent)

/**
 * Creates a delegate for [ViewBinding].
 *
 * Usage:
 *
 * ```kotlin
 * class YourFragment : Fragment() {
 *
 *     val binding: FragmentMainBinding by viewBinding()
 *
 *     override fun onCreateView(
 *         inflater: LayoutInflater,
 *         container: ViewGroup?,
 *         savedInstanceState: Bundle?
 *     ) = binding.root
 * }
 * ```
 *
 * - Note: You need to keep the [ViewBinding] class not to be obfuscated,
 *   edit the `proguard-rules.pro` in your project:
 *
 * ```proguard
 * -keep class * implements androidx.viewbinding.ViewBinding {
 *     <init>();
 *     *** bind(***);
 *     *** inflate(...);
 * }
 * ```
 * @see Context.viewBinding
 * @param parent the parent view, default is null.
 * @param attachToParent whether to attach the parent view, default false.
 * @return [ViewBindingDelegate]<[VB]>
 */
inline fun <reified VB : ViewBinding> Fragment.viewBinding(parent: ViewGroup? = null, attachToParent: Boolean = false) =
    viewBinding(classOf<VB>(), parent, attachToParent)

/**
 * Creates a delegate for [ViewBinding].
 * @see Fragment.viewBinding
 * @see Context.viewBinding
 * @param bindingClass the [ViewBinding] class.
 * @param parent the parent view, default is null.
 * @param attachToParent whether to attach the parent view, default false.
 * @return [ViewBindingDelegate]<[VB]>
 */
fun <VB : ViewBinding> Fragment.viewBinding(
    bindingClass: Class<VB>,
    parent: ViewGroup? = null,
    attachToParent: Boolean = false
): ViewBindingDelegate<VB> = FragmentViewBindingDelegate(this, bindingClass, { layoutInflater }, parent, attachToParent)

/**
 * A [ViewBinding] builder.
 * @param bindingClass the [ViewBinding] class.
 */
class ViewBindingBuilder<VB : ViewBinding> internal constructor(private val bindingClass: Class<VB>) {

    companion object {

        private val threeArgsMethods = ConcurrentHashMap<Class<*>, MethodResolver<*>>()
        private val twoArgsMethods = ConcurrentHashMap<Class<*>, MethodResolver<*>>()
        private val bindMethods = ConcurrentHashMap<Class<*>, MethodResolver<*>>()
        private val genericBindingClasses = ConcurrentHashMap<Pair<Class<*>, Boolean>, Class<*>>()

        /**
         * Resolves the inflate method with three arguments and caches it.
         * @return [MethodResolver] or null.
         */
        private fun Class<*>.resolveThreeArgsMethod(): MethodResolver<*>? {
            fun doResolve() = this.resolve().optional(silent = true).firstMethodOrNull {
                name = "inflate"
                parameters(LayoutInflater::class, ViewGroup::class, Boolean::class)
            }

            return threeArgsMethods.getOrPut(this) { doResolve() ?: return null }
        }

        /**
         * Resolves the inflate method with two arguments and caches it.
         * @return [MethodResolver] or null.
         */
        private fun Class<*>.resolveTwoArgsMethod(): MethodResolver<*>? {
            fun doResolve() = this.resolve().optional(silent = true).firstMethodOrNull {
                name = "inflate"
                parameters(LayoutInflater::class, ViewGroup::class)
            }

            return twoArgsMethods.getOrPut(this) { doResolve() ?: return null }
        }

        /**
         * Resolves the bind method and caches it.
         * @return [MethodResolver] or null.
         */
        private fun Class<*>.resolveBindMethod(): MethodResolver<*>? {
            fun doResolve() = this.resolve().optional(silent = true).firstMethodOrNull {
                name = "bind"
                parameters(View::class)
            }

            return bindMethods.getOrPut(this) { doResolve() ?: return null }
        }

        /**
         * Creates a [ViewBindingBuilder] from [instance]'s generic class.
         *
         * Usage:
         *
         * Create a base [Activity] as follows:
         *
         * ```kotlin
         * open class YourBaseActivity<VB : ViewBinding> : Activity() {
         *
         *     lateinit var binding: VB
         *
         *     override fun onCreate(savedInstanceState: Bundle?) {
         *         super.onCreate(savedInstanceState)
         *         // Inflate the view binding.
         *         binding = ViewBindingBuilder.fromGeneric<VB>(this).inflate(layoutInflater)
         *         setContentView(binding.root)
         *     }
         * }
         * ```
         *
         * Then create your [Activity] as follows:
         *
         * ```kotlin
         * class YourActivity : YourBaseActivity<ActivityMainBinding>() {
         *
         *     override fun onCreate(savedInstanceState: Bundle?) {
         *         super.onCreate(savedInstanceState)
         *         binding.mainText.text = "Hello World!"
         *     }
         * }
         * ```
         *
         * - Note: You need to keep the [Activity] class's generic not to be obfuscated,
         *   edit the `proguard-rules.pro` in your project:
         *
         * ```proguard
         * -keepattributes Signature
         * -keep class * extends android.app.Activity
         * ```
         * @param instance the instance.
         * @param onlySuperClass whether to find the generic class only in the super class, default false.
         * @return [ViewBindingBuilder]<[VB]>
         * @throws IllegalArgumentException if the generic class is not found or not a [ViewBinding].
         */
        @JvmStatic
        @JvmOverloads
        fun <VB : ViewBinding> fromGeneric(instance: Any, onlySuperClass: Boolean = false) =
            fromGeneric<VB>(instance.javaClass, onlySuperClass)

        /**
         * Creates a [ViewBindingBuilder] from [clazz]'s generic class.
         * @see fromGeneric
         * @param clazz the generic class's owner.
         * @param onlySuperClass whether to find the generic class only in the super class, default false.
         * @return [ViewBindingBuilder]<[VB]>
         * @throws IllegalArgumentException if the generic class is not found or not a [ViewBinding].
         */
        @JvmStatic
        @JvmOverloads
        fun <VB : ViewBinding> fromGeneric(clazz: Class<*>, onlySuperClass: Boolean = false): ViewBindingBuilder<VB> {
            val currentClass = if (onlySuperClass) clazz.superclass else clazz
            val bindingClass = currentClass?.let {
                genericBindingClasses.getOrPut(it to onlySuperClass) { it.findSuperGenericClass() ?: return@let null }
            }

            require(bindingClass != null) {
                if (currentClass != null)
                    "Cannot find the generic class from $clazz, if you are using R8, please configure obfuscation rules."
                else "The $clazz has no super class."
            }
            require(bindingClass isSubclassOf ViewBinding::class) {
                "The generic class $bindingClass from $clazz must be a ViewBinding."
            }

            return ViewBindingBuilder(bindingClass as Class<VB>)
        }

        /**
         * Finds the super generic class.
         * @return [Class] or null.
         */
        private fun Class<*>.findSuperGenericClass(): Class<*>? {
            val substitutions = mutableMapOf<TypeVariable<*>, Type>()

            fun Type.resolveArgument(): Type {
                var currentType = this

                while (currentType is TypeVariable<*>) {
                    val argument = substitutions[currentType] ?: break
                    if (argument == currentType) break
                    currentType = argument
                }

                return currentType
            }

            fun Type.hasBindingBound(): Boolean = when (this) {
                is TypeVariable<*> -> bounds.any { it.hasBindingBound() }
                else -> toClassOrNull()?.let { it isSubclassOf ViewBinding::class } == true
            }

            var currentClass: Class<*>? = this
            var firstGenericClass: Class<*>? = null

            while (currentClass != null) {
                val parent = currentClass.superclass ?: break
                val arguments = currentClass.genericSuperclassTypeArguments()
                val parameters = parent.typeParameters

                if (firstGenericClass == null) firstGenericClass = arguments.firstOrNull()?.toClassOrNull()

                parameters.zip(arguments).forEach { [parameter, argument] ->
                    substitutions[parameter] = argument.resolveArgument()
                }

                val bindingParameter = parameters.singleOrNull { it.hasBindingBound() }
                val bindingClass = bindingParameter?.resolveArgument()?.toClassOrNull()
                if (bindingClass != null && bindingClass isSubclassOf ViewBinding::class) return bindingClass

                currentClass = parent
            }

            return firstGenericClass
        }
    }

    /**
     * Binds [ViewBinding] to an existing [View].
     * @param view the view.
     * @return [VB]
     * @throws IllegalStateException if the binding failed.
     */
    fun bind(view: View): VB {
        val binding = bindingClass.resolveBindMethod()?.invokeQuietly<VB>(view)

        require(binding != null) {
            "Cannot find the bind(View) method in $bindingClass, if you are using R8, please configure obfuscation rules."
        }

        return binding
    }

    /**
     * Inflates the [ViewBinding].
     * @param layoutInflater the layout inflater.
     * @param parent the parent view, default is null.
     * @param attachToParent whether to attach the parent view, default false, if the layout root node is `<merge>` or `<include>`,
     * this parameter will be ignored and always keep to true.
     * @return [VB]
     * @throws IllegalStateException if the binding failed.
     */
    @JvmOverloads
    fun inflate(layoutInflater: LayoutInflater, parent: ViewGroup? = null, attachToParent: Boolean = false): VB {
        val binding = bindingClass.resolveThreeArgsMethod()?.invokeQuietly<VB>(layoutInflater, parent, attachToParent)

        return when {
            binding != null -> binding
            parent != null ->
                bindingClass.resolveTwoArgsMethod()?.invokeQuietly<VB>(layoutInflater, parent) ?: error(
                    "Cannot find the inflate(LayoutInflater, ViewGroup) method in $bindingClass, " +
                        "if you are using R8, please configure obfuscation rules."
                )
            else -> error(
                "Cannot find the inflate(LayoutInflater, ViewGroup, Boolean) method in $bindingClass, " +
                    "if your layout root node is <merge> or <include>, " +
                    "this means that your layout must be bound to a parent layout, " +
                    "please set the \"parent\" parameter and set the \"attachToParent\" to true.\n" +
                    "If you are using R8, please configure obfuscation rules."
            )
        }
    }

    override fun toString() = "ViewBinding($bindingClass)"
}

/**
 * A delegate for [ViewBinding].
 * @param bindingClass the [ViewBinding] class.
 * @param layoutInflater the layout inflater.
 * @param parent the parent view.
 * @param attachToParent whether to attach the parent view.
 */
open class ViewBindingDelegate<VB : ViewBinding> internal constructor(
    protected val bindingClass: Class<VB>,
    private val layoutInflater: () -> LayoutInflater,
    private val parent: ViewGroup?,
    private val attachToParent: Boolean
) {

    /** The [ViewBinding] instance cache. */
    private var binding: VB? = null

    /**
     * Binds the [ViewBinding] instance and caches it.
     * @return [VB]
     */
    protected open fun bind() = createBinding()

    /**
     * Creates a [ViewBinding] instance.
     * @return [VB]
     */
    protected fun createBinding() = ViewBindingBuilder(bindingClass).inflate(layoutInflater(), parent, attachToParent).also { binding = it }

    /**
     * Clears the cached [ViewBinding] instance.
     */
    protected fun clearBinding() {
        binding = null
    }

    operator fun getValue(thisRef: Any?, property: Any?) = binding ?: bind()

    override fun toString() = "ViewBinding($bindingClass)"
}

/**
 * A Fragment view lifecycle aware delegate for [ViewBinding].
 * @param fragment the Fragment that owns the view lifecycle.
 * @param bindingClass the [ViewBinding] class.
 * @param layoutInflater the layout inflater.
 * @param parent the parent view.
 * @param attachToParent whether to attach the parent view.
 */
private class FragmentViewBindingDelegate<VB : ViewBinding>(
    private val fragment: Fragment,
    bindingClass: Class<VB>,
    layoutInflater: () -> LayoutInflater,
    parent: ViewGroup?,
    attachToParent: Boolean
) : ViewBindingDelegate<VB>(bindingClass, layoutInflater, parent, attachToParent) {

    private var bindingLifecycleOwner: LifecycleOwner? = null
    private var isFragmentViewDestroyed = false
    private var isViewLifecycleObserverInstalled = false

    override fun bind(): VB {
        fragment.ensureCanBind()
        return createBinding().also { fragment.bindToViewLifecycle() }
    }

    /** Checks whether the Fragment view binding can be created. */
    private fun Fragment.ensureCanBind() {
        if (isFragmentViewDestroyed && viewLifecycleOwnerLiveData.value == null) error(
            "Cannot access ViewBinding $bindingClass because Fragment $this has no active view. " +
                "Only access Fragment.viewBinding() after onCreateView and before onDestroyView."
        )
    }

    /** Clears the cached binding when Fragment's view lifecycle is destroyed. */
    private fun Fragment.bindToViewLifecycle() {
        if (isViewLifecycleObserverInstalled) return

        isViewLifecycleObserverInstalled = true
        viewLifecycleOwnerLiveData.observe(this, Observer { owner ->
            if (bindingLifecycleOwner === owner) return@Observer

            isFragmentViewDestroyed = false
            bindingLifecycleOwner = owner
            owner.lifecycle.addObserver(
                onDestroy = { owner ->
                    clearBinding()
                    isFragmentViewDestroyed = true
                    if (bindingLifecycleOwner === owner) bindingLifecycleOwner = null
                    owner.lifecycle.removeObserver(this)
                }
            )
        })
    }
}