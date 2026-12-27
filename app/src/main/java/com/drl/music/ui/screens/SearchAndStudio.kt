package com.drl.music.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.drl.music.data.DrlStorage
import com.drl.music.ui.components.GlassCard
import com.drl.music.ui.theme.*

@Composable
fun SearchChatScreen() {
    var message by remember { mutableStateOf("") }
    val messages = remember {
        mutableStateListOf("DRL Search: Напиши название трека или скинь ссылку из TikTok — найду и подготовлю к прослушиванию.")
    }

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        LazyColumn(modifier = Modifier.weight(1f), contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { msg ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(msg, color = PlatinumWhite, modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                }
            }
        }
        Row(modifier = Modifier.padding(bottom = 135.dp, top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = message, onValueChange = { message = it },
                placeholder = { Text("Название песни или ссылка...") },
                shape = RoundedCornerShape(16.dp), modifier = Modifier.weight(1f)
            )
            IconButton(onClick = {
                if (message.isNotBlank()) {
                    messages.add("Вы: $message")
                    messages.add("Поиск: Обрабатываю запрос «$message»...")
                    message = ""
                }
            }) { Icon(Icons.Rounded.Send, null, tint = LiquidGold) }
        }
    }
}
@Composable
fun StudioAndProfileScreen(
    storage: DrlStorage,
    bassLevel: Float,
    gainDb: Float,
    onBassChange: (Float) -> Unit,
    onGainChange: (Float) -> Unit
) {
    var user by remember { mutableStateOf(storage.getUser()) }
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var supportText by remember { mutableStateOf("") }
    var ticketSent by remember { mutableStateOf(false) }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 140.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            GlassCard(Modifier.fillMaxWidth(), hasGoldAccent = true) {
                Column(Modifier.padding(16.dp)) {
                    Text("АККАУНТ DRL MUSIC", color = LiquidGold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(8.dp))
                    if (user == null) {
                        OutlinedTextField(value = regName, onValueChange = { regName = it }, placeholder = { Text("Никнейм") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(value = regEmail, onValueChange = { regEmail = it }, placeholder = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { if (regName.isNotBlank()) { storage.saveUser(regName, regEmail); user = storage.getUser() } }, colors = ButtonDefaults.buttonColors(containerColor = LiquidGold, contentColor = ObsidianBlack)) { Text("Зарегистрироваться", fontWeight = FontWeight.Bold) }
                    } else {
                        Text("Артист: ${user!!.username}", color = PlatinumWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(user!!.email, color = MutedSilver, fontSize = 12.sp)
                        TextButton(onClick = { storage.logout(); user = null }) { Text("Выйти из аккаунта", color = ChampagneGold) }
                    }
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth(), hasGoldAccent = true) {
                Column(Modifier.padding(16.dp)) {
                    Text("DSP ЗВУК (БАСЫ И ДЕЦИБЕЛЫ)", color = LiquidGold, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 2.sp)
                    Spacer(Modifier.height(10.dp))
                    Text("Усиление басов: ${(bassLevel * 100).toInt()}%", color = PlatinumWhite)
                    Slider(value = bassLevel, onValueChange = onBassChange, colors = SliderDefaults.colors(thumbColor = LiquidGold, activeTrackColor = LiquidGold))
                    Text("Громкость: +${gainDb.toInt()} dB", color = PlatinumWhite)
                    Slider(value = gainDb, onValueChange = onGainChange, valueRange = 0f..30f, colors = SliderDefaults.colors(thumbColor = ChampagneGold, activeTrackColor = ChampagneGold))
                }
            }
        }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Служба поддержки DRL", color = ChampagneGold, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = supportText, onValueChange = { supportText = it; ticketSent = false }, placeholder = { Text("Опишите трабл...") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { if (supportText.isNotBlank()) { ticketSent = true; supportText = "" } }, colors = ButtonDefaults.buttonColors(containerColor = LiquidGold, contentColor = ObsidianBlack)) { Text("Отправить в поддержку", fontWeight = FontWeight.Bold) }
                    if (ticketSent) Text("Тикет отправлен!", color = LiquidGold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
        }
    }
}
