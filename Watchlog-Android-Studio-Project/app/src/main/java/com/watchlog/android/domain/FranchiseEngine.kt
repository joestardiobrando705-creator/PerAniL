package com.watchlog.android.domain

import com.watchlog.android.data.local.AnimeEntryEntity
import org.json.JSONArray

data class FranchiseCluster(
    val id: String,
    val title: String,
    val entries: List<AnimeEntryEntity>,
    val myAvg10: Double?,
    val aniAvg10: Double?
)

object FranchiseEngine {
    private val ALLOWED_RELATIONS = setOf(
        "SEQUEL", "PREQUEL", "PARENT", "PARENT_STORY",
        "SIDE_STORY", "ALTERNATIVE", "SPIN_OFF", "COMPILATION", "CONTAINS"
    )

    fun buildClusters(entries: List<AnimeEntryEntity>): List<FranchiseCluster> {
        val eligible = entries.filter { it.status != "PLANNING" && it.format != "MUSIC" }
        val byId = eligible.associateBy { it.mediaId }
        val adj = eligible.associate { it.mediaId to mutableSetOf<Int>() }

        for (e in eligible) {
            val arr = runCatching { JSONArray(e.relationsJson) }.getOrNull() ?: continue
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val rel = obj.optString("relationType")
                val targetId = obj.optInt("targetId", -1)
                if (rel in ALLOWED_RELATIONS && targetId in byId) {
                    adj[e.mediaId]?.add(targetId)
                    adj[targetId]?.add(e.mediaId)
                }
            }
        }

        val visited = mutableSetOf<Int>()
        val groups = mutableListOf<FranchiseCluster>()
        for (start in byId.keys) {
            if (!visited.add(start)) continue
            val stack = ArrayDeque(listOf(start))
            val members = mutableListOf<AnimeEntryEntity>()
            while (stack.isNotEmpty()) {
                val cur = stack.removeLast()
                byId[cur]?.let { members.add(it) }
                for (nxt in adj[cur].orEmpty()) {
                    if (visited.add(nxt)) stack.addLast(nxt)
                }
            }
            val sorted = members.sortedBy { it.seasonYear ?: 9999 }
            val rated = sorted.filter { it.score > 0 }
            val myAvg = if (rated.size == sorted.count { it.status == "COMPLETED" || it.score > 0 } && rated.isNotEmpty()) {
                rated.map { it.score / 10.0 }.average()
            } else null
            val aniAvg = sorted.mapNotNull { it.averageScore?.takeIf { s -> s > 0 }?.div(10.0) }.takeIf { it.isNotEmpty() }?.average()
            val lead = sorted.firstOrNull()
            groups.add(
                FranchiseCluster(
                    id = (sorted.minOfOrNull { it.mediaId } ?: start).toString(),
                    title = lead?.titleEnglish ?: lead?.titleRomaji ?: "Untitled",
                    entries = sorted,
                    myAvg10 = myAvg,
                    aniAvg10 = aniAvg
                )
            )
        }
        return groups.sortedBy { it.title }
    }
}
