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
@file:JvmName("ParcelUtils")

package com.highcapable.betterandroid.system.extension.component

import android.os.Parcel
import android.os.Parcelable
import android.util.SparseArray
import androidx.annotation.RequiresApi
import androidx.core.os.ParcelCompat
import com.highcapable.betterandroid.system.extension.utils.AndroidVersion
import com.highcapable.kavaref.extension.classOf
import java.io.Serializable

/**
 * Reads the [Parcelable] data (compat).
 * @see ParcelCompat.readParcelable
 * @receiver the current parcel.
 * @param loader the class loader or null.
 * @return [T] or null.
 */
inline fun <reified T : Parcelable> Parcel.readParcelableCompat(loader: ClassLoader? = null) =
    readParcelableCompat(classOf<T>(), loader)

/**
 * Reads the [Parcelable] data (compat).
 * @see Parcel.readParcelableCompat
 * @see ParcelCompat.readParcelable
 * @receiver the current parcel.
 * @param type the value type.
 * @param loader the class loader or null.
 * @return [T] or null.
 */
@JvmOverloads
fun <T : Parcelable> Parcel.readParcelableCompat(type: Class<T>, loader: ClassLoader? = null) =
    ParcelCompat.readParcelable(this, loader, type)

/**
 * Reads the [Serializable] data (compat).
 * @see ParcelCompat.readSerializable
 * @receiver the current parcel.
 * @param loader the class loader or null.
 * @return [T] or null.
 */
inline fun <reified T : Serializable> Parcel.readSerializableCompat(loader: ClassLoader? = null) =
    readSerializableCompat(classOf<T>(primitiveType = false), loader)

/**
 * Reads the [Serializable] data (compat).
 * @see Parcel.readSerializableCompat
 * @see ParcelCompat.readSerializable
 * @receiver the current parcel.
 * @param type the value type.
 * @param loader the class loader or null.
 * @return [T] or null.
 */
@JvmOverloads
fun <T : Serializable> Parcel.readSerializableCompat(type: Class<T>, loader: ClassLoader? = null) =
    ParcelCompat.readSerializable(this, loader, type)

/**
 * Reads the array data (compat).
 * @see ParcelCompat.readArray
 * @receiver the current parcel.
 * @param loader the class loader or null.
 * @return [Array] of objects or null.
 */
inline fun <reified T> Parcel.readArrayCompat(loader: ClassLoader? = null): Array<Any?>? {
    val type: Class<T & Any> = classOf(primitiveType = false)
    return readArrayCompat(type, loader)
}

/**
 * Reads the array data (compat).
 * @see Parcel.readArrayCompat
 * @see ParcelCompat.readArray
 * @receiver the current parcel.
 * @param type the element type.
 * @param loader the class loader or null.
 * @return [Array] of objects or null.
 */
@JvmOverloads
fun <T> Parcel.readArrayCompat(type: Class<T>, loader: ClassLoader? = null) =
    ParcelCompat.readArray(this, loader, type)

/**
 * Reads the array list data (compat).
 * @see ParcelCompat.readArrayList
 * @receiver the current parcel.
 * @param loader the class loader or null.
 * @return [ArrayList] of [T] or null.
 */
inline fun <reified T> Parcel.readArrayListCompat(loader: ClassLoader? = null): ArrayList<T>? {
    val type: Class<T & Any> = classOf(primitiveType = false)
    return readArrayListCompat<T>(type, loader)
}

/**
 * Reads the array list data (compat).
 * @see Parcel.readArrayListCompat
 * @see ParcelCompat.readArrayList
 * @receiver the current parcel.
 * @param type the element type.
 * @param loader the class loader or null.
 * @return [ArrayList] of [T] or null.
 */
@JvmOverloads
fun <T> Parcel.readArrayListCompat(type: Class<out T>, loader: ClassLoader? = null) =
    ParcelCompat.readArrayList(this, loader, type)

/**
 * Reads the sparse array data (compat).
 * @see ParcelCompat.readSparseArray
 * @receiver the current parcel.
 * @param loader the class loader or null.
 * @return [SparseArray] of [T] or null.
 */
inline fun <reified T> Parcel.readSparseArrayCompat(loader: ClassLoader? = null): SparseArray<T>? {
    val type: Class<T & Any> = classOf(primitiveType = false)
    return readSparseArrayCompat<T>(type, loader)
}

/**
 * Reads the sparse array data (compat).
 * @see Parcel.readSparseArrayCompat
 * @see ParcelCompat.readSparseArray
 * @receiver the current parcel.
 * @param type the element type.
 * @param loader the class loader or null.
 * @return [SparseArray] of [T] or null.
 */
@JvmOverloads
fun <T> Parcel.readSparseArrayCompat(type: Class<out T>, loader: ClassLoader? = null) =
    ParcelCompat.readSparseArray(this, loader, type)

/**
 * Reads the hash map data (compat).
 * @see ParcelCompat.readHashMap
 * @receiver the current parcel.
 * @param loader the class loader or null.
 * @return [HashMap] of [K] and [V] or null.
 */
inline fun <reified K, reified V> Parcel.readHashMapCompat(loader: ClassLoader? = null): HashMap<K, V>? {
    val keyType: Class<K & Any> = classOf(primitiveType = false)
    val valueType: Class<V & Any> = classOf(primitiveType = false)

    return readHashMapCompat<K, V>(keyType, valueType, loader)
}

/**
 * Reads the hash map data (compat).
 * @see Parcel.readHashMapCompat
 * @see ParcelCompat.readHashMap
 * @receiver the current parcel.
 * @param keyType the key type.
 * @param valueType the value type.
 * @param loader the class loader or null.
 * @return [HashMap] of [K] and [V] or null.
 */
@JvmOverloads
fun <K, V> Parcel.readHashMapCompat(keyType: Class<out K>, valueType: Class<out V>, loader: ClassLoader? = null) =
    ParcelCompat.readHashMap(this, loader, keyType, valueType)

/**
 * Reads the list data into [outVal] (compat).
 * @see ParcelCompat.readList
 * @receiver the current parcel.
 * @param outVal the destination list.
 * @param loader the class loader or null.
 */
inline fun <reified T> Parcel.readListCompat(outVal: MutableList<in T>, loader: ClassLoader? = null) {
    val type: Class<T & Any> = classOf(primitiveType = false)
    readListCompat(outVal, type, loader)
}

/**
 * Reads the list data into [outVal] (compat).
 * @see Parcel.readListCompat
 * @see ParcelCompat.readList
 * @receiver the current parcel.
 * @param outVal the destination list.
 * @param type the element type.
 * @param loader the class loader or null.
 */
@JvmOverloads
fun <T> Parcel.readListCompat(outVal: MutableList<in T>, type: Class<T>, loader: ClassLoader? = null) =
    ParcelCompat.readList(this, outVal, loader, type)

/**
 * Reads the map data into [outVal] (compat).
 * @see ParcelCompat.readMap
 * @receiver the current parcel.
 * @param outVal the destination map.
 * @param loader the class loader or null.
 */
inline fun <reified K, reified V> Parcel.readMapCompat(outVal: MutableMap<in K, in V>, loader: ClassLoader? = null) {
    val keyType: Class<K & Any> = classOf(primitiveType = false)
    val valueType: Class<V & Any> = classOf(primitiveType = false)

    readMapCompat(outVal, keyType, valueType, loader)
}

/**
 * Reads the map data into [outVal] (compat).
 * @see Parcel.readMapCompat
 * @see ParcelCompat.readMap
 * @receiver the current parcel.
 * @param outVal the destination map.
 * @param keyType the key type.
 * @param valueType the value type.
 * @param loader the class loader or null.
 */
@JvmOverloads
fun <K, V> Parcel.readMapCompat(
    outVal: MutableMap<in K, in V>,
    keyType: Class<K>,
    valueType: Class<V>,
    loader: ClassLoader? = null
) = ParcelCompat.readMap(this, outVal, loader, keyType, valueType)

/**
 * Reads the [Parcelable] array data (compat).
 * @see ParcelCompat.readParcelableArrayTyped
 * @receiver the current parcel.
 * @param loader the class loader or null.
 * @return [Array] of [Parcelable] or null.
 */
inline fun <reified T> Parcel.readParcelableArrayTypedCompat(loader: ClassLoader? = null): Array<out Parcelable>? {
    val type: Class<T & Any> = classOf(primitiveType = false)
    return readParcelableArrayTypedCompat(type, loader)
}

/**
 * Reads the [Parcelable] array data (compat).
 * @see Parcel.readParcelableArrayTypedCompat
 * @see ParcelCompat.readParcelableArrayTyped
 * @receiver the current parcel.
 * @param type the element type.
 * @param loader the class loader or null.
 * @return [Array] of [Parcelable] or null.
 */
@JvmOverloads
fun <T> Parcel.readParcelableArrayTypedCompat(type: Class<T>, loader: ClassLoader? = null) =
    ParcelCompat.readParcelableArrayTyped(this, loader, type)

/**
 * Reads the [Parcelable] list data into [list] (compat).
 * @see ParcelCompat.readParcelableList
 * @receiver the current parcel.
 * @param list the destination list.
 * @param loader the class loader or null.
 * @return the destination [list].
 */
@RequiresApi(AndroidVersion.Q)
inline fun <reified T> Parcel.readParcelableListCompat(list: MutableList<T>, loader: ClassLoader? = null): MutableList<T> {
    val type: Class<T & Any> = classOf(primitiveType = false)
    return ParcelCompat.readParcelableList(this, list, loader, type)
}

/**
 * Reads the [Parcelable] list data into [list] (compat).
 * @see Parcel.readParcelableListCompat
 * @see ParcelCompat.readParcelableList
 * @receiver the current parcel.
 * @param list the destination list.
 * @param type the element type.
 * @param loader the class loader or null.
 * @return the destination [list].
 */
@RequiresApi(AndroidVersion.Q)
@JvmOverloads
fun <T> Parcel.readParcelableListCompat(list: MutableList<T>, type: Class<T>, loader: ClassLoader? = null) =
    ParcelCompat.readParcelableList(this, list, loader, type)

/**
 * Reads the [Parcelable.Creator] data (compat).
 * @see ParcelCompat.readParcelableCreator
 * @receiver the current parcel.
 * @param loader the class loader or null.
 * @return [Parcelable.Creator] of [T] or null.
 */
@RequiresApi(AndroidVersion.R)
inline fun <reified T> Parcel.readParcelableCreatorCompat(loader: ClassLoader? = null): Parcelable.Creator<T>? {
    val type: Class<T & Any> = classOf(primitiveType = false)
    return ParcelCompat.readParcelableCreator(this, loader, type)
}

/**
 * Reads the [Parcelable.Creator] data (compat).
 * @see Parcel.readParcelableCreatorCompat
 * @see ParcelCompat.readParcelableCreator
 * @receiver the current parcel.
 * @param type the value type.
 * @param loader the class loader or null.
 * @return [Parcelable.Creator] of [T] or null.
 */
@RequiresApi(AndroidVersion.R)
@JvmOverloads
fun <T> Parcel.readParcelableCreatorCompat(type: Class<T>, loader: ClassLoader? = null) =
    ParcelCompat.readParcelableCreator(this, loader, type)

/**
 * Reads a boolean value (compat).
 * @see ParcelCompat.readBoolean
 * @receiver the current parcel.
 * @return the boolean value.
 */
fun Parcel.readBooleanCompat() = ParcelCompat.readBoolean(this)

/**
 * Writes a boolean value (compat).
 * @see ParcelCompat.writeBoolean
 * @receiver the current parcel.
 * @param value the boolean value.
 */
fun Parcel.writeBooleanCompat(value: Boolean) = ParcelCompat.writeBoolean(this, value)