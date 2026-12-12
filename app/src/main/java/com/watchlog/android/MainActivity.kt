package com.watchlog.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.watchlog.android.data.local.AnimeEntryEntity
import com.watchlog.android.data.local.WatchlogDatabase
import com.watchlog.android.ui.components.CollapsingHeroHeader
import com.watchlog.android.ui.theme.ObsidianBg
import com.watchlog.android.ui.theme.ObsidianSurface
import com.watchlog.android.ui.theme.WatchlogTheme
import com.watchlog.android.ui.theme.scoreTierColor

enum class TopTab(val label: String) {
    Watchlog("Watchlog"),
    Chronicle("Chronicle"),
    Showcase("Showcase")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = WatchlogDatabase.get(this)

        setContent {
            var currentTab by remember { mutableStateOf(TopTab.Watchlog) }
            val entries by db.dao().observeAll().collectAsState(initial = emptyList())

            WatchlogTheme {
                Scaffold(
                    containerColor = ObsidianBg,
                    bottomBar = {
                        NavigationBar(containerColor = ObsidianSurface) {
                            NavigationBarItem(
                                selected = currentTab == TopTab.Watchlog,
                                onClick = { currentTab = TopTab.Watchlog },
                                icon = { Icon(Icons.Rounded.Movie, contentDescription = null) },
                                label = { Text("Watchlog") }
                            )
                            NavigationBarItem(
                                selected = currentTab == TopTab.Chronicle,
                                onClick = { currentTab = TopTab.Chronicle },
                                icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                                label = { Text("Chronicle") }
                            )
                            NavigationBarItem(
                                selected = currentTab == TopTab.Showcase,
                                onClick = { currentTab = TopTab.Showcase },
                                icon = { Icon(Icons.Rounded.EmojiEvents, contentDescription = null) },
                                label = { Text("Showcase") }
                            )
                        }
                    }
                ) { innerPadding ->
                    WatchlogMainContent(
                        tab = currentTab,
                        entries = entries,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun WatchlogMainContent(
    tab: TopTab,
    entries: List<AnimeEntryEntity>,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (tab == TopTab.Watchlog) {
            val rated = entries.filter { it.score > 0 }
            val mean10 = if (rated.isNotEmpty()) rated.map { it.score / 10.0 }.average() else 0.0
            CollapsingHeroHeader(
                username = "MahsinTaj",
                providerLabel = "ANILIST",
                bannerUrl = entries.firstOrNull()?.bannerUrl,
                totalEntries = entries.size,
                completedCount = entries.count { it.status == "COMPLETED" },
                meanScore10 = mean10,
                onPickTonight = {}
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(entries, key = { it.uid }) { entry ->
                    Card(colors = CardDefaults.cardColors(containerColor = ObsidianSurface)) {
                        AsyncImage(
                            model = entry.coverUrl,
                            contentDescription = entry.titleEnglish ?: entry.titleRomaji,
                            modifier = Modifier.fillMaxWidth().aspectRatio(2f / 3f)
                        )
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                text = entry.titleEnglish ?: entry.titleRomaji,
                                maxLines = 2,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            if (entry.score > 0) {
                                Text(
                                    text = "★ ${String.format("%.1f", entry.score / 10.0)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = scoreTierColor(entry.score)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                Text(
                    text = "${tab.label} · Powered by Watchlog Room Engine (${entries.size} cached titles)",
                    color = Color.White
                )
            }
        }
    }
}
