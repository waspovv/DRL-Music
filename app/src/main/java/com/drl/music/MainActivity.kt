package com.drl.music

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drl.music.ui.components.GlassCard
import com.drl.music.ui.components.springClickable
import com.drl.music.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DRLMusicTheme {
                DRLMainScreen()
            }
        }
    }
}

enum class DrlTab(val title: String, val icon: ImageVector) {
    LIBRARY("Медиатека", Icons.Rounded.LibraryMusic),
    SNIPPETS("Сниппеты", Icons.Rounded.GraphicEq),
    CHAT("Поиск AI", Icons.Rounded.AutoAwesome),
    STUDIO("Звук & Профиль", Icons.Rounded.Tune)
}
@Composable
fun DRLMainScreen() {
    var currentTab by remember { mutableStateOf(DrlTab.LIBRARY) }
    var isPlaying by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = ObsidianBlack,
        bottomBar = {
            Column(modifier = Modifier.background(ObsidianBlack)) {
                // Элитный плавающий мини-плеер
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    cornerRadius = 18.dp,
                    hasGoldAccent = true
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(LiquidGold, DeepAmber))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MusicNote, null, tint = ObsidianBlack)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("DRL Studio Master", color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("Готов к воспроизведению", color = ChampagneGold, fontSize = 12.sp)
                        }
                        IconButton(onClick = { isPlaying = !isPlaying }) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.PauseCircle else Icons.Rounded.PlayCircle,
                                contentDescription = null,
                                tint = LiquidGold,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
                // Нижняя стеклянная панель вкладок
                NavigationBar(containerColor = ObsidianSurface, tonalElevation = 0.dp) {
                    DrlTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ObsidianBlack,
                                indicatorColor = LiquidGold,
                                selectedTextColor = LiquidGold,
                                unselectedIconColor = MutedSilver,
                                unselectedTextColor = MutedSilver
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Brush.verticalGradient(listOf(Color(0xFF16130B), ObsidianBlack)))
        ) {
            Crossfade(targetState = currentTab, animationSpec = tween(300), label = "tabFade") { tab ->
                Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
                    Text(
                        text = "DRL MUSIC",
                        color = LiquidGold,
                        letterSpacing = 4.sp,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = tab.title,
                        color = PlatinumWhite,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(16.dp))
                    GlassCard(
                        modifier = Modifier.fillMaxWidth().springClickable { },
                        hasGoldAccent = true
                    ) {
                        Text(
                            text = "Модуль «${tab.title}» готов к подключению логики.",
                            color = MutedSilver,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }
        }
    }
}
