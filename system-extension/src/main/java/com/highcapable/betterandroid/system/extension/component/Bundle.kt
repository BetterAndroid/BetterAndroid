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
@file:JvmName("BundleUtils")

package com.highcapable.betterandroid.system.extension.component

import android.os.Bundle
import android.os.Parcelable
import android.util.SparseArray
import androidx.core.os.BundleCompat
import com.highcapable.kavaref.extension.classOf
import java.io.Serializable

/**
 * Gets the [Serializable] data (compat).
 * @see BundleCompat.getSerializable
 * @receiver the current bundle.
 * @param name the key name.
 * @return [T] or null.
 */
inline fun <reified T : Serializable> Bundle.getSerializableCompat(name: String) =
    getSerializableCompat(classOf<T>(primitiveType = false), name)

/**
 * Gets the [Serializable] data (compat).
 * @see Bundle.getSerializableCompat
 * @see BundleCompat.getSerializable
 * @receiver the current bundle.
 * @param type the value type.
 * @param name the key name.
 * @return [T] or null.
 */
fun <T : Serializable> Bundle.getSerializableCompat(type: Class<T>, name: String) =
    BundleCompat.getSerializable(this, name, type)

/**
 * Gets the [Parcelable] data (compat).
 * @see BundleCompat.getParcelable
 * @receiver the current bundle.
 * @param name the key name.
 * @return [T] or null.
 */
inline fun <reified T : Parcelable> Bundle.getParcelableCompat(name: String) =
    getParcelableCompat(classOf<T>(), name)

/**
 * Gets the [Parcelable] data (compat).
 * @see Bundle.getParcelableCompat
 * @see BundleCompat.getParcelable
 * @receiver the current bundle.
 * @param type the value type.
 * @param name the key name.
 * @return [T] or null.
 */
fun <T : Parcelable> Bundle.getParcelableCompat(type: Class<T>, name: String) =
    BundleCompat.getParcelable(this, name, type)

/**
 * Gets the [Parcelable] array data (compat).
 * @see BundleCompat.getParcelableArray
 * @receiver the current bundle.
 * @param name the key name.
 * @return [Array] of [Parcelable] or null.
 */
inline fun <reified T : Parcelable> Bundle.getParcelableArrayCompat(name: String) =
    getParcelableArrayCompat(classOf<T>(), name)

/**
 * Gets the [Parcelable] array data (compat).
 * @see Bundle.getParcelableArrayCompat
 * @see BundleCompat.getParcelableArray
 * @receiver the current bundle.
 * @param type the element type.
 * @param name the key name.
 * @return [Array] of [Parcelable] or null.
 */
fun <T : Parcelable> Bundle.getParcelableArrayCompat(type: Class<T>, name: String) =
    BundleCompat.getParcelableArray(this, name, type)

/**
 * Gets the [Parcelable] array list data (compat).
 * @see BundleCompat.getParcelableArrayList
 * @receiver the current bundle.
 * @param name the key name.
 * @return [ArrayList] of [T] or null.
 */
inline fun <reified T : Parcelable> Bundle.getParcelableArrayListCompat(name: String) =
    getParcelableArrayListCompat(classOf<T>(), name)

/**
 * Gets the [Parcelable] array list data (compat).
 * @see Bundle.getParcelableArrayListCompat
 * @see BundleCompat.getParcelableArrayList
 * @receiver the current bundle.
 * @param type the element type.
 * @param name the key name.
 * @return [ArrayList] of [T] or null.
 */
fun <T : Parcelable> Bundle.getParcelableArrayListCompat(type: Class<T>, name: String) =
    BundleCompat.getParcelableArrayList(this, name, type)

/**
 * Gets the [Parcelable] sparse array data (compat).
 * @see BundleCompat.getSparseParcelableArray
 * @receiver the current bundle.
 * @param name the key name.
 * @return [SparseArray] of [T] or null.
 */
inline fun <reified T : Parcelable> Bundle.getSparseParcelableArrayCompat(name: String) =
    getSparseParcelableArrayCompat(classOf<T>(), name)

/**
 * Gets the [Parcelable] sparse array data (compat).
 * @see Bundle.getSparseParcelableArrayCompat
 * @see BundleCompat.getSparseParcelableArray
 * @receiver the current bundle.
 * @param type the element type.
 * @param name the key name.
 * @return [SparseArray] of [T] or null.
 */
fun <T : Parcelable> Bundle.getSparseParcelableArrayCompat(type: Class<T>, name: String) =
    BundleCompat.getSparseParcelableArray(this, name, type)