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

package com.akslabs.circletosearch.utils

import android.content.Context
import android.content.SharedPreferences
import com.akslabs.circletosearch.data.SearchEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.channels.awaitClose

enum class VisualSearchMode {
    INSTANT,
    ASK,
    OFFLINE,
}

class UIPreferences(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("ui_prefs", Context.MODE_PRIVATE)
    
    companion object {
        private const val KEY_DESKTOP_MODE = "is_desktop_mode"
        private const val KEY_DARK_MODE = "is_dark_mode"
        private const val KEY_SHOW_GRADIENT_BORDER = "show_gradient_border"
        private const val KEY_SHOW_FRIENDLY_MESSAGES = "show_friendly_messages"
        private const val KEY_SEARCH_ENGINE_ORDER = "search_engine_order"
        private const val KEY_USE_GOOGLE_LENS_ONLY = "use_google_lens_only"
        private const val KEY_VISUAL_SEARCH_MODE = "visual_search_mode"
        private const val KEY_TAB_PRELOADING = "tab_preloading_enabled"
        private const val KEY_ENABLED_TEXT_ENGINES = "enabled_text_engines"
        private const val KEY_CUSTOM_TEXT_ENGINE_ENABLED = "custom_text_engine_enabled"
        private const val KEY_CUSTOM_TEXT_ENGINE_NAME = "custom_text_engine_name"
        private const val KEY_CUSTOM_TEXT_ENGINE_URL = "custom_text_engine_url"
        private const val KEY_AI_PROMPT_PREFIX = "ai_prompt_"
        const val DEFAULT_AI_PROMPT = "What is in this image?"
    }

    fun observeUseGoogleLensOnly(): Flow<Boolean> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { prefs, key ->
            if (key == KEY_USE_GOOGLE_LENS_ONLY) {
                trySend(prefs.getBoolean(KEY_USE_GOOGLE_LENS_ONLY, false))
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        // Keep a strong reference to the listener as long as the flow is active
        trySend(isUseGoogleLensOnly())
        awaitClose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    fun isUseGoogleLensOnly(): Boolean {
        return prefs.getBoolean(KEY_USE_GOOGLE_LENS_ONLY, false)
    }

    fun setUseGoogleLensOnly(isEnabled: Boolean) {
        prefs.edit().putBoolean(KEY_USE_GOOGLE_LENS_ONLY, isEnabled).commit()
    }
    
    fun isDesktopMode(): Boolean {
        return prefs.getBoolean(KEY_DESKTOP_MODE, false)
    }
    
    fun setDesktopMode(isEnabled: Boolean) {
        prefs.edit().putBoolean(KEY_DESKTOP_MODE, isEnabled).apply()
    }
    
    fun isDarkMode(): Boolean {
        return prefs.getBoolean(KEY_DARK_MODE, true)
    }
    
    fun setDarkMode(isEnabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, isEnabled).apply()
    }
    
    fun isShowGradientBorder(): Boolean {
        return prefs.getBoolean(KEY_SHOW_GRADIENT_BORDER, true)
    }
    
    fun setShowGradientBorder(isEnabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_GRADIENT_BORDER, isEnabled).apply()
    }

    fun isShowFriendlyMessages(): Boolean {
        return prefs.getBoolean(KEY_SHOW_FRIENDLY_MESSAGES, false)
    }

    fun setShowFriendlyMessages(isEnabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_FRIENDLY_MESSAGES, isEnabled).apply()
    }

    fun getSearchEngineOrder(): String? {
        return prefs.getString(KEY_SEARCH_ENGINE_ORDER, null)
    }

    fun setSearchEngineOrder(order: String) {
        prefs.edit().putString(KEY_SEARCH_ENGINE_ORDER, order).apply()
    }

    fun getVisualSearchMode(): VisualSearchMode {
        val raw = prefs.getString(KEY_VISUAL_SEARCH_MODE, VisualSearchMode.INSTANT.name)
        return runCatching { VisualSearchMode.valueOf(raw ?: VisualSearchMode.INSTANT.name) }
            .getOrDefault(VisualSearchMode.INSTANT)
    }

    fun setVisualSearchMode(mode: VisualSearchMode) {
        prefs.edit().putString(KEY_VISUAL_SEARCH_MODE, mode.name).commit()
    }

    fun observeVisualSearchMode(): Flow<VisualSearchMode> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key == KEY_VISUAL_SEARCH_MODE) {
                trySend(getVisualSearchMode())
            }
        }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        trySend(getVisualSearchMode())
        awaitClose {
            prefs.unregisterOnSharedPreferenceChangeListener(listener)
        }
    }

    fun isTabPreloadingEnabled(): Boolean {
        return prefs.getBoolean(KEY_TAB_PRELOADING, true)
    }

    fun setTabPreloadingEnabled(isEnabled: Boolean) {
        prefs.edit().putBoolean(KEY_TAB_PRELOADING, isEnabled).apply()
    }

    fun getEnabledTextEngineIds(): Set<String> {
        return prefs.getStringSet(KEY_ENABLED_TEXT_ENGINES, SearchEngine.defaultEnabledTextIds.toSet())
            .orEmpty()
            .toSet()
    }

    fun setEnabledTextEngineIds(ids: Set<String>) {
        prefs.edit().putStringSet(KEY_ENABLED_TEXT_ENGINES, ids).apply()
    }

    fun isCustomTextEngineEnabled(): Boolean = prefs.getBoolean(KEY_CUSTOM_TEXT_ENGINE_ENABLED, false)

    fun setCustomTextEngineEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_CUSTOM_TEXT_ENGINE_ENABLED, enabled).apply()
    }

    fun getCustomTextEngineName(): String = prefs.getString(KEY_CUSTOM_TEXT_ENGINE_NAME, "") ?: ""

    fun setCustomTextEngineName(name: String) {
        prefs.edit().putString(KEY_CUSTOM_TEXT_ENGINE_NAME, name).apply()
    }

    fun getCustomTextEngineUrl(): String = prefs.getString(KEY_CUSTOM_TEXT_ENGINE_URL, "") ?: ""

    fun setCustomTextEngineUrl(url: String) {
        prefs.edit().putString(KEY_CUSTOM_TEXT_ENGINE_URL, url).apply()
    }

    fun getAiPrompt(engine: SearchEngine): String {
        val saved = prefs.getString("$KEY_AI_PROMPT_PREFIX${engine.id}", null)
        return if (saved.isNullOrBlank()) DEFAULT_AI_PROMPT else saved
    }

    fun setAiPrompt(engine: SearchEngine, prompt: String) {
        prefs.edit().putString("$KEY_AI_PROMPT_PREFIX${engine.id}", prompt).apply()
    }
}
