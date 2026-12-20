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
 * This file is created by fankes on 2024/12/17.
 */
@file:Suppress("unused")
@file:JvmName("CoroutinesUtils")

package com.highcapable.betterandroid.ui.extension.component

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/**
 * Directly calls the [launch] function from [LifecycleOwner.lifecycleScope] to start a coroutine.
 * @see CoroutineScope.launch
 */
@JvmSynthetic
fun LifecycleOwner.launch(
    context: CoroutineContext = EmptyCoroutineContext,
    start: CoroutineStart = CoroutineStart.DEFAULT,
    block: suspend CoroutineScope.() -> Unit
) = lifecycleScope.launch(context, start, block)

/**
 * Directly calls the [async] function from [LifecycleOwner.lifecycleScope] to start a coroutine.
 * @see CoroutineScope.async
 */
@JvmSynthetic
fun <T> LifecycleOwner.async(
    context: CoroutineContext = EmptyCoroutineContext,
    start: CoroutineStart = CoroutineStart.DEFAULT,
    block: suspend CoroutineScope.() -> T
) = lifecycleScope.async(context, start, block)

/**
 * Starts delayed coroutine task.
 *
 * Usage:
 *
 * ```kotlin
 * // Delay 500 milliseconds to run the block.
 * // For the original android Handler usage.
 * Handler().postDelayed({
 *     // Do something.
 * }, 500)
 * // For this function usage.
 * runDelayed(500) {
 *     // Do something.
 * }
 * ```
 * @receiver the coroutine scope.
 * @param duration delay time in milliseconds, default is 150.
 * @param context coroutine context, default is [EmptyCoroutineContext].
 * @param withContext with context dispatcher, default is [Dispatchers.Main].
 * @param block result block.
 */
@JvmSynthetic
fun CoroutineScope.runDelayed(
    duration: Long = 150,
    context: CoroutineContext = EmptyCoroutineContext,
    withContext: CoroutineDispatcher = Dispatchers.Main,
    block: () -> Unit
) = runDelayed(duration.milliseconds, context, withContext, block)

/**
 * Starts delayed coroutine task.
 * @see CoroutineScope.runDelayed
 * @receiver the coroutine scope.
 * @param duration delay duration.
 * @param context coroutine context, default is [EmptyCoroutineContext].
 * @param withContext with context dispatcher, default is [Dispatchers.Main].
 * @param block result block.
 */
@JvmSynthetic
fun CoroutineScope.runDelayed(
    duration: Duration,
    context: CoroutineContext = EmptyCoroutineContext,
    withContext: CoroutineDispatcher = Dispatchers.Main,
    block: () -> Unit
) = launch(context) {
    delay(duration)
    withContext(withContext) { block() }
}

/**
 * Starts a coroutine task with a countdown.
 *
 * Usage:
 *
 * ```kotlin
 * // Countdown from 10 to 0, delay 1000 milliseconds each time.
 * repeatWithDelay(10) { index ->
 *     Log.d("Repeat", "Index: $index")
 * }
 * ```
 * @receiver the coroutine scope.
 * @param times the countdown times.
 * @param downTo the countdown end value, default is 0.
 * @param duration delay time in milliseconds, default is 1000.
 * @param context coroutine context, default is [EmptyCoroutineContext].
 * @param withContext with context dispatcher, default is [Dispatchers.Main].
 * @param block result block.
 */
@JvmSynthetic
fun CoroutineScope.repeatWithDelay(
    times: Int,
    downTo: Int = 0,
    duration: Long = 1000,
    context: CoroutineContext = EmptyCoroutineContext,
    withContext: CoroutineDispatcher = Dispatchers.Main,
    block: (index: Int) -> Unit
) = repeatWithDelay(times, downTo, duration.milliseconds, context, withContext, block)

/**
 * Starts a coroutine task with a countdown.
 * @see CoroutineScope.repeatWithDelay
 * @receiver the coroutine scope.
 * @param times the countdown times.
 * @param downTo the countdown end value, default is 0.
 * @param duration delay duration.
 * @param context coroutine context, default is [EmptyCoroutineContext].
 * @param withContext with context dispatcher, default is [Dispatchers.Main].
 * @param block result block.
 */
@JvmSynthetic
fun CoroutineScope.repeatWithDelay(
    times: Int,
    downTo: Int = 0,
    duration: Duration,
    context: CoroutineContext = EmptyCoroutineContext,
    withContext: CoroutineDispatcher = Dispatchers.Main,
    block: (index: Int) -> Unit
) = launch(context) {
    for (index in times downTo downTo) {
        delay(duration)
        withContext(withContext) { block(index) }
    }
}

/**
 * Starts delayed coroutine task.
 * @see CoroutineScope.runDelayed
 */
@JvmSynthetic
fun LifecycleOwner.runDelayed(
    duration: Long = 150,
    context: CoroutineContext = EmptyCoroutineContext,
    withContext: CoroutineDispatcher = Dispatchers.Main,
    block: () -> Unit
) = runDelayed(duration.milliseconds, context, withContext, block)

/**
 * Starts delayed coroutine task.
 * @see CoroutineScope.runDelayed
 */
@JvmSynthetic
fun LifecycleOwner.runDelayed(
    duration: Duration,
    context: CoroutineContext = EmptyCoroutineContext,
    withContext: CoroutineDispatcher = Dispatchers.Main,
    block: () -> Unit
) = lifecycleScope.runDelayed(duration, context, withContext, block)

/**
 * Starts a coroutine task with a countdown.
 * @see CoroutineScope.repeatWithDelay
 */
@JvmSynthetic
fun LifecycleOwner.repeatWithDelay(
    times: Int,
    downTo: Int = 0,
    duration: Long = 1000,
    context: CoroutineContext = EmptyCoroutineContext,
    withContext: CoroutineDispatcher = Dispatchers.Main,
    block: (index: Int) -> Unit
) = repeatWithDelay(times, downTo, duration.milliseconds, context, withContext, block)

/**
 * Starts a coroutine task with a countdown.
 * @see CoroutineScope.repeatWithDelay
 */
@JvmSynthetic
fun LifecycleOwner.repeatWithDelay(
    times: Int,
    downTo: Int = 0,
    duration: Duration,
    context: CoroutineContext = EmptyCoroutineContext,
    withContext: CoroutineDispatcher = Dispatchers.Main,
    block: (index: Int) -> Unit
) = lifecycleScope.repeatWithDelay(times, downTo, duration, context, withContext, block)