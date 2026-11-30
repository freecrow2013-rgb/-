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

private val bgDark = Color(0xFF07080B)
private val panel = Color(0xE6151922) // Полупрозрачная панель
private val panel2 = Color(0xFF1D232D)
private val accent = Color(0xFFD8A34A)
private val muted = Color(0xFF929BA9)
private val white = Color(0xFFF1F3F6)

@Composable fun LauncherUi() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mml_prefs", android.content.Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf("Главная") }
    var preset by remember { mutableStateOf("Низкий") }
    
    var gameFolder by remember { mutableStateOf(prefs.getString("game_folder", null)?.let(Uri::parse)) }
    var notice by remember { mutableStateOf("") }
    
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
            gameFolder = uri
            prefs.edit().putString("game_folder", uri.toString()).apply()
            notice = "Папка игры успешно подключена!"
        }
    }

    // Градиентный фон, имитирующий закат в Мафии
    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF2B1A10), bgDark, Color(0xFF0F1218))
    )

    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = bgDark, surface = panel)) {
        Row(
            Modifier
                .fillMaxSize()
                .background(backgroundBrush)
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ЛЕВАЯ КОЛОНКА: Логотип и Навигация
            Column(
                Modifier.weight(0.35f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Логотип
                Column {
                    Text("MAFIA II", color = white, fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("MOBILE LAUNCHER", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }

                Spacer(Modifier.height(20.dp))

                // Вертикальное меню
                listOf("Главная", "Настройки", "Движок").forEach { t ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(if (tab == t) accent else panel, RoundedCornerShape(12.dp))
                            .border(1.dp, if (tab == t) Color.Transparent else Color(0xFF222833), RoundedCornerShape(12.dp))
                            .clickable { tab = t },
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (t == "Главная") Icons.Default.Home else if (t == "Настройки") Icons.Default.Settings else Icons.Default.Build,
                                contentDescription = null,
                                tint = if (tab == t) Color(0xFF16120B) else muted
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                t,
                                color = if (tab == t) Color(0xFF16120B) else white,
                                fontWeight = if (tab == t) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            // ПРАВАЯ КОЛОНКА: Контент
            Column(
                Modifier.weight(0.65f).fillMaxHeight().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (tab) {
                    "Главная" -> {
                        CardBox("Профиль устройства") {
                            Text("Упор на совместимость и низкую нагрузку", color = white, fontWeight = FontWeight.SemiBold)
                            Text("Подходящие стартовые настройки для слабых и средних Android-устройств.", color = muted, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) { Tag("Helio G85"); Tag("Snapdragon 810"); Tag("ARM64") }
                        }
                        CardBox("Файлы Mafia II") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, null, tint = accent)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(if (gameFolder == null) "Папка не выбрана" else "Папка подключена", color = white, fontWeight = FontWeight.Medium)
                                    Text(if (gameFolder == null) "Выбери каталог с файлами игры" else "Доступ к каталогу сохранён", color = muted, fontSize = 12.sp)
                                }
                                Button(onClick = { folderPicker.launch(null) }, colors = ButtonDefaults.buttonColors(containerColor = panel2, contentColor = white), shape = RoundedCornerShape(12.dp)) {
                                    Text("Выбрать")
                                }
                            }
                        }
                    }
                    "Настройки" -> CardBox("Графика и производительность") {
                        listOf("Экономия", "Низкий", "Сбалансированный", "Высокий").forEach { p ->
                            Row(Modifier.fillMaxWidth().background(if (preset == p) panel2 else Color.Transparent, RoundedCornerShape(10.dp)).clickable { preset = p }.padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(preset == p, onClick = { preset = p }, colors = RadioButtonDefaults.colors(selectedColor = accent))
                                Text(p, color = white, fontSize = 14.sp)
                            }
                        }
                    }
                    "Движок" -> CardBox("Компоненты совместимости") {
                        Text("Настройки рендера и трансляции инструкций (Wine, Box64, DXVK).", color = muted, fontSize = 12.sp)
                    }
                }

                if (notice.isNotBlank()) {
                    Text(notice, color = accent, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                }
                
                Spacer(Modifier.weight(1f))
                
                // Кнопка запуска
                Button(
                    onClick = { 
                        if (gameFolder == null) {
                            notice = "Ошибка: Сначала выберите папку с игрой!"
                        } else {
                            notice = "Игра найдена. Подготовка эмулятора (в разработке)..." 
                        }
                    }, 
                    modifier = Modifier.fillMaxWidth().height(60.dp), 
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF181209)), 
                    shape = RoundedCornerShape(15.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(28.dp)); 
                    Spacer(Modifier.width(12.dp)); 
                    Text("ЗАПУСК MAFIA II", fontWeight = FontWeight.Black, fontSize = 18.sp, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable private fun CardBox(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).border(1.dp, Color(0xFF222833), RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title.uppercase(), color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
        content()
    }
}

@Composable private fun Tag(text: String) {
    Text(text, Modifier.background(panel2, RoundedCornerShape(8.dp)).padding(horizontal = 9.dp, vertical = 6.dp), color = muted, fontSize = 10.sp)
}
