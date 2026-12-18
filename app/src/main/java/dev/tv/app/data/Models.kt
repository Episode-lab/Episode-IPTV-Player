// This source code is subject to the terms of the Mozilla Public License 2.0 at https://mozilla.org/MPL/2.0/
// © 2026 Episode Lab
package dev.tv.app.data

data class Channel(
    /** Устойчивый ключ: не зависит от ссылки, поэтому избранное переживает смену ключа у провайдера. */
    val id: String,
    val num: Int,
    val name: String,
    val url: String,
    val group: String,
    val logo: String? = null,
    val tvgId: String? = null,
    val tvgName: String? = null,
    /** Глубина архива в днях, 0 — архива нет. */
    val archiveDays: Int = 0,
    val catchup: String? = null,
    val catchupSource: String? = null,
    val userAgent: String? = null,
    val referrer: String? = null,
)

class Playlist(val channels: List<Channel>, val epgUrls: List<String>)

/** Передача. Время — секунды Unix. */
data class Prog(val start: Long, val stop: Long, val title: String, val desc: String? = null)

enum class SourceType { FILE, LINK, PHONE }

data class Source(
    val id: String,
    val name: String,
    val type: SourceType,
    /** Ссылка, как её ввёл пользователь (может быть сокращённой); пусто для файлов. */
    val url: String = "",
    val updatedAt: Long = 0,
    val count: Int = 0,
)
