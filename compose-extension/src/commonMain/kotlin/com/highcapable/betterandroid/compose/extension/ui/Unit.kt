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
 * This file is created by fankes on 2023/12/4.
 */
@file:Suppress("unused")

package com.highcapable.betterandroid.compose.extension.ui

import androidx.compose.runtime.Stable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.layout.ScaleFactor
import androidx.compose.ui.layout.isSpecified
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified

/**
 * Returns this [Dp] if specified, or null otherwise.
 * @receiver [Dp]
 * @return [Dp] or null.
 */
@Stable
fun Dp.takeOrNull() = if (isSpecified) this else null

/**
 * Returns this [DpSize] if specified, or null otherwise.
 * @receiver [DpSize]
 * @return [DpSize] or null.
 */
@Stable
fun DpSize.takeOrNull() = if (isSpecified) this else null

/**
 * Returns this [TextUnit] if specified, or null otherwise.
 * @receiver [TextUnit]
 * @return [TextUnit] or null.
 */
@Stable
fun TextUnit.takeOrNull() = if (isSpecified) this else null

/**
 * Returns this [Size] if specified, or null otherwise.
 * @receiver [Size]
 * @return [Size] or null.
 */
@Stable
fun Size.takeOrNull() = if (isSpecified) this else null

/**
 * Returns this [Offset] if specified, or null otherwise.
 * @receiver [Offset]
 * @return [Offset] or null.
 */
@Stable
fun Offset.takeOrNull() = if (isSpecified) this else null

/**
 * Returns this [DpOffset] if specified, or null otherwise.
 * @receiver [DpOffset]
 * @return [DpOffset] or null.
 */
@Stable
fun DpOffset.takeOrNull() = if (isSpecified) this else null

/**
 * Returns this [ScaleFactor] if specified, or null otherwise.
 * @receiver [ScaleFactor]
 * @return [ScaleFactor] or null.
 */
@Stable
fun ScaleFactor.takeOrNull() = if (isSpecified) this else null

// region Deprecated functions for backward compatibility

/**
 * Returns this [Dp] if specified, or null otherwise.
 *
 * - Use [takeOrNull] instead.
 */
@Deprecated(message = "Use takeOrNull instead.", replaceWith = ReplaceWith("takeOrNull()"))
@Stable
fun Dp.orNull() = takeOrNull()

/**
 * Returns this [DpSize] if specified, or null otherwise.
 *
 * - Use [takeOrNull] instead.
 */
@Deprecated(message = "Use takeOrNull instead.", replaceWith = ReplaceWith("takeOrNull()"))
@Stable
fun DpSize.orNull() = takeOrNull()

/**
 * Returns this [TextUnit] if specified, or null otherwise.
 *
 * - Use [takeOrNull] instead.
 */
@Deprecated(message = "Use takeOrNull instead.", replaceWith = ReplaceWith("takeOrNull()"))
@Stable
fun TextUnit.orNull() = takeOrNull()

/**
 * Returns this [Size] if specified, or null otherwise.
 *
 * - Use [takeOrNull] instead.
 */
@Deprecated(message = "Use takeOrNull instead.", replaceWith = ReplaceWith("takeOrNull()"))
@Stable
fun Size.orNull() = takeOrNull()

/**
 * Returns this [Offset] if specified, or null otherwise.
 *
 * - Use [takeOrNull] instead.
 */
@Deprecated(message = "Use takeOrNull instead.", replaceWith = ReplaceWith("takeOrNull()"))
@Stable
fun Offset.orNull() = takeOrNull()

/**
 * Returns this [DpOffset] if specified, or null otherwise.
 *
 * - Use [takeOrNull] instead.
 */
@Deprecated(message = "Use takeOrNull instead.", replaceWith = ReplaceWith("takeOrNull()"))
@Stable
fun DpOffset.orNull() = takeOrNull()

/**
 * Returns this [ScaleFactor] if specified, or null otherwise.
 *
 * - Use [takeOrNull] instead.
 */
@Deprecated(message = "Use takeOrNull instead.", replaceWith = ReplaceWith("takeOrNull()"))
@Stable
fun ScaleFactor.orNull() = takeOrNull()

// endregion