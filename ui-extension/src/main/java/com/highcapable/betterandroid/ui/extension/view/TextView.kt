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
@file:Suppress("unused", "SetTextI18n")
@file:JvmName("TextViewUtils")

package com.highcapable.betterandroid.ui.extension.view

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.text.method.DigitsKeyListener
import android.widget.EditText
import android.widget.TextView
import androidx.annotation.ColorInt
import com.highcapable.betterandroid.system.extension.utils.AndroidVersion
import java.util.Locale

/**
 * Gets the text view's ellipsize status.
 * @receiver [TextView]
 * @return [Boolean]
 */
val TextView.isEllipsize get() = runCatching { layout.getEllipsisCount(lineCount - 1) > 0 }.getOrNull() ?: false

/**
 * Gets or sets the text view's underline style.
 * @receiver [TextView]
 * @return [Boolean]
 */
var TextView.isUnderline
    get() = paintFlags and Paint.UNDERLINE_TEXT_FLAG != 0
    set(value) {
        paintFlags = if (value) paintFlags or Paint.UNDERLINE_TEXT_FLAG else paintFlags and Paint.UNDERLINE_TEXT_FLAG.inv()
    }

/**
 * Gets or sets the text view's strike through style.
 * @receiver [TextView]
 * @return [Boolean]
 */
var TextView.isStrikeThrough
    get() = paintFlags and Paint.STRIKE_THRU_TEXT_FLAG != 0
    set(value) {
        paintFlags = if (value) paintFlags or Paint.STRIKE_THRU_TEXT_FLAG else paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
    }

/**
 * Gets or sets the text view's text color.
 * @receiver [TextView]
 * @return [Int]
 */
var TextView.textColor
    @ColorInt get() = currentTextColor
    set(@ColorInt value) {
        setTextColor(value)
    }

/**
 * Calls [TextView.getText] and [toString].
 *
 * Returns an empty string if the text is `null`.
 * @receiver [TextView]
 * @return [String]
 */
fun TextView.textToString() = text as? String? ?: text?.toString() ?: ""

/**
 * Calls [TextView.getHint] and [toString].
 *
 * Returns an empty string if the hint is `null`.
 * @receiver [TextView]
 * @return [String]
 */
fun TextView.hintToString() = hint as? String? ?: hint?.toString() ?: ""

/**
 * Updates the edit text's text and sets the cursor to the end.
 * @receiver [EditText]
 * @param text the text.
 */
fun EditText.updateText(text: CharSequence?) {
    setText(text)

    // The [setText] can be overridden by user,
    // so here we should use [getText] to get the text again.
    val afterText = getText() ?: return
    if (afterText.isNotEmpty()) setSelection(afterText.length)
}

/**
 * Clears the text view's text.
 * @receiver [TextView]
 */
fun TextView.clear() {
    text = ""
}

/**
 * Updates the text view's typeface.
 * @receiver [TextView]
 * @param style the style.
 * @param tf the typeface, default is null.
 */
@JvmOverloads
fun TextView.updateTypeface(style: Int, tf: Typeface? = null) = setTypeface(tf, style)

/**
 * Updates the text view's compound drawables.
 * @see TextView.setCompoundDrawables
 * @receiver [TextView]
 * @param left the left drawable.
 * @param top the top drawable.
 * @param right the right drawable.
 * @param bottom the bottom drawable.
 */
@JvmOverloads
fun TextView.updateCompoundDrawables(
    left: Drawable? = compoundDrawables[0],
    top: Drawable? = compoundDrawables[1],
    right: Drawable? = compoundDrawables[2],
    bottom: Drawable? = compoundDrawables[3],
) = setCompoundDrawables(left, top, right, bottom)

/**
 * Updates the text view's compound drawables with intrinsic bounds.
 * @see TextView.setCompoundDrawablesWithIntrinsicBounds
 * @receiver [TextView]
 * @param left the left drawable.
 * @param top the top drawable.
 * @param right the right drawable.
 * @param bottom the bottom drawable.
 */
@JvmOverloads
fun TextView.updateCompoundDrawablesWithIntrinsicBounds(
    left: Drawable? = compoundDrawables[0],
    top: Drawable? = compoundDrawables[1],
    right: Drawable? = compoundDrawables[2],
    bottom: Drawable? = compoundDrawables[3],
) = setCompoundDrawablesWithIntrinsicBounds(left, top, right, bottom)

/**
 * Sets the text view's digits.
 * @receiver [TextView]
 * @param acceptedChars the allowed chars.
 * @param inputType the input type, default is [TextView.getInputType].
 * @param locale the locale, default is [Locale.ROOT], require Android 8.0 (26).
 */
@JvmOverloads
fun TextView.setDigits(
    acceptedChars: String,
    inputType: Int = this.inputType,
    locale: Locale = Locale.ROOT
) {
    keyListener = when {
        AndroidVersion.isAtLeast(AndroidVersion.O) ->
            object : DigitsKeyListener(locale) {
                override fun getInputType() = inputType
                override fun getAcceptedChars() = acceptedChars.toCharArray()
            }
        else ->
            @Suppress("DEPRECATION")
            object : DigitsKeyListener() {
                override fun getInputType() = inputType
                override fun getAcceptedChars() = acceptedChars.toCharArray()
            }
    }
}