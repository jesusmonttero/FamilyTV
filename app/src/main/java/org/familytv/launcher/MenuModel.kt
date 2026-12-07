package org.familytv.launcher

data class Service(val id: String, val title: String, val subtitle: String, val symbol: String, val bg: String, val fg: String = "#FFFFFF", val sub: String = "#FFFFFF", val packages: List<String> = emptyList())
object MenuModel {
    const val MAX = 6
    val catalog = listOf(
        Service("orange", "Orange TV", "Ver la televisión", "TV", "#A84308"),
        Service("netflix", "Netflix", "Películas y series", "N", "#FFFFFF", "#E50914", "#353535", listOf("com.netflix.ninja")),
        Service("tdt", "Canales TDT", "Televisión en abierto", "TDT", "#194C79"),
        Service("youtube", "YouTube", "Vídeos y música", "▶", "#B91C1C", packages = listOf("com.google.android.youtube.tv")),
        Service("prime", "Prime Video", "Películas y series", "▶", "#075984", packages = listOf("com.amazon.amazonvideo.livingroom")),
        Service("max", "HBO Max", "Películas y series", "▶", "#50318A", packages = listOf("com.wbd.stream", "com.hbo.hbonow")),
        Service("disney", "Disney+", "Películas y series", "▶", "#183A71", packages = listOf("com.disney.disneyplus"))
    )
    val defaults = listOf("orange", "netflix", "tdt", "youtube")
    fun normalize(ids: List<String>): List<String> = ids.filter { id -> catalog.any { it.id == id } }.distinct().take(MAX).ifEmpty { defaults }
    fun initial(ids: List<String>): String = if ("orange" in ids) "orange" else normalize(ids).first()
    fun rows(ids: List<String>): List<List<String>> { val clean = normalize(ids); return clean.chunked(if (clean.size <= 3) clean.size else if (clean.size == 4) 2 else 3) }
}
