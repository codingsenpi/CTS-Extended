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

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.akslabs.circletosearch.R
import java.net.URLEncoder

sealed class SearchEngine(
    @StringRes val displayNameRes: Int,
    @DrawableRes val iconRes: Int? = null,
    val supportsImageSearch: Boolean = false,
    val supportsTextSearch: Boolean = true,
) {
    // Visual / Reverse Image Search engines (also support text except TinEye)
    object Google : SearchEngine(R.string.engine_google, R.drawable.ic_engine_google, supportsImageSearch = true, supportsTextSearch = true)
    object Bing : SearchEngine(R.string.engine_bing, R.drawable.ic_engine_bing, supportsImageSearch = true, supportsTextSearch = true)
    object Yandex : SearchEngine(R.string.engine_yandex, R.drawable.ic_engine_yandex, supportsImageSearch = true, supportsTextSearch = true)
    object TinEye : SearchEngine(R.string.engine_tineye, R.drawable.ic_engine_tineye, supportsImageSearch = true, supportsTextSearch = false)

    // AI Image + Text Chat engines
    object DuckAI : SearchEngine(R.string.engine_duckai, R.drawable.ic_engine_duckai, supportsImageSearch = true, supportsTextSearch = true)
    object BraveLeo : SearchEngine(R.string.engine_braveleo, R.drawable.ic_engine_brave, supportsImageSearch = true, supportsTextSearch = true)

    // Text Search engines
    object DuckDuckGo : SearchEngine(R.string.engine_duckduckgo, R.drawable.ic_engine_ddg)
    object Brave : SearchEngine(R.string.engine_brave, R.drawable.ic_engine_brave)
    object Ecosia : SearchEngine(R.string.engine_ecosia)
    object Qwant : SearchEngine(R.string.engine_qwant)
    object Startpage : SearchEngine(R.string.engine_startpage, R.drawable.ic_engine_startpage)
    object Mojeek : SearchEngine(R.string.engine_mojeek, R.drawable.ic_engine_mojeek)
    object Perplexity : SearchEngine(R.string.engine_perplexity)
    object Wikipedia : SearchEngine(R.string.engine_wikipedia)
    object Kagi : SearchEngine(R.string.engine_kagi)
    object BraveAI : SearchEngine(R.string.engine_braveai, R.drawable.ic_engine_brave)
    object Custom : SearchEngine(R.string.engine_custom)

    companion object {
        fun values(): List<SearchEngine> = listOf(Google, Bing, Yandex, TinEye, DuckAI, BraveLeo)

        fun imageEngines(): List<SearchEngine> = values()

        fun textEngines(): List<SearchEngine> = listOf(
            Google,
            Bing,
            DuckDuckGo,
            Brave,
            Ecosia,
            Perplexity,
            Yandex,
            Qwant,
            Startpage,
            Mojeek,
            Wikipedia,
            Kagi,
            DuckAI,
            BraveAI,
        )

        val defaultEnabledTextIds: List<String> = listOf(
            "Google",
            "Bing",
            "DuckDuckGo",
            "Brave",
            "Ecosia",
            "Perplexity",
        )
    }

    fun getDisplayName(context: Context, customName: String? = null): String =
        if (this is Custom && !customName.isNullOrBlank()) customName else context.getString(displayNameRes)

    val name: String get() = when (this) {
        is Google -> "Google"
        is Bing -> "Bing"
        is Yandex -> "Yandex"
        is TinEye -> "TinEye"
        is DuckAI -> "Duck.ai"
        is BraveLeo -> "Brave Leo"
        is DuckDuckGo -> "DuckDuckGo"
        is Brave -> "Brave Search"
        is Ecosia -> "Ecosia"
        is Qwant -> "Qwant"
        is Startpage -> "Startpage"
        is Mojeek -> "Mojeek"
        is Perplexity -> "Perplexity"
        is Wikipedia -> "Wikipedia"
        is Kagi -> "Kagi"
        is BraveAI -> "Brave AI"
        is Custom -> "Custom"
    }

    /** Stable preference ID for text search engine toggles. */
    val id: String get() = when (this) {
        is Google -> "Google"
        is Bing -> "Bing"
        is Yandex -> "Yandex"
        is TinEye -> "TinEye"
        is DuckAI -> "DuckAI"
        is BraveLeo -> "BraveLeo"
        is DuckDuckGo -> "DuckDuckGo"
        is Brave -> "Brave"
        is Ecosia -> "Ecosia"
        is Qwant -> "Qwant"
        is Startpage -> "Startpage"
        is Mojeek -> "Mojeek"
        is Perplexity -> "Perplexity"
        is Wikipedia -> "Wikipedia"
        is Kagi -> "Kagi"
        is BraveAI -> "BraveAI"
        is Custom -> "Custom"
    }

    val aiChatUrl: String?
        get() = when (this) {
            is DuckAI -> "https://duck.ai/"
            is BraveLeo -> "https://search.brave.com/ask"
            else -> null
        }

    fun textSearchUrl(query: String, isDarkMode: Boolean, customTemplate: String? = null): String {
        val encoded = try {
            URLEncoder.encode(query, "UTF-8")
        } catch (_: Exception) {
            android.net.Uri.encode(query)
        }
        return when (this) {
            is Google -> if (isDarkMode) "https://www.google.com/search?q=$encoded&cs=1" else "https://www.google.com/search?q=$encoded"
            is Bing -> "https://www.bing.com/search?q=$encoded"
            is Yandex -> "https://yandex.com/search/?text=$encoded"
            is DuckDuckGo -> "https://duckduckgo.com/?q=$encoded"
            is Brave -> "https://search.brave.com/search?q=$encoded"
            is Ecosia -> "https://www.ecosia.org/search?q=$encoded"
            is Qwant -> "https://www.qwant.com/?q=$encoded"
            is Startpage -> "https://www.startpage.com/sp/search?query=$encoded"
            is Mojeek -> "https://www.mojeek.com/search?q=$encoded"
            is Perplexity -> "https://www.perplexity.ai/search?q=$encoded"
            is Wikipedia -> "https://en.wikipedia.org/w/index.php?search=$encoded"
            is Kagi -> "https://kagi.com/search?q=$encoded"
            is DuckAI -> "https://duck.ai/?q=$encoded"
            is BraveAI, is BraveLeo -> "https://search.brave.com/ai?q=$encoded"
            is Custom -> {
                val raw = customTemplate?.trim().orEmpty()
                val tpl = if (raw.isNotEmpty() && !raw.startsWith("http://", ignoreCase = true) && !raw.startsWith("https://", ignoreCase = true)) {
                    "https://$raw"
                } else {
                    raw
                }
                when {
                    tpl.contains("%s") -> tpl.replace("%s", encoded)
                    tpl.contains("{query}") -> tpl.replace("{query}", encoded)
                    tpl.isNotEmpty() -> "$tpl$encoded"
                    else -> "https://www.google.com/search?q=$encoded"
                }
            }
            is TinEye -> "https://www.google.com/search?q=$encoded"
        }
    }
}

val SearchEngine.isDirectUpload: Boolean
    get() = aiChatUrl != null || supportsImageSearch
