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
 * This file is created by fankes on 2026/12/21.
 */
package com.highcapable.betterandroid.ui.extension.binding

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.viewbinding.ViewBinding
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.FutureTask

/**
 * Checks view binding creation and generic inheritance resolution.
 */
@RunWith(AndroidJUnit4::class)
class ViewBindingTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun directGenericOwnerInflatesAndBindsItsLayout() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(Direct())
        val parent = FrameLayout(context)

        val inflated = builder.inflate(LayoutInflater.from(context), parent, attachToParent = true)
        val rebound = builder.bind(inflated.root)

        Assert.assertEquals("main", inflated.root.text.toString())
        Assert.assertSame(inflated.root, parent.getChildAt(0))
        Assert.assertSame(inflated.root, rebound.root)
    }

    @Test
    fun twoArgumentInflateAttachesToItsParentAndCanBeReused() = onMain {
        val builder = ViewBinding(MergeBinding::class.java)
        val inflater = LayoutInflater.from(context)

        repeat(2) {
            val parent = FrameLayout(context)

            val binding = builder.inflate(inflater, parent, attachToParent = false)

            Assert.assertSame(parent, binding.root)
            Assert.assertEquals(1, parent.childCount)
            Assert.assertEquals("merge", (parent.getChildAt(0) as TextView).text.toString())
        }
    }

    @Test
    fun missingInflateMethodsKeepTheirOriginalFailureMessages() = onMain {
        val builder = ViewBinding(RootOnlyBinding::class.java)
        val inflater = LayoutInflater.from(context)

        val withoutParent = Assert.assertThrows(IllegalStateException::class.java) { builder.inflate(inflater) }
        val withParent = Assert.assertThrows(IllegalStateException::class.java) { builder.inflate(inflater, FrameLayout(context)) }

        Assert.assertTrue(withoutParent.message.orEmpty().startsWith("Cannot find the inflate(LayoutInflater, ViewGroup, Boolean) method"))
        Assert.assertTrue(withParent.message.orEmpty().startsWith("Cannot find the inflate(LayoutInflater, ViewGroup) method"))
    }

    @Test
    fun missingBindMethodKeepsItsOriginalFailureMessage() = onMain {
        val builder = ViewBinding(OtherBinding::class.java)
        val view = TextView(context)

        val failure = Assert.assertThrows(IllegalArgumentException::class.java) { builder.bind(view) }

        Assert.assertEquals(
            "Cannot find the bind(View) method in ${OtherBinding::class.java}, if you are using R8, please configure obfuscation rules.",
            failure.message
        )
    }

    @Test
    fun concreteIntermediateRetainsTheBindingArgument() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(ConcreteLeaf::class.java)

        val binding = builder.inflate(LayoutInflater.from(context))

        Assert.assertEquals("main", binding.root.text.toString())
    }

    @Test
    fun bindingBoundSelectsTheSecondParameter() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(DataFirst::class.java)

        val binding = builder.inflate(LayoutInflater.from(context))

        Assert.assertEquals("main", binding.root.text.toString())
    }

    @Test
    fun unrelatedBindingInAnUnboundedParameterIsNotSelected() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(UnrelatedBindingFirst::class.java)

        val binding = builder.inflate(LayoutInflater.from(context))

        Assert.assertEquals("main", binding.root.text.toString())
    }

    @Test
    fun multipleBindingBoundsFollowTheParameterPassedToTheBase() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(TwoBoundLeaf::class.java)

        val binding = builder.inflate(LayoutInflater.from(context))

        Assert.assertEquals("main", binding.root.text.toString())
    }

    @Test
    fun reorderedParametersResolveAcrossMultipleLevels() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(SwapLeaf::class.java)

        val binding = builder.inflate(LayoutInflater.from(context))

        Assert.assertEquals("main", binding.root.text.toString())
    }

    @Test
    fun typeVariableBoundsResolveWithoutReplacingTheActualArgument() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(AliasLeaf::class.java)

        val binding = builder.inflate(LayoutInflater.from(context))

        Assert.assertEquals("main", binding.root.text.toString())
    }

    @Test
    fun bindingBoundCanFollowAnotherIntersectionBound() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(IntersectionLeaf::class.java)

        val binding = builder.inflate(LayoutInflater.from(context))

        Assert.assertEquals("main", binding.root.text.toString())
    }

    @Test
    fun unboundedGenericOwnerKeepsItsExistingFirstArgument() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(PlainLeaf::class.java)

        val binding = builder.inflate(LayoutInflater.from(context))

        Assert.assertEquals("main", binding.root.text.toString())
    }

    @Test
    fun independentBindingArgumentsKeepTheirExistingOrder() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<OtherBinding>(IndependentLeaf::class.java)

        val binding = builder.inflate(LayoutInflater.from(context))

        Assert.assertEquals("other", binding.root.text.toString())
    }

    @Test
    fun unresolvedTypeVariableIsNotReplacedWithItsUpperBound() {
        val failure = Assert.assertThrows(IllegalArgumentException::class.java) {
            ViewBindingBuilder.fromGeneric<MainBinding>(ExtraMiddle::class.java)
        }

        Assert.assertEquals(
            "Cannot find the generic class from ${ExtraMiddle::class.java}, if you are using R8, please configure obfuscation rules.",
            failure.message
        )
    }

    @Test
    fun nonBindingGenericArgumentStillFailsValidation() {
        Assert.assertThrows(IllegalArgumentException::class.java) {
            ViewBindingBuilder.fromGeneric<MainBinding>(NonBindingLeaf::class.java)
        }
    }

    @Test
    fun superclassSearchStartsAfterTheOwnerAndDoesNotShareItsCachedResult() = onMain {
        val builder = ViewBindingBuilder.fromGeneric<MainBinding>(SearchOwner::class.java)
        val superclassBuilder = ViewBindingBuilder.fromGeneric<OtherBinding>(SearchOwner::class.java, onlySuperClass = true)

        val binding = builder.inflate(LayoutInflater.from(context))
        val superclassBinding = superclassBuilder.inflate(LayoutInflater.from(context))
        val cachedBinding = ViewBindingBuilder.fromGeneric<MainBinding>(SearchOwner::class.java).inflate(LayoutInflater.from(context))

        Assert.assertEquals("main", binding.root.text.toString())
        Assert.assertEquals("other", superclassBinding.root.text.toString())
        Assert.assertEquals("main", cachedBinding.root.text.toString())
    }

    private fun <T> onMain(block: () -> T): T {
        val task = FutureTask(block)
        InstrumentationRegistry.getInstrumentation().runOnMainSync(task)

        return task.get()
    }

    private open class BindingBase<VB : ViewBinding>
    private class Direct : BindingBase<MainBinding>()
    private open class ConcreteMiddle : BindingBase<MainBinding>()
    private class ConcreteLeaf : ConcreteMiddle()
    private open class ExtraMiddle<T, VB : ViewBinding> : BindingBase<VB>()
    private class DataFirst : ExtraMiddle<String, MainBinding>()
    private class UnrelatedBindingFirst : ExtraMiddle<OtherBinding, MainBinding>()
    private open class TwoBoundMiddle<VB : ViewBinding, B : ViewBinding> : BindingBase<B>()
    private class TwoBoundLeaf : TwoBoundMiddle<OtherBinding, MainBinding>()
    private open class SwapMiddle<P : ViewBinding, Q : ViewBinding> : TwoBoundMiddle<Q, P>()
    private class SwapLeaf : SwapMiddle<MainBinding, OtherBinding>()
    private open class AliasMiddle<T : VB, VB : ViewBinding> : BindingBase<T>()
    private class AliasLeaf : AliasMiddle<MainBinding, ViewBinding>()
    private open class Intersection<T> where T : Marker, T : ViewBinding
    private class IntersectionLeaf : Intersection<MainBinding>()
    private open class Plain<T>
    private class PlainLeaf : Plain<MainBinding>()
    private class NonBindingLeaf : Plain<String>()
    private open class TwoIndependent<X : ViewBinding, Y : ViewBinding>
    private class IndependentLeaf : TwoIndependent<OtherBinding, MainBinding>()
    private open class SearchMiddle<VB : ViewBinding> : BindingBase<OtherBinding>()
    private class SearchOwner : SearchMiddle<MainBinding>()

    interface Marker

    class MainBinding private constructor(private val view: TextView) : ViewBinding, Marker {

        companion object {

            @JvmStatic
            fun inflate(inflater: LayoutInflater, parent: ViewGroup?, attachToParent: Boolean): MainBinding {
                val view = TextView(inflater.context).apply { text = "main" }
                if (attachToParent) parent?.addView(view)

                return MainBinding(view)
            }

            @JvmStatic
            fun bind(view: View) = MainBinding(view as TextView)
        }

        override fun getRoot() = view
    }

    class MergeBinding private constructor(private val view: ViewGroup) : ViewBinding {

        companion object {

            @JvmStatic
            fun inflate(inflater: LayoutInflater, parent: ViewGroup): MergeBinding {
                parent.addView(TextView(inflater.context).apply { text = "merge" })

                return MergeBinding(parent)
            }
        }

        override fun getRoot() = view
    }

    class RootOnlyBinding(private val view: View) : ViewBinding {

        override fun getRoot() = view
    }

    class OtherBinding private constructor(private val view: TextView) : ViewBinding {

        companion object {

            @JvmStatic
            fun inflate(inflater: LayoutInflater, parent: ViewGroup?, attachToParent: Boolean): OtherBinding {
                val view = TextView(inflater.context).apply { text = "other" }
                if (attachToParent) parent?.addView(view)

                return OtherBinding(view)
            }
        }

        override fun getRoot() = view
    }
}