package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.AppPrefs
import com.example.ui.components.AccentGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.PillChip
import com.example.ui.theme.AccentOption
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.GainGreen
import com.example.ui.theme.LocalHamrahExtras
import com.example.ui.theme.LossRose
import com.example.util.copyToClipboard
import com.example.util.shareText
import com.example.util.toFaDigits
import com.example.util.toFaNum
import com.example.viewmodel.HamrahUiState

@Composable
fun ProductivityScreen(
    state: HamrahUiState,
    onAddTask: (String) -> Unit,
    onToggleTask: (String) -> Unit,
    onDeleteTask: (String) -> Unit,
    onAddNote: (String, String) -> Unit,
    onToggleNotePin: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    onAddHabit: (String) -> Unit,
    onToggleHabit: (String) -> Unit,
    onDeleteHabit: (String) -> Unit,
    onTogglePomodoro: () -> Unit,
    onResetPomodoro: () -> Unit,
) {
    val extras = LocalHamrahExtras.current
    var taskInput by remember { mutableStateOf("") }
    var noteTitle by remember { mutableStateOf("") }
    var noteBody by remember { mutableStateOf("") }
    var habitInput by remember { mutableStateOf("") }

    val mins = (state.pomodoroSec / 60).toString().padStart(2, '0')
    val secs = (state.pomodoroSec % 60).toString().padStart(2, '0')

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Pomodoro focus timer
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("تایمر تمرکز پومودورو", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(
                            "جلسات: ${toFaNum(state.snapshot.pomodoroSessions)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.accent.primary,
                        )
                    }
                    Text(
                        text = toFaDigits("$mins:$secs"),
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = extras.accent.primary,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AccentGradientButton(
                            text = if (state.pomodoroRunning) "توقف" else "شروع تمرکز",
                            icon = if (state.pomodoroRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            modifier = Modifier.weight(1f).testTag("pomodoro_toggle_btn"),
                            onClick = onTogglePomodoro,
                        )
                        Button(
                            onClick = onResetPomodoro,
                            modifier = Modifier.height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = extras.elevatedBg, contentColor = MaterialTheme.colorScheme.onSurface),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "ریست تایمر", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("ریست")
                        }
                    }
                }
            }
        }

        // Tasks
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مدیریت کارها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = taskInput,
                            onValueChange = { taskInput = it },
                            label = { Text("کار جدید...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).testTag("task_input"),
                        )
                        AccentGradientButton(
                            text = "ثبت",
                            icon = Icons.Rounded.Add,
                            onClick = {
                                onAddTask(taskInput)
                                taskInput = ""
                            },
                            modifier = Modifier.testTag("task_add_btn"),
                        )
                    }
                    state.snapshot.tasks.forEach { t ->
                        Surface(shape = RoundedCornerShape(14.dp), color = extras.elevatedBg) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = { onToggleTask(t.id) }) {
                                    Icon(
                                        if (t.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "تکمیل کار",
                                        tint = if (t.done) GainGreen else extras.subtleText,
                                    )
                                }
                                Text(
                                    t.title,
                                    style = MaterialTheme.typography.bodyMedium,
                                    textDecoration = if (t.done) TextDecoration.LineThrough else TextDecoration.None,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(onClick = { onDeleteTask(t.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف کار", tint = LossRose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Habits
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ردیاب عادت‌های روزانه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = habitInput,
                            onValueChange = { habitInput = it },
                            label = { Text("عادت جدید...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                        )
                        AccentGradientButton(
                            text = "افزودن",
                            icon = Icons.Rounded.Add,
                            onClick = {
                                onAddHabit(habitInput)
                                habitInput = ""
                            },
                        )
                    }
                    state.snapshot.habits.forEach { h ->
                        Surface(shape = RoundedCornerShape(14.dp), color = extras.elevatedBg) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = { onToggleHabit(h.id) }) {
                                    Icon(
                                        if (h.doneToday) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "تکمیل عادت",
                                        tint = if (h.doneToday) GainGreen else extras.subtleText,
                                    )
                                }
                                Text(h.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = AmberPrimary, modifier = Modifier.size(16.dp))
                                Text("${toFaNum(h.streak)}", style = MaterialTheme.typography.labelMedium, color = AmberPrimary, fontWeight = FontWeight.ExtraBold)
                                IconButton(onClick = { onDeleteHabit(h.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف عادت", tint = LossRose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Notes
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("یادداشت‌های سریع", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    OutlinedTextField(
                        value = noteTitle,
                        onValueChange = { noteTitle = it },
                        label = { Text("عنوان") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = noteBody,
                        onValueChange = { noteBody = it },
                        label = { Text("متن یادداشت...") },
                        minLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AccentGradientButton(
                        text = "ذخیره یادداشت",
                        icon = Icons.Rounded.Add,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onAddNote(noteTitle, noteBody)
                            noteTitle = ""
                            noteBody = ""
                        },
                    )
                    state.snapshot.notes.forEach { n ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (n.pinned) extras.accent.soft else extras.elevatedBg,
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(10.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(n.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(n.content, style = MaterialTheme.typography.bodySmall, color = extras.subtleText)
                                }
                                IconButton(onClick = { onToggleNotePin(n.id) }) {
                                    Icon(
                                        Icons.Rounded.PushPin,
                                        contentDescription = "سنجاق یادداشت",
                                        tint = if (n.pinned) extras.accent.primary else extras.subtleText,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                IconButton(onClick = { onDeleteNote(n.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف یادداشت", tint = LossRose, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
fun WidgetStandbyScreen(
    state: HamrahUiState,
    onOpenStandby: () -> Unit,
    onToast: (String, Boolean) -> Unit,
) {
    val context = LocalContext.current
    var widgetSize by remember { mutableStateOf("4x2") }
    var widgetStyle by remember { mutableStateOf("glass") } // glass | amoled | gold

    val count = when (widgetSize) {
        "2x2" -> 2
        "4x2" -> 4
        else -> 6
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("استودیوی ویجت زنده صفحه گوشی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("2x2", "4x2", "4x4").forEach { sz ->
                            PillChip("سایز $sz", widgetSize == sz, { widgetSize = sz }, Modifier.weight(1f))
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillChip("شیشه‌ای", widgetStyle == "glass", { widgetStyle = "glass" }, Modifier.weight(1f))
                        PillChip("AMOLED", widgetStyle == "amoled", { widgetStyle = "amoled" }, Modifier.weight(1f))
                        PillChip("طلایی", widgetStyle == "gold", { widgetStyle = "gold" }, Modifier.weight(1f))
                    }
                    AccentGradientButton(
                        text = "اجرای حالت تمام‌صفحه Standby",
                        modifier = Modifier.fillMaxWidth().testTag("open_standby_btn"),
                        onClick = onOpenStandby,
                    )
                    Button(
                        onClick = {
                            copyToClipboard(context, "hamrah_widget_text", state.buildLiveBoardText())
                            onToast("خلاصه ویجت نرخ زنده در کلیپ‌بورد کپی شد", false)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LocalHamrahExtras.current.elevatedBg,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Text("کپی متن نرخ‌های ویجت")
                    }
                }
            }
        }

        // Live preview frame
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0F172A), Color(0xFF1E1B4B), Color(0xFF0F172A))))
                    .padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = when (widgetStyle) {
                        "amoled" -> Color.Black
                        "gold" -> Color(0xFFD97706)
                        else -> Color.White.copy(alpha = 0.14f)
                    },
                    border = BorderStroke(
                        1.dp,
                        when (widgetStyle) {
                            "amoled" -> Color(0xFF27272A)
                            "gold" -> Color(0xFFFCD34D).copy(alpha = 0.5f)
                            else -> Color.White.copy(alpha = 0.28f)
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                "● همراه هوشمند ($widgetSize)",
                                color = if (widgetStyle == "gold") Color.White else GainGreen,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                state.lastUpdated,
                                color = Color.White.copy(alpha = 0.8f),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        state.snapshot.marketItems.take(count).forEach { m ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(m.name, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${toFaNum(m.price)} ${m.unit}",
                                    color = Color.White,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSecurityScreen(
    state: HamrahUiState,
    onUpdatePrefs: ((AppPrefs) -> AppPrefs) -> Unit,
    onEnablePin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onLockNow: () -> Unit,
    onExportBackup: () -> String,
    onImportBackup: (String) -> Boolean,
    onResetAll: () -> Unit,
) {
    val context = LocalContext.current
    val prefs = state.snapshot.prefs
    val extras = LocalHamrahExtras.current
    var pinInput by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Appearance
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("ظاهر و شخصی‌سازی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("حالت تاریک (Dark Mode)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = prefs.darkTheme,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(darkTheme = v) } },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("مشکی خالص AMOLED (صرفه‌جویی باتری)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = prefs.amoled,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(darkTheme = true, amoled = v) } },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("لرزش لمسی (Haptic Feedback)", style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = prefs.hapticEnabled,
                            onCheckedChange = { v -> onUpdatePrefs { it.copy(hapticEnabled = v) } },
                        )
                    }

                    Text("رنگ اصلی برنامه", style = MaterialTheme.typography.labelMedium, color = extras.subtleText)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AccentOption.entries.forEach { acc ->
                            PillChip(
                                label = acc.labelFa.substringBefore(" "),
                                selected = prefs.accentId == acc.id,
                                onClick = { onUpdatePrefs { it.copy(accentId = acc.id) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }

                    Text("اندازه فونت", style = MaterialTheme.typography.labelMedium, color = extras.subtleText)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FontSizeOption.entries.forEach { fs ->
                            PillChip(
                                label = fs.labelFa.substringBefore(" "),
                                selected = prefs.fontSizeId == fs.id,
                                onClick = { onUpdatePrefs { it.copy(fontSizeId = fs.id) } },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }

        // Security PIN
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(if (prefs.pinEnabled) Icons.Rounded.Lock else Icons.Rounded.LockOpen, contentDescription = null, tint = extras.accent.primary)
                        Text("قفل امنیتی ۴ رقمی (PIN)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    if (!prefs.pinEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = pinInput,
                                onValueChange = { if (it.length <= 4) pinInput = it },
                                label = { Text("رمز ۴ رقمی") },
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).testTag("pin_setup_input"),
                            )
                            AccentGradientButton(
                                text = "فعال‌سازی",
                                onClick = {
                                    onEnablePin(pinInput)
                                    pinInput = ""
                                },
                                modifier = Modifier.testTag("pin_enable_btn"),
                            )
                        }
                    } else {
                        Text("قفل PIN فعال است و هنگام باز کردن برنامه درخواست می‌شود.", style = MaterialTheme.typography.bodySmall, color = GainGreen)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AccentGradientButton(text = "قفل کردن الان", icon = Icons.Rounded.Lock, onClick = onLockNow, modifier = Modifier.weight(1f))
                            Button(
                                onClick = onDisablePin,
                                colors = ButtonDefaults.buttonColors(containerColor = LossRose.copy(alpha = 0.2f), contentColor = LossRose),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f).height(48.dp),
                            ) {
                                Text("غیرفعال کردن")
                            }
                        }
                    }
                }
            }
        }

        // Backup & Reset
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("پشتیبان‌گیری و مدیریت حافظه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Text(
                        "تمامی اطلاعات شما به‌صورت ۱۰۰٪ آفلاین روی همین گوشی در پایگاه داده Room ذخیره می‌شود.",
                        style = MaterialTheme.typography.bodySmall,
                        color = extras.subtleText,
                    )
                    AccentGradientButton(
                        text = "اشتراک / ذخیره فایل پشتیبان JSON",
                        icon = Icons.Rounded.Share,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { shareText(context, "پشتیبان همراه هوشمند", onExportBackup()) },
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showImportDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = extras.elevatedBg, contentColor = MaterialTheme.colorScheme.onSurface),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Text("بازیابی از JSON")
                        }
                        Button(
                            onClick = { showResetConfirm = true },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = LossRose.copy(alpha = 0.18f), contentColor = LossRose),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Text("بازنشانی حافظه")
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }

    if (showImportDialog) {
        var jsonInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("بازیابی پشتیبان JSON") },
            text = {
                OutlinedTextField(
                    value = jsonInput,
                    onValueChange = { jsonInput = it },
                    label = { Text("متن JSON را جای‌گذاری کنید") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (onImportBackup(jsonInput)) showImportDialog = false
                }) { Text("بازیابی") }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text("انصراف") }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("بازنشانی کامل اطلاعات") },
            text = { Text("آیا مطمئن هستید که می‌خواهید تمامی داده‌ها به حالت اولیه بازگردانده شوند؟") },
            confirmButton = {
                TextButton(onClick = {
                    onResetAll()
                    showResetConfirm = false
                }) { Text("بله، بازنشانی شود", color = LossRose) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("انصراف") }
            },
        )
    }
}
