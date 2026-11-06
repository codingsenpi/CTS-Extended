/*
 *
 *  * Copyright (C) 2025 AKS-Labs (original author)
 *  *
 *  * This program is free software: you can redistribute it and/or modify
 *  * it under the terms of the GNU General Public License as published by
 *  * the Free Software Foundation, either version 3 of the License, or
 *  * (at your option) any later version.
 *  *
 *  * This program is distributed in the hope that it will be useful,
 *  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  * GNU General Public License for more details.
 *  *
 *  * You should have received a copy of the GNU General Public License
 *  * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.akslabs.circletosearch.data

import android.graphics.Bitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object BitmapRepository {
    private val _screenshotFlow = MutableStateFlow<Bitmap?>(null)
    val screenshotFlow: StateFlow<Bitmap?> = _screenshotFlow.asStateFlow()

    fun setScreenshot(bitmap: Bitmap?) {
        _screenshotFlow.value = bitmap
    }

    fun getScreenshot(): Bitmap? {
        return _screenshotFlow.value
    }

    fun clear() {
        _screenshotFlow.value = null
    }
}
