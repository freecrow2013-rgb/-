package com.mml.launcher

import android.os.Bundle
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherUi() }
    }
}


private val bg = Color(0xFF090B0F)
private val panel = Color(0xFF151922)
private val panel2 = Color(0xFF1D232D)
private val accent = Color(0xFFD8A34A)
private val muted = Color(0xFF929BA9)
private val white = Color(0xFFF1F3F6)


@Composable fun LauncherUi() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mml_prefs", android.content.Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf("Главная") }
    var engine by remember { mutableStateOf("Wine + Box64") }
    var renderer by remember { mutableStateOf("DXVK (Vulkan)") }
    var preset by remember { mutableStateOf("Низкий") }
    var selectedMethods by remember { mutableStateOf(prefs.getStringSet("methods", setOf("Wine", "Box64", "DXVK", "Vulkan"))?.toSet() ?: setOf("Wine", "Box64", "DXVK", "Vulkan")) }
    var gameFolder by remember { mutableStateOf(prefs.getString("game_folder", null)?.let(Uri::parse)) }
    var resolution by remember { mutableStateOf("800 × 450") }
    var fps by remember { mutableStateOf(30f) }
    var vram by remember { mutableStateOf(512f) }
    var shadows by remember { mutableStateOf(false) }
    var textures by remember { mutableStateOf("Низкие") }
    var aa by remember { mutableStateOf("Выкл.") }
    var notice by remember { mutableStateOf("") }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
            gameFolder = uri
            prefs.edit().putString("game_folder", uri.toString()).apply()
            notice = "Папка игры выбрана. Доступ сохранён; проверка файлов будет добавлена в следующем этапе."
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = bg, surface = panel)) {
        Column(Modifier.fillMaxSize().background(bg)) {
            // Compact brand header
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(accent, RoundedCornerShape(13.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.DirectionsCar, null, tint = Color(0xFF17120A), modifier = Modifier.size(25.dp))
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("MML", color = white, fontWeight = FontWeight.Black, fontSize = 21.sp, letterSpacing = 1.sp)
                    Text("MAFIA MOBILE LAUNCHER", color = muted, fontSize = 9.sp, letterSpacing = 1.8.sp)
                }
                Icon(Icons.Default.Settings, null, tint = muted)
            }

            // Game hero
            Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(174.dp)
                .background(Brush.linearGradient(listOf(Color(0xFF49351C), Color(0xFF1E222B), bg)), RoundedCornerShape(23.dp))) {
                Icon(Icons.Default.DirectionsCar, null, tint = Color(0x22FFFFFF), modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).size(112.dp))
                Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
                    Text("MAFIA II", color = white, fontSize = 31.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("DEFINITIVE SETUP • ANDROID", color = accent, fontSize = 10.sp, letterSpacing = 1.5.sp)
                    Spacer(Modifier.height(7.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(7.dp).background(accent, RoundedCornerShape(50)))
                        Spacer(Modifier.width(7.dp))
                        Text("Лаунчер и профиль совместимости", color = Color(0xFFB8C0CA), fontSize = 12.sp)
                    }
                }
            }

            // Tabs
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp).background(panel, RoundedCornerShape(14.dp)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                listOf("Главная", "Настройки", "Движок").forEach { t ->
                    Box(Modifier.weight(1f).height(40.dp).background(if (tab == t) accent else Color.Transparent, RoundedCornerShape(11.dp)).clickable { tab = t }, contentAlignment = Alignment.Center) {
                        Text(t, color = if (tab == t) Color(0xFF16120B) else muted, fontWeight = if (tab == t) FontWeight.Bold else FontWeight.Medium, fontSize = 13.sp)
                    }
                }
            }

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (tab) {
                    "Главная" -> {
                        CardBox("Профиль устройства") {
                            Text("Упор на совместимость и низкую нагрузку", color = white, fontWeight = FontWeight.SemiBold)
                            Text("Подходящие стартовые настройки для слабых и средних Android-устройств. Фактическая совместимость зависит от драйверов и runtime.", color = muted, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { Tag("Helio G85"); Tag("Snapdragon 810"); Tag("ARM64") }
                        }
                        CardBox("Быстрый профиль") {
                            Text("Выбери отправную точку для графики", color = muted, fontSize = 12.sp)
                            listOf("Экономия", "Низкий", "Сбалансированный", "Высокий").forEach { p ->
                                Row(Modifier.fillMaxWidth().background(if (preset == p) panel2 else Color.Transparent, RoundedCornerShape(10.dp)).clickable { preset = p }.padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(preset == p, onClick = { preset = p }, colors = RadioButtonDefaults.colors(selectedColor = accent))
                                    Text(p, color = white, fontSize = 14.sp)
                                }
                            }
                        }
                        CardBox("Файлы Mafia II") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, null, tint = accent)
                                Spacer(Modifier.width(9.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(if (gameFolder == null) "Папка не выбрана" else "Папка подключена", color = white, fontWeight = FontWeight.Medium)
                                    Text(if (gameFolder == null) "Выбери каталог с файлами игры" else "Доступ к каталогу сохранён", color = muted, fontSize = 12.sp)
                                }
                            }
                            Button(onClick = { folderPicker.launch(null) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = panel2, contentColor = white), shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Default.FolderOpen, null); Spacer(Modifier.width(8.dp)); Text("Выбрать папку игры")
                            }
                        }
                    }
                    "Настройки" -> CardBox("Графика и производительность") {
                        Picker("Разрешение", resolution, listOf("640 × 360", "800 × 450", "960 × 540", "1280 × 720")) { resolution = it }
                        Picker("Качество текстур", textures, listOf("Очень низкие", "Низкие", "Средние", "Высокие")) { textures = it }
                        Picker("Сглаживание", aa, listOf("Выкл.", "FXAA", "2×", "4×")) { aa = it }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Checkbox(shadows, { shadows = it }, colors = CheckboxDefaults.colors(checkedColor = accent)); Text("Тени", color = white) }
                        Slider(fps, { fps = it }, valueRange = 15f..60f, steps = 8, colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent))
                        Text("FPS: ${fps.toInt()}", color = muted, fontSize = 12.sp)
                        Slider(vram, { vram = it }, valueRange = 256f..2048f, steps = 6, colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent))
                        Text("Память: ${vram.toInt()} MB", color = muted, fontSize = 12.sp)
                        Text("Профиль: $preset", color = accent, fontWeight = FontWeight.SemiBold)
                    }
                    "Движок" -> {
                        CardBox("Компоненты совместимости") {
                            Text("Отметь нужные элементы — набор сохранится на телефоне.", color = muted, fontSize = 12.sp)
                            listOf("Wine", "Box64", "FEX", "DXVK", "WineD3D", "Vulkan", "OpenGL", "ANGLE").forEach { method ->
                                Row(Modifier.fillMaxWidth().clickable {
                                    val newSet = if (method in selectedMethods) selectedMethods - method else selectedMethods + method
                                    selectedMethods = newSet
                                    prefs.edit().putStringSet("methods", newSet).apply()
                                }, verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(method in selectedMethods, onCheckedChange = { checked ->
                                        val newSet = if (checked) selectedMethods + method else selectedMethods - method
                                        selectedMethods = newSet
                                        prefs.edit().putStringSet("methods", newSet).apply()
                                    }, colors = CheckboxDefaults.colors(checkedColor = accent))
                                    Text(method, color = white)
                                }
                            }
                            Text("Выбрано: ${selectedMethods.joinToString()}", color = accent, fontSize = 12.sp)
                        }
                        CardBox("Рендерер") {
                            Picker("Backend", renderer, listOf("DXVK (Vulkan)", "WineD3D (OpenGL)", "ANGLE (эксперимент)")) { renderer = it }
                            Text("Box64 и FEX — альтернативные трансляторы. DXVK и WineD3D используют разные графические пути.", color = muted, fontSize = 12.sp)
                        }
                    }
                }
                if (notice.isNotBlank()) CardBox("Статус") { Text(notice, color = accent, fontSize = 13.sp) }
                CardBox("Важно") { Text("Пока это интерфейс настройки. Реальный запуск Mafia II требует интеграции Wine/Box64/FEX и графических библиотек; кнопка запуска пока не выполняет запуск игры.", color = muted, fontSize = 12.sp) }
                Spacer(Modifier.height(5.dp))
            }
            Button(onClick = { notice = "Запуск пока недоступен: игровой runtime ещё не подключён." }, Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).height(55.dp), colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF181209)), shape = RoundedCornerShape(15.dp)) {
                Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(8.dp)); Text("ЗАПУСК MAFIA II", fontWeight = FontWeight.Black, letterSpacing = 0.6.sp)
            }
        }
    }
}


@Composable private fun CardBox(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).border(1.dp, Color(0xFF222833), RoundedCornerShape(18.dp)).padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title.uppercase(), color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.sp)
        content()
    }
}
@Composable private fun Tag(text: String) {
    Text(text, Modifier.background(panel2, RoundedCornerShape(8.dp)).padding(horizontal = 9.dp, vertical = 6.dp), color = muted, fontSize = 10.sp)
}
@Composable private fun Picker(label: String, value: String, options: List<String>, onPick: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, color = muted, fontSize = 12.sp)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                Text(value, color = white); Spacer(Modifier.weight(1f)); Icon(Icons.Default.ArrowDropDown, null, tint = accent)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { onPick(it); expanded = false }) }
            }
        }
    }
}
