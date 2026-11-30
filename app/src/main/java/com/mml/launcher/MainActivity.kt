package com.mml.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LauncherUi() }
    }
}

private val bgDark = Color(0xFF07080B)
private val panel = Color(0xE6151922)
private val panel2 = Color(0xFF1D232D)
private val accent = Color(0xFFD8A34A)
private val muted = Color(0xFF929BA9)
private val white = Color(0xFFF1F3F6)

// Имя пакета порта VinTeRuS
private const val PORT_PACKAGE = "com.mafia2re.game"

@Composable fun LauncherUi() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mml_prefs", android.content.Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf("Главная") }
    var preset by remember { mutableStateOf("Низкий") }
    
    var gameFolder by remember { mutableStateOf(prefs.getString("game_folder", null)?.let(Uri::parse)) }
    var notice by remember { mutableStateOf("") }
    
    // Проверяем, установлен ли порт
    val isPortInstalled = remember {
        try {
            context.packageManager.getPackageInfo(PORT_PACKAGE, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            try { context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) { }
            gameFolder = uri
            prefs.edit().putString("game_folder", uri.toString()).apply()
            notice = "Папка игры подключена. Не забудьте, что порт ждет файлы в 'Internal storage/Mafia II'."
        }
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF2B1A10), bgDark, Color(0xFF0F1218))
    )

    MaterialTheme(colorScheme = darkColorScheme(primary = accent, background = bgDark, surface = panel)) {
        Row(
            Modifier.fillMaxSize().background(backgroundBrush).padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ЛЕВАЯ КОЛОНКА
            Column(Modifier.weight(0.35f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Column {
                    Text("MAFIA II", color = white, fontSize = 42.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("PORT LAUNCHER", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                }
                Spacer(Modifier.height(20.dp))
                listOf("Главная", "Настройки", "Движок").forEach { t ->
                    Box(
                        Modifier.fillMaxWidth().height(50.dp)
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
                            Text(t, color = if (tab == t) Color(0xFF16120B) else white, fontWeight = if (tab == t) FontWeight.Bold else FontWeight.Medium, fontSize = 15.sp)
                        }
                    }
                }
            }

            // ПРАВАЯ КОЛОНКА
            Column(Modifier.weight(0.65f).fillMaxHeight().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                when (tab) {
                    "Главная" -> {
                        CardBox("Статус порта") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    if (isPortInstalled) Icons.Default.CheckCircle else Icons.Default.Error,
                                    null,
                                    tint = if (isPortInstalled) Color.Green else Color.Red
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    if (isPortInstalled) "Порт Mafia II (VinTeRuS) установлен" else "Порт не найден",
                                    color = white, fontWeight = FontWeight.Medium
                                )
                            }
                            if (!isPortInstalled) {
                                Text("Скачайте и установите APK порта с GitHub разработчика.", color = muted, fontSize = 12.sp)
                            }
                        }
                        CardBox("Файлы Mafia II") {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Folder, null, tint = accent)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(if (gameFolder == null) "Папка не выбрана" else "Папка подключена", color = white, fontWeight = FontWeight.Medium)
                                    Text(if (gameFolder == null) "Выбери каталог с файлами игры (pc, edit и т.д.)" else "Доступ к каталогу сохранён", color = muted, fontSize = 12.sp)
                                }
                                Button(onClick = { folderPicker.launch(null) }, colors = ButtonDefaults.buttonColors(containerColor = panel2, contentColor = white), shape = RoundedCornerShape(12.dp)) {
                                    Text("Выбрать")
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "⚠ Внимание: порт VinTeRuS ищет файлы игры строго в папке 'Internal storage/Mafia II'. Убедитесь, что файлы лежат там!",
                                color = Color(0xFFFFAA00), fontSize = 12.sp
                            )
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
                    "Движок" -> CardBox("Информация о порте") {
                        Text("Лаунчер управляет нативным портом Mafia II от VinTeRuS (рекомпиляция под ARM64 + DXVK).", color = muted, fontSize = 12.sp)
                        Text("PhysX работает на CPU. Убедитесь, что рядом с игрой лежат DLL PhysX 2.8.3.", color = muted, fontSize = 12.sp)
                    }
                }

                if (notice.isNotBlank()) {
                    Text(notice, color = accent, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
                }
                
                Spacer(Modifier.weight(1f))
                
                Button(
                    onClick = { 
                        if (!isPortInstalled) {
                            notice = "Ошибка: Сначала установите APK порта Mafia II."
                        } else if (gameFolder == null) {
                            notice = "Ошибка: Пожалуйста, выберите папку с игрой."
                        } else {
                            try {
                                val intent = context.packageManager.getLaunchIntentForPackage(PORT_PACKAGE)
                                if (intent != null) {
                                    context.startActivity(intent)
                                } else {
                                    notice = "Не удалось найти активность для запуска."
                                }
                            } catch (e: Exception) {
                                notice = "Ошибка запуска: ${e.message}"
                            }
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
