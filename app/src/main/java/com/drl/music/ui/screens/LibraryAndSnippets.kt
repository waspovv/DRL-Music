package com.drl.music.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.drl.music.audio.LocalTrack
import com.drl.music.data.*
import com.drl.music.ui.components.*
import com.drl.music.ui.theme.*

@Composable
fun LibraryScreen(
    tracks: List<LocalTrack>,
    currentTrack: LocalTrack?,
    storage: DrlStorage,
    onSelectTrack: (LocalTrack) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var playlists by remember { mutableStateOf(storage.getPlaylists()) }
    var showDialog by remember { mutableStateOf(false) }
    var newPlName by remember { mutableStateOf("") }
    val filtered = remember(tracks, query) {
        if (query.isBlank()) tracks else tracks.filter { it.title.contains(query, true) || it.artist.contains(query, true) }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = ObsidianSurface,
            title = { Text("Новый плейлист", color = LiquidGold) },
            text = { OutlinedTextField(value = newPlName, onValueChange = { newPlName = it }, placeholder = { Text("Название...") }) },
            confirmButton = {
                Button(onClick = {
                    if (newPlName.isNotBlank()) {
                        storage.createPlaylist(newPlName, tracks.take(5).map { it.id })
                        playlists = storage.getPlaylists(); newPlName = ""; showDialog = false
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = LiquidGold, contentColor = ObsidianBlack)) { Text("Создать") }
            }
        )
    }
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
            item {
                AssistChip(onClick = { showDialog = true }, label = { Text("+ Плейлист", color = LiquidGold) })
            }
            items(playlists) { pl ->
                AssistChip(onClick = { }, label = { Text("${pl.name} (${pl.trackIds.size})", color = PlatinumWhite) })
            }
        }
        OutlinedTextField(
            value = query, onValueChange = { query = it },
            placeholder = { Text("Найти в телефоне (${tracks.size})...", color = MutedSilver) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = LiquidGold) },
            singleLine = true, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
        )
        LazyColumn(contentPadding = PaddingValues(bottom = 140.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { track ->
                val isCurrent = currentTrack?.id == track.id
                GlassCard(modifier = Modifier.fillMaxWidth().springClickable { onSelectTrack(track) }, hasGoldAccent = isCurrent) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(model = track.albumArtUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(ObsidianSurface))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(track.title, color = if (isCurrent) LiquidGold else PlatinumWhite, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, color = MutedSilver, fontSize = 12.sp, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SnippetsScreen(storage: DrlStorage, onPlayUri: (String, Uri) -> Unit) {
    var snippets by remember { mutableStateOf(storage.getSnippets()) }
    var title by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            val author = storage.getUser()?.username ?: "Аноним DRL"
            storage.publishSnippet(title.ifBlank { "Новый сниппет" }, author, uri)
            snippets = storage.getSnippets(); title = ""
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        GlassCard(Modifier.fillMaxWidth().padding(vertical = 6.dp), hasGoldAccent = true) {
            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = title, onValueChange = { title = it }, placeholder = { Text("Название трека...") }, modifier = Modifier.weight(1f), singleLine = true)
                Spacer(Modifier.width(8.dp))
                Button(onClick = { picker.launch("audio/*") }, colors = ButtonDefaults.buttonColors(containerColor = LiquidGold, contentColor = ObsidianBlack)) {
                    Icon(Icons.Rounded.Upload, null)
                }
            }
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 140.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(snippets) { s ->
                GlassCard(Modifier.fillMaxWidth().springClickable { onPlayUri(s.title, Uri.parse(s.audioUri)) }) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(listOf(LiquidGold, DeepAmber))), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = ObsidianBlack)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column { Text(s.title, color = PlatinumWhite, fontWeight = FontWeight.Bold); Text("Автор: ${s.author}", color = ChampagneGold, fontSize = 12.sp) }
                    }
                }
            }
        }
    }
}
