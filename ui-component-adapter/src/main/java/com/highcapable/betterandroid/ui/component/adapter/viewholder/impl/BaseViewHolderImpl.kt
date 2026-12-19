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
 * This file is created by fankes on 2025/3/7.
 */
package com.highcapable.betterandroid.ui.component.adapter.viewholder.impl

import android.content.Context
import android.view.View
import android.view.ViewGroup
import com.highcapable.betterandroid.ui.component.adapter.viewholder.delegate.base.ViewHolderDelegate
import com.highcapable.betterandroid.ui.component.adapter.viewholder.impl.proxy.IViewHolderImpl

/**
 * Implements the view holder for base adapter view.
 * @param delegateInstance the delegate instance.
 * @param rootView the item root view.
 */
class BaseViewHolderImpl<VD : Any> private constructor(
    override val delegateInstance: VD,
    override val rootView: View
) : IViewHolderImpl<VD> {

    internal companion object {

        /**
         * Creates a new [BaseViewHolderImpl]<[VD]> from [delegate] and [context].
         * @param delegate the view holder delegate.
         * @param context the current context.
         * @param parent the parent view group.
         * @return [BaseViewHolderImpl]<[VD]>
         */
        fun <VD : Any> from(
            delegate: ViewHolderDelegate<VD>,
            context: Context,
            parent: ViewGroup?
        ): BaseViewHolderImpl<VD> {
            val instance = delegate.create(context, parent)
            val itemView = delegate.getView(instance)

            return BaseViewHolderImpl(instance, itemView)
        }
    }
}