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
 * This file is created by fankes on 2023/12/16.
 */
@file:Suppress("unused")

package com.highcapable.betterandroid.ui.component.systembar.style

import android.graphics.Color
import androidx.annotation.ColorInt
import com.highcapable.betterandroid.ui.extension.graphics.isLightColor

/**
 * Defines the style of the system bars.
 * @param color the background color.
 * @param darkContent whether the content color is dark.
 */
data class SystemBarStyle(@field:ColorInt val color: Int? = null, val darkContent: Boolean? = null) {

    companion object {

        /**
         * An auto system bar style.
         *
         * Follows the system dark mode setting.
         * Light mode uses a white background & dark content color,
         * and dark mode uses a black background & light content color.
         */
        @JvmStatic
        val Auto = SystemBarStyle()

        /**
         * An auto transparent system bar style.
         *
         * Follows the system dark mode setting.
         * Light mode uses a dark content color, and dark mode uses
         * a light content color. Both modes use a transparent background.
         */
        @JvmStatic
        val AutoTransparent = SystemBarStyle(color = Color.TRANSPARENT)

        /**
         * A light system bar style.
         *
         * Uses a white background & dark content color.
         */
        @JvmStatic
        val Light = SystemBarStyle(color = Color.WHITE, darkContent = true)

        /**
         * A light scrim system bar style.
         *
         * Uses a translucent white mask background & dark content color.
         */
        @JvmStatic
        val LightScrim = SystemBarStyle(color = 0x7FFFFFFF, darkContent = true)

        /**
         * A light transparent system bar style.
         *
         * Uses a dark content color & transparent background.
         */
        @JvmStatic
        val LightTransparent = SystemBarStyle(color = Color.TRANSPARENT, darkContent = true)

        /**
         * A dark system bar style.
         *
         * Uses a black background & light content color.
         */
        @JvmStatic
        val Dark = SystemBarStyle(color = Color.BLACK, darkContent = false)

        /**
         * A dark scrim system bar style.
         *
         * Uses a translucent black mask background & light content color.
         */
        @JvmStatic
        val DarkScrim = SystemBarStyle(color = 0x7F000000, darkContent = false)

        /**
         * A dark transparent system bar style.
         *
         * Uses a light content color & transparent background.
         */
        @JvmStatic
        val DarkTransparent = SystemBarStyle(color = Color.TRANSPARENT, darkContent = false)

        /**
         * Gets the lightness and darkness from the given [detectContent] to detect
         * the content color, using [color] as the background color.
         *
         * If the [color] is unspecified, the background color will be like the [Auto] style.
         * @param detectContent the tint color.
         * @param color the background color, default is unspecified.
         * @return [SystemBarStyle]
         */
        @JvmStatic
        @JvmOverloads
        fun auto(@ColorInt detectContent: Int, @ColorInt color: Int? = null) = SystemBarStyle(color, detectContent.isLightColor)
    }
}