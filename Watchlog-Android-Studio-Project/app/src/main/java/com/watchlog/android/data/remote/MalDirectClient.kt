package com.watchlog.android.data.remote

import android.util.Xml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.StringReader
import java.net.URLEncoder

class MalDirectClient(private val http: OkHttpClient = OkHttpClient()) {

    suspend fun fetchPublicLoadJson(username: String): JSONArray = withContext(Dispatchers.IO) {
        val encoded = URLEncoder.encode(username.trim(), "UTF-8")
        val combined = JSONArray()
        var offset = 0
        while (offset < 15000) {
            val url = "https://myanimelist.net/animelist/$encoded/load.json?offset=$offset&status=7"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "WatchlogAndroid/1.0")
                .build()
            val chunkText = http.newCall(req).execute().use { res ->
                if (!res.isSuccessful) error("MAL HTTP ${res.code}")
                res.body?.string().orEmpty()
            }
            val arr = JSONArray(chunkText)
            for (i in 0 until arr.length()) combined.put(arr.get(i))
            if (arr.length() < 300) break
            offset += 300
        }
        combined
    }

    suspend fun fetchJikanAnimeStats(malId: Int): JSONObject? = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url("https://api.jikan.moe/v4/anime/$malId")
            .build()
        http.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return@withContext null
            JSONObject(res.body?.string().orEmpty()).optJSONObject("data")
        }
    }

    fun parseMalXml(xmlText: String): List<Map<String, String>> {
        val parser = Xml.newPullParser().apply { setInput(StringReader(xmlText)) }
        val results = mutableListOf<Map<String, String>>()
        var current: MutableMap<String, String>? = null
        var tag = ""
        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> {
                    tag = parser.name
                    if (tag == "anime") current = mutableMapOf()
                }
                XmlPullParser.TEXT -> {
                    if (current != null && tag.isNotEmpty()) {
                        current[tag] = (current[tag] ?: "") + parser.text
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "anime" && current != null) {
                        results.add(current)
                        current = null
                    }
                    tag = ""
                }
            }
            parser.next()
        }
        return results
    }
}
