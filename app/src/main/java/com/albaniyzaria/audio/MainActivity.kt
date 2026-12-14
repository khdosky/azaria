package com.albaniyzaria.audio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import com.albaniyzaria.audio.data.CatalogueRepository
import com.albaniyzaria.audio.model.AudioCatalogue
import com.albaniyzaria.audio.model.AudioTrack
import com.albaniyzaria.audio.playback.PlayerController
import com.albaniyzaria.audio.ui.theme.*

class MainActivity : ComponentActivity() {
    private lateinit var playerController: PlayerController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        playerController = PlayerController(this)
        val catalogue = CatalogueRepository(this).load()

        setContent {
            AlbaniyTheme {
                AlbaniyApp(
                    catalogue = catalogue,
                    onPlay = { playerController.play(it) },
                    onToggle = { playerController.toggle() }
                )
            }
        }
    }

    override fun onDestroy() {
        if (::playerController.isInitialized) playerController.release()
        super.onDestroy()
    }
}

@Composable
private fun AlbaniyApp(
    catalogue: AudioCatalogue,
    onPlay: (AudioTrack) -> Unit,
    onToggle: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("Home") }
    var searchText by remember { mutableStateOf("") }
    var selectedCollection by remember { mutableStateOf<String?>(null) }
    val allTracks = catalogue.collections.flatMap { it.tracks }
    val filteredTracks = allTracks.filter {
        it.title.contains(searchText, ignoreCase = true)
    }

    Scaffold(
        containerColor = Ivory,
        bottomBar = {
            NavigationBar(containerColor = Charcoal) {
                listOf(
                    "Home" to Icons.Default.Home,
                    "Library" to Icons.Default.GridView,
                    "Search" to Icons.Default.Search,
                    "Settings" to Icons.Default.Settings
                ).forEach { (label, icon) ->
                    NavigationBarItem(
                        selected = selectedTab == label,
                        onClick = { selectedTab = label; selectedCollection = null },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Champagne,
                            selectedTextColor = Champagne,
                            unselectedIconColor = Silver,
                            unselectedTextColor = Silver,
                            indicatorColor = Charcoal
                        )
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            Header(catalogue.appName, catalogue.subtitle)

            when (selectedTab) {
                "Home" -> HomeScreen(
                    catalogue = catalogue,
                    onCollection = { selectedCollection = it },
                    onPlay = onPlay,
                    onToggle = onToggle
                )
                "Library" -> LibraryScreen(
                    catalogue = catalogue,
                    onCollection = { selectedCollection = it }
                )
                "Search" -> SearchScreen(
                    searchText = searchText,
                    onSearch = { searchText = it },
                    tracks = filteredTracks,
                    onPlay = onPlay
                )
                else -> SettingsScreen()
            }

            selectedCollection?.let { id ->
                val collection = catalogue.collections.firstOrNull { it.id == id }
                if (collection != null) {
                    CollectionDialog(
                        title = collection.title,
                        tracks = collection.tracks,
                        onDismiss = { selectedCollection = null },
                        onPlay = onPlay
                    )
                }
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(BrushGold)
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold, color = Charcoal)
        Text(subtitle, style = MaterialTheme.typography.titleSmall, color = AntiqueGold)
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), color = Silver)
            Text("  ✧  ", color = AntiqueGold)
            HorizontalDivider(Modifier.weight(1f), color = Silver)
        }
    }
}

private val BrushGold = androidx.compose.ui.graphics.Brush.verticalGradient(
    listOf(Color(0xFFFFFDF8), Color(0xFFE8D4AE))
)

@Composable
private fun HomeScreen(
    catalogue: AudioCatalogue,
    onCollection: (String) -> Unit,
    onPlay: (AudioTrack) -> Unit,
    onToggle: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF292824)),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text("THE SCHOLARLY AUDIO ARCHIVE",
                        color = Champagne, style = MaterialTheme.typography.labelMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Listen. Learn. Benefit.",
                        color = Color.White, style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(6.dp))
                    Text("Explore recorded lessons and lectures of ${catalogue.reciter}.",
                        color = Silver)
                }
            }
        }
        item { SectionTitle("Explore the library") }
        items(catalogue.collections) { collection ->
            CollectionCard(
                title = collection.title,
                description = collection.description.ifBlank { collection.category },
                count = collection.tracks.size,
                onClick = { onCollection(collection.id) }
            )
        }
        item {
            Text("Select a recording to begin listening.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun LibraryScreen(
    catalogue: AudioCatalogue,
    onCollection: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SectionTitle("Audio collections") }
        items(catalogue.collections) { collection ->
            CollectionCard(
                title = collection.title,
                description = collection.description.ifBlank { collection.category },
                count = collection.tracks.size,
                onClick = { onCollection(collection.id) }
            )
        }
    }
}

@Composable
private fun SearchScreen(
    searchText: String,
    onSearch: (String) -> Unit,
    tracks: List<AudioTrack>,
    onPlay: (AudioTrack) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = searchText,
            onValueChange = onSearch,
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = { Icon(Icons.Default.Search, null) },
            placeholder = { Text("Search lectures and recordings") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(tracks) { track -> TrackRow(track, onPlay) }
        }
    }
}

@Composable
private fun CollectionCard(
    title: String,
    description: String,
    count: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xFFF4E8D2),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MenuBook, null, tint = AntiqueGold)
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
                Text("$count recordings", color = AntiqueGold,
                    style = MaterialTheme.typography.labelSmall)
            }
            Icon(Icons.Default.ChevronRight, null, tint = AntiqueGold)
        }
    }
}

@Composable
private fun TrackRow(track: AudioTrack, onPlay: (AudioTrack) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onPlay(track) },
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.PlayCircleFilled, null, tint = AntiqueGold,
                modifier = Modifier.size(34.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(track.title, fontWeight = FontWeight.Medium)
                Text(track.reciter, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Default.MoreVert, null, tint = Silver)
        }
    }
}

@Composable
private fun CollectionDialog(
    title: String,
    tracks: List<AudioTrack>,
    onDismiss: () -> Unit,
    onPlay: (AudioTrack) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                tracks.forEach { track ->
                    TrackRow(track) {
                        onPlay(it)
                        onDismiss()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = AntiqueGold) }
        },
        containerColor = Ivory
    )
}

@Composable
private fun SettingsScreen() {
    Column(
        Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SectionTitle("Application settings")
        SettingRow("Playback settings", "Playback speed and audio behaviour", Icons.Default.Tune)
        SettingRow("Notifications", "Updates when new recordings are added", Icons.Default.Notifications)
        SettingRow("Data usage", "Streaming uses an internet connection", Icons.Default.DataUsage)
        SettingRow("About the archive", "Application information and credits", Icons.Default.Info)
        SettingRow("Privacy policy", "How application data is handled", Icons.Default.Security)
        Text("Albaniy Zaria • The Scholarly Audio Archive",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = AntiqueGold)
        Spacer(Modifier.width(14.dp))
        Column {
            Text(title, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold, color = Charcoal)
}
