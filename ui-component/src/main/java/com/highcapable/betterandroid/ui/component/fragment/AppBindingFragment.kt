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
 * This file is created by fankes on 2023/10/25.
 */
package com.highcapable.betterandroid.ui.component.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.CallSuper
import androidx.viewbinding.ViewBinding
import com.highcapable.betterandroid.ui.component.activity.base.BaseCompatActivity
import com.highcapable.betterandroid.ui.component.activity.base.BaseComponentActivity
import com.highcapable.betterandroid.ui.component.fragment.base.BaseFragment
import com.highcapable.betterandroid.ui.component.proxy.ISystemBarsController
import com.highcapable.betterandroid.ui.component.proxy.IViewBinding
import com.highcapable.betterandroid.ui.extension.binding.ViewBindingBuilder

/**
 * App binding fragment with [IViewBinding].
 *
 * Inherited from [BaseFragment].
 *
 * Usage:
 *
 * ```kotlin
 * class YourFragment : AppBindingFragment<FragmentMainBinding>() {
 *
 *     override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
 *         super.onViewCreated(view, savedInstanceState)
 *
 *         binding.mainText.text = "Hello World!"
 *         binding.enterFullScreen.setOnClickListener {
 *             systemBars.hide(SystemBars.ALL)
 *         }
 *     }
 * }
 * ```
 *
 * - You must use an inherited from [BaseCompatActivity] or [BaseComponentActivity]'s activity or implements
 *   [ISystemBarsController] to use this fragment,
 *   otherwise some functions such as [systemBars] will not work.
 * @see BaseCompatActivity
 * @see BaseComponentActivity
 * @see ISystemBarsController
 */
open class AppBindingFragment<VB : ViewBinding> : BaseFragment(), IViewBinding<VB> {

    /** The base binding for initialize [binding]. */
    private var baseBinding: VB? = null

    override val binding get() = baseBinding ?: error("The binding is only available between onCreateView and onDestroyView.")

    @CallSuper
    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        baseBinding = onInflateBinding(inflater, container)

        return baseBinding?.root
    }

    @CallSuper
    override fun onDestroyView() {
        baseBinding = null

        super.onDestroyView()
    }

    /**
     * Called when inflating the [ViewBinding] for the current fragment.
     *
     * You can override this function to manually create the current [ViewBinding].
     * @param inflater the current layout inflater.
     * @param container the parent container view.
     * @return [VB]
     */
    protected open fun onInflateBinding(inflater: LayoutInflater, container: ViewGroup?) =
        ViewBindingBuilder.fromGeneric<VB>(this).inflate(inflater, container, attachToParent = false)
}