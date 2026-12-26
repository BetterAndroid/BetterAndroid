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
@file:Suppress("unused")
@file:JvmName("IntentUtils")
@file:JvmMultifileClass

package com.highcapable.betterandroid.system.extension.component

import android.os.Bundle
import android.os.Parcelable
import java.io.Serializable

@Deprecated(message = "Use getSerializableCompat instead.", level = DeprecationLevel.HIDDEN)
inline fun <reified T : Serializable> Bundle.getSerializableCompat(name: String) = getSerializableCompat<T>(name)

@Deprecated(message = "Use getParcelableCompat instead.", level = DeprecationLevel.HIDDEN)
inline fun <reified T : Parcelable> Bundle.getParcelableCompat(name: String) = getParcelableCompat<T>(name)

@Deprecated(message = "Use getSerializableCompat instead.", level = DeprecationLevel.HIDDEN)
fun <T : Serializable> Bundle.getSerializableCompat(type: Class<T>, name: String) = getSerializableCompat(type, name)

@Deprecated(message = "Use getParcelableCompat instead.", level = DeprecationLevel.HIDDEN)
fun <T : Parcelable> Bundle.getParcelableCompat(type: Class<T>, name: String) = getParcelableCompat(type, name)