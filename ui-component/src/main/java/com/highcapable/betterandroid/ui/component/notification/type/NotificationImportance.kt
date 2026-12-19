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
 * This file is created by fankes on 2023/10/28.
 */
package com.highcapable.betterandroid.ui.component.notification.type

import androidx.core.app.NotificationManagerCompat

/**
 * Notification importance types.
 */
enum class NotificationImportance {
    /**
     * Shows the notification without a pop-up, sound or status bar icon.
     *
     * - Note: Some third-party ROMs will always display the icon in
     *   the status bar, such as MIUI, HyperOS.
     * @see NotificationManagerCompat.IMPORTANCE_MIN
     */
    MIN,

    /**
     * Shows the notification with a status bar icon but no pop-up or sound.
     *
     * - Note: Some third-party ROMs will not display the icon in
     *   the status bar, such as ColorOS, but some are always displayed,
     *   such as MIUI, HyperOS.
     * @see NotificationManagerCompat.IMPORTANCE_LOW
     */
    LOW,

    /**
     * Shows the notification with sound and a status bar icon but no pop-up.
     * @see NotificationManagerCompat.IMPORTANCE_DEFAULT
     */
    DEFAULT,

    /**
     * Shows the notification with a pop-up, sound and a status bar icon.
     * @see NotificationManagerCompat.IMPORTANCE_HIGH
     */
    HIGH
}