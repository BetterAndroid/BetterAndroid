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
 * This file is created by fankes on 2023/4/18.
 */
@file:Suppress("unused")
@file:JvmName("IntentUtils")
@file:JvmMultifileClass

package com.highcapable.betterandroid.system.extension.component

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Parcelable
import androidx.core.content.IntentCompat
import com.highcapable.kavaref.extension.classOf
import java.io.Serializable

/**
 * Creates an intent for a specific component with the class type [T].
 * @param packageContext a Context of the application package implementing this class.
 * @return [Intent]
 */
inline fun <reified T : Any> Intent(packageContext: Context) = Intent(packageContext, classOf<T>())

/**
 * Creates an intent for a specific component with the class type [T].
 * @param action the Intent action, such as ACTION_VIEW.
 * @param uri the Intent data URI.
 * @param packageContext a Context of the application package implementing this class.
 * @return [Intent]
 */
inline fun <reified T : Any> Intent(action: String, uri: Uri, packageContext: Context) = Intent(action, uri, packageContext, classOf<T>())

/**
 * Gets the [Serializable] data (compat).
 * @see IntentCompat.getSerializableExtra
 * @receiver the current intent.
 * @param name the key name.
 * @return [T] or null.
 */
inline fun <reified T : Serializable> Intent.getSerializableExtraCompat(name: String) =
    getSerializableExtraCompat(classOf<T>(primitiveType = false), name)

/**
 * Gets the [Serializable] data (compat).
 * @see Intent.getSerializableExtraCompat
 * @see IntentCompat.getSerializableExtra
 * @receiver the current intent.
 * @param type the value type.
 * @param name the key name.
 * @return [T] or null.
 */
fun <T : Serializable> Intent.getSerializableExtraCompat(type: Class<T>, name: String) =
    IntentCompat.getSerializableExtra(this, name, type)

/**
 * Gets the [Parcelable] data (compat).
 * @see IntentCompat.getParcelableExtra
 * @receiver the current intent.
 * @param name the key name.
 * @return [T] or null.
 */
inline fun <reified T : Parcelable> Intent.getParcelableExtraCompat(name: String) =
    getParcelableExtraCompat(classOf<T>(), name)

/**
 * Gets the [Parcelable] data (compat).
 * @see Intent.getParcelableExtraCompat
 * @see IntentCompat.getParcelableExtra
 * @receiver the current intent.
 * @param type the value type.
 * @param name the key name.
 * @return [T] or null.
 */
fun <T : Parcelable> Intent.getParcelableExtraCompat(type: Class<T>, name: String) =
    IntentCompat.getParcelableExtra(this, name, type)

/**
 * Gets the [Parcelable] array data (compat).
 * @see IntentCompat.getParcelableArrayExtra
 * @receiver the current intent.
 * @param name the key name.
 * @return [Array]<[Parcelable]> or null.
 */
inline fun <reified T : Parcelable> Intent.getParcelableArrayExtraCompat(name: String) =
    getParcelableArrayExtraCompat(classOf<T>(), name)

/**
 * Gets the [Parcelable] array data (compat).
 * @see Intent.getParcelableArrayExtraCompat
 * @see IntentCompat.getParcelableArrayExtra
 * @receiver the current intent.
 * @param type the element type.
 * @param name the key name.
 * @return [Array]<[Parcelable]> or null.
 */
fun <T : Parcelable> Intent.getParcelableArrayExtraCompat(type: Class<T>, name: String) =
    IntentCompat.getParcelableArrayExtra(this, name, type)

/**
 * Gets the [Parcelable] array list data (compat).
 * @see IntentCompat.getParcelableArrayListExtra
 * @receiver the current intent.
 * @param name the key name.
 * @return [ArrayList]<[T]> or null.
 */
inline fun <reified T : Parcelable> Intent.getParcelableArrayListExtraCompat(name: String) =
    getParcelableArrayListExtraCompat(classOf<T>(), name)

/**
 * Gets the [Parcelable] array list data (compat).
 * @see Intent.getParcelableArrayListExtraCompat
 * @see IntentCompat.getParcelableArrayListExtra
 * @receiver the current intent.
 * @param type the element type.
 * @param name the key name.
 * @return [ArrayList]<[T]> or null.
 */
fun <T : Parcelable> Intent.getParcelableArrayListExtraCompat(type: Class<T>, name: String) =
    IntentCompat.getParcelableArrayListExtra(this, name, type)