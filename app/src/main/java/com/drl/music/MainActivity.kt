package com.drl.music

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.drl.music.audio.*
import com.drl.music.data.DrlStorage
import com.drl.music.ui.components.*
import com.drl.music.ui.screens.*
import com.drl.music.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DRLMusicTheme { DRLMainScreen() } }
    }
}

enum class DrlTab(val title: String, val icon: ImageVector) {
    LIBRARY("Медиатека", Icons.Rounded.LibraryMusic),
    SNIPPETS("Сниппеты", Icons.Rounded.GraphicEq),
    SEARCH("Поиск", Icons.Rounded.Search),
    STUDIO("Звук & Профиль", Icons.Rounded.Tune)
}
@Composable
fun DRLMainScreen() {
    val context = LocalContext.current
    val engine = remember { DrlAudioEngine(context) }
    val storage = remember { DrlStorage(context) }
    DisposableEffect(Unit) { onDispose { engine.release() } }

    val audioPerm = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
    var hasPerm by remember { mutableStateOf(ContextCompat.checkSelfPermission(context, audioPerm) == PackageManager.PERMISSION_GRANTED) }
    var tracks by remember { mutableStateOf<List<LocalTrack>>(emptyList()) }
    var currentTrack by remember { mutableStateOf<LocalTrack?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var bassLevel by remember { mutableFloatStateOf(0f) }
    var gainDb by remember { mutableFloatStateOf(0f) }
    var currentTab by remember { mutableStateOf(DrlTab.LIBRARY) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPerm = granted
        if (granted) tracks = MusicScanner.scanDeviceAudio(context)
    }
    LaunchedEffect(hasPerm) {
        if (hasPerm) tracks = MusicScanner.scanDeviceAudio(context) else launcher.launch(audioPerm)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedSpaceBackground()
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Column(modifier = Modifier.background(Color(0xDD08080C))) {
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), cornerRadius = 18.dp, hasGoldAccent = true) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(40.dp).clip(CircleShape).background(Brush.linearGradient(listOf(LiquidGold, DeepAmber))), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.MusicNote, null, tint = ObsidianBlack)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(currentTrack?.title ?: "Выберите трек", color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(currentTrack?.artist ?: "DRL Cosmic Audio", color = ChampagneGold, fontSize = 12.sp, maxLines = 1)
                            }
                            IconButton(onClick = {
                                if (currentTrack != null) {
                                    if (engine.player.isPlaying) { engine.player.pause(); isPlaying = false }
                                    else { engine.player.play(); isPlaying = true }
                                }
                            }) {
                                Icon(if (isPlaying) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle, null, tint = LiquidGold, modifier = Modifier.size(36.dp))
                            }
                        }
                    }
                    NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp) {
                        DrlTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab, onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, tab.title) }, label = { Text(tab.title, fontSize = 11.sp) },
                                colors = NavigationBarItemDefaults.colors(selectedIconColor = ObsidianBlack, indicatorColor = LiquidGold, selectedTextColor = LiquidGold, unselectedIconColor = MutedSilver, unselectedTextColor = MutedSilver)
                            )
                        }
                    }
                }
            }
        ) { inner ->
            Column(Modifier.fillMaxSize().padding(top = inner.calculateTopPadding() + 12.dp)) {
                Text("DRL MUSIC", color = LiquidGold, letterSpacing = 4.sp, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 18.dp))
                Text(currentTab.title, color = PlatinumWhite, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
                when (currentTab) {
                    DrlTab.LIBRARY -> LibraryScreen(tracks, currentTrack, storage) { track ->
                        currentTrack = track; engine.playTrack(track); isPlaying = true
                    }
                    DrlTab.SNIPPETS -> SnippetsScreen(storage) { title, uri ->
                        val temp = LocalTrack(System.currentTimeMillis(), title, "Сниппет DRL", 0L, uri, Uri.EMPTY)
                        currentTrack = temp; engine.playTrack(temp); isPlaying = true
                    }
                    DrlTab.SEARCH -> SearchChatScreen()
                    DrlTab.STUDIO -> StudioAndProfileScreen(
                        storage, bassLevel, gainDb,
                        onBassChange = { bassLevel = it; engine.setBassStrength((it * 1000).toInt().toShort()) },
                        onGainChange = { gainDb = it; engine.setGainDecibels((it * 100).toInt()) }
                    )
                }
            }
        }
    }
}
