package com.watchlog.android.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class AniListClient(private val http: OkHttpClient = OkHttpClient()) {

    companion object {
        private const val ENDPOINT = "https://graphql.anilist.co"
        private val JSON_TYPE = "application/json; charset=utf-8".toMediaType()
    }

    suspend fun fetchUserCollection(username: String): JSONObject = withContext(Dispatchers.IO) {
        val query = """
            query (${'$'}userName: String) {
              MediaListCollection(userName: ${'$'}userName, type: ANIME) {
                user {
                  mediaListOptions { scoreFormat }
                  avatar { large }
                  bannerImage
                }
                lists {
                  entries {
                    status
                    score(format: POINT_100)
                    progress
                    notes
                    updatedAt
                    startedAt { year month day }
                    completedAt { year month day }
                    media {
                      id idMal siteUrl format averageScore season seasonYear duration source genres popularity favourites
                      description(asHtml: false)
                      title { english romaji native }
                      coverImage { large extraLarge }
                      bannerImage episodes
                      studios(isMain: true) { nodes { name } }
                      relations { edges { relationType node { id type format title { english romaji } } } }
                    }
                  }
                }
              }
            }
        """.trimIndent()
        val payload = JSONObject()
            .put("query", query)
            .put("variables", JSONObject().put("userName", username))
            .toString()
        val req = Request.Builder()
            .url(ENDPOINT)
            .post(payload.toRequestBody(JSON_TYPE))
            .build()
        http.newCall(req).execute().use { res ->
            if (!res.isSuccessful) error("AniList HTTP ${res.code}")
            JSONObject(res.body?.string().orEmpty())
        }
    }
}
