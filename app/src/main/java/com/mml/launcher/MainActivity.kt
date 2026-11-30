package com.mml.launcher

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.OpenableColumns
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
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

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

private const val PORT_PACKAGE = "com.mafia2re.game"

@Composable fun LauncherUi() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("mml_prefs", android.content.Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf("Главная") }
    var preset by remember { mutableStateOf("Низкий") }
    
    var gameFolder by remember { mutableStateOf(prefs.getString("game_folder", null)?.let(Uri::parse)) }
    var notice by remember { mutableStateOf("") }
    var isCopying by remember { mutableStateOf(false) }
    var copyProgress by remember { mutableStateOf("") }
    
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
            notice = "Папка игры подключена."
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
                            
                            Spacer(Modifier.height(12.dp))
                            
                            Button(
                                onClick = {
                                    if (gameFolder == null) {
                                        notice = "Сначала выберите папку с игрой!"
                                        return@Button
                                    }
                                    isCopying = true
                                    copyProgress = "Подготовка..."
                                    scope.launch(Dispatchers.IO) {
                                        val success = copyGameFiles(context, gameFolder!!) { progress ->
                                            copyProgress = progress
                                        }
                                        withContext(Dispatchers.Main) {
                                            isCopying = false
                                            if (success) {
                                                notice = "Файлы успешно скопированы в 'Internal storage/Mafia II'!"
                                            } else {
                                                notice = "Ошибка копирования. Проверьте разрешения и свободное место."
                                            }
                                        }
                                    }
                                },
                                enabled = !isCopying,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color(0xFF16120B))
                            ) {
                                if (isCopying) {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color(0xFF16120B), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(copyProgress, fontSize = 14.sp)
                                } else {
                                    Icon(Icons.Default.Download, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Подготовить файлы (Скопировать)", fontWeight = FontWeight.Bold)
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
                    "Движок" -> CardBox("Информация о порте") {
                        Text("Лаунчер автоматически копирует файлы игры в папку, которую ожидает порт (Internal storage/Mafia II).", color = muted, fontSize = 12.sp)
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

// Функция для копирования файлов
suspend fun copyGameFiles(context: android.content.Context, treeUri: Uri, onProgress: (String) -> Unit): Boolean {
    try {
        val root = DocumentFile.fromTreeUri(context, treeUri) ?: return false
        val destDir = File(Environment.getExternalStorageDirectory(), "Mafia II")
        if (!destDir.exists()) destDir.mkdirs()

        val files = root.listFiles()
        var totalFiles = 0
        var copiedFiles = 0

        // Сначала считаем общее количество файлов (для прогресса)
        fun countFiles(dir: DocumentFile) {
            dir.listFiles().forEach { file ->
                if (file.isDirectory) countFiles(file) else totalFiles++
            }
        }
        countFiles(root)
        
        onProgress("Найдено файлов: $totalFiles")

        suspend fun copyRecursive(source: DocumentFile, dest: File) {
            if (source.isDirectory) {
                if (!dest.exists()) dest.mkdirs()
                source.listFiles().forEach { child ->
                    copyRecursive(child, File(dest, child.name ?: "unknown"))
                }
            } else if (source.isFile) {
                val fileName = source.name ?: "unknown"
                val destFile = File(dest, fileName)
                context.contentResolver.openInputStream(source.uri)?.use { input ->
                    FileOutputStream(destFile).use { output ->
                        input.copyTo(output)
                    }
                }
                copiedFiles++
                if (copiedFiles % 50 == 0) {
                    onProgress("Скопировано: $copiedFiles / $totalFiles")
                }
            }
        }

        copyRecursive(root, destDir)
        onProgress("Готово! Скопировано: $copiedFiles")
        return true
    } catch (e: Exception) {
        e.printStackTrace()
        return false
    }
}

@Composable private fun CardBox(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(panel, RoundedCornerShape(18.dp)).border(1.dp, Color(0xFF222833), RoundedCornerShape(18.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title.uppercase(), color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp)
        content()
    }
}
