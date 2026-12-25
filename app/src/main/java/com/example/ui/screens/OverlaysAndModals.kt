package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppTab
import com.example.ui.components.AccentGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.PillChip
import com.example.ui.components.SparklineChart
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.GainGreen
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.LocalHamrahExtras
import com.example.ui.theme.LossRose
import com.example.util.copyToClipboard
import com.example.util.maskMoney
import com.example.util.toEnDigits
import com.example.util.toFaNum
import com.example.viewmodel.HamrahUiState

@Composable
fun LivePricesModal(
    state: HamrahUiState,
    onDismiss: () -> Unit,
    onSync: () -> Unit,
    onSetAutoRefresh: (Int) -> Unit,
    onCalibrateUsd: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onSendToComms: (String) -> Unit,
    onToast: (String, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val extras = LocalHamrahExtras.current
    var usdInput by remember { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(26.dp),
            color = extras.cardBg,
            border = BorderStroke(1.dp, extras.cardBorder),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("پنجره سریع قیمت زنده بازار", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        val autoSec = state.snapshot.prefs.autoRefreshSec
                        Text(
                            "آخرین ساعت: ${state.lastUpdated}" + if (autoSec > 0) " • بعدی: ${toFaNum(state.countdownSec)} ثانیه" else "",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.subtleText,
                        )
                    }
                    Row {
                        IconButton(onClick = onSync) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "بروزرسانی", tint = GainGreen)
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = "بستن")
                        }
                    }
                }

                // Auto refresh chips
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(0, 10, 30, 60).forEach { sec ->
                        PillChip(
                            label = if (sec == 0) "دستی" else "${toFaNum(sec)} ثانیه",
                            selected = state.snapshot.prefs.autoRefreshSec == sec,
                            onClick = { onSetAutoRefresh(sec) },
                        )
                    }
                }

                // Quick USD calibration
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = usdInput,
                        onValueChange = { usdInput = it },
                        label = { Text("دلار مرجع (${toFaNum(state.usdPrice)})", style = MaterialTheme.typography.labelSmall) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    AccentGradientButton(
                        text = "همگام",
                        onClick = {
                            onCalibrateUsd(usdInput)
                            usdInput = ""
                        },
                    )
                }

                // List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(state.snapshot.marketItems, key = { it.id }) { m ->
                        val pinned = state.snapshot.prefs.pinnedLiveIds.contains(m.id)
                        val flash = state.priceFlash[m.id] ?: 0
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when (flash) {
                                1 -> GainGreen.copy(alpha = 0.2f)
                                -1 -> LossRose.copy(alpha = 0.2f)
                                else -> extras.elevatedBg
                            },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = { onTogglePin(m.id) }) {
                                    Icon(
                                        if (pinned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = "سنجاق",
                                        tint = if (pinned) GoldAccent else extras.subtleText,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(m.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${toFaNum(m.price)} ${m.unit}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.ExtraBold)
                                }
                                SparklineChart(
                                    values = m.spark,
                                    positive = m.change >= 0,
                                    modifier = Modifier
                                        .width(56.dp)
                                        .height(22.dp)
                                        .padding(end = 8.dp),
                                )
                            }
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            copyToClipboard(context, "hamrah_prices", state.buildLiveBoardText())
                            onToast("لیست قیمت کپی شد", false)
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = extras.elevatedBg, contentColor = MaterialTheme.colorScheme.onSurface),
                    ) {
                        Text("کپی لیست")
                    }
                    AccentGradientButton(
                        text = "ارسال به پیام‌رسان",
                        icon = Icons.Rounded.Send,
                        modifier = Modifier.weight(1.3f),
                        onClick = {
                            onDismiss()
                            onSendToComms(state.buildLiveBoardText())
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun StandbyOverlay(
    state: HamrahUiState,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(onClick = onDismiss)
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = state.liveTime,
                style = MaterialTheme.typography.displayLarge,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
            )
            Text(
                text = state.liveDate,
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFFA1A1AA),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF18181B),
                    border = BorderStroke(1.dp, Color(0xFF27272A)),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("دلار آزاد", style = MaterialTheme.typography.labelMedium, color = Color(0xFFA1A1AA))
                        Spacer(Modifier.height(4.dp))
                        Text(toFaNum(state.usdPrice), style = MaterialTheme.typography.headlineSmall, color = GainGreen, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF18181B),
                    border = BorderStroke(1.dp, Color(0xFF27272A)),
                    modifier = Modifier.weight(1f),
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("طلای ۱۸ عیار", style = MaterialTheme.typography.labelMedium, color = Color(0xFFA1A1AA))
                        Spacer(Modifier.height(4.dp))
                        Text(toFaNum(state.gold18Price), style = MaterialTheme.typography.headlineSmall, color = AmberPrimary, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Text(
                text = "برای خروج، صفحه را لمس کنید",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF71717A),
            )
        }
    }
}

@Composable
fun QuickSearchDialog(
    onDismiss: () -> Unit,
    onSelect: (AppTab) -> Unit,
) {
    val extras = LocalHamrahExtras.current
    var query by remember { mutableStateOf("") }
    val filtered = AppTab.entries.filter { it.labelFa.contains(query) || it.shortLabelFa.contains(query) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = extras.cardBg,
            border = BorderStroke(1.dp, extras.cardBorder),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("جستجوی سریع بخش‌ها...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                filtered.forEach { tab ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extras.elevatedBg,
                        onClick = {
                            onSelect(tab)
                            onDismiss()
                        },
                    ) {
                        Text(
                            tab.labelFa,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsDialog(
    state: HamrahUiState,
    onDismiss: () -> Unit,
    onNavigate: (AppTab) -> Unit,
) {
    val extras = LocalHamrahExtras.current
    val items = state.smartNotifications

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = extras.cardBg,
            border = BorderStroke(1.dp, extras.cardBorder),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("اعلان‌های هوشمند", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن")
                    }
                }
                if (items.isEmpty()) {
                    Text("همه‌چیز مرتب است! اعلان معلقی ندارید.", style = MaterialTheme.typography.bodySmall, color = extras.subtleText)
                } else {
                    items.forEach { n ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extras.elevatedBg,
                            onClick = {
                                onNavigate(n.targetTab)
                                onDismiss()
                            },
                        ) {
                            Text(
                                n.text,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmartSummaryDialog(
    state: HamrahUiState,
    onDismiss: () -> Unit,
) {
    val extras = LocalHamrahExtras.current
    val privacy = state.snapshot.prefs.privacyMode
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = extras.cardBg,
            border = BorderStroke(1.dp, extras.cardBorder),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("گزارش سریع وضعیت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = "بستن")
                    }
                }
                Surface(shape = RoundedCornerShape(16.dp), color = extras.elevatedBg) {
                    Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("• تراز مالی ماه: ${maskMoney(state.balance, privacy)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text("• ارزش پرتفوی زنده: ${maskMoney(state.portfolioTotal, privacy)}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                        Text("• دلار آزاد: ${toFaNum(state.usdPrice)} تومان", style = MaterialTheme.typography.bodyMedium)
                        Text("• طلای ۱۸ عیار: ${toFaNum(state.gold18Price)} تومان", style = MaterialTheme.typography.bodyMedium)
                        Text("• چک‌های در انتظار: ${toFaNum(state.pendingChecksCount)} فقره", style = MaterialTheme.typography.bodyMedium)
                        Text("• نمره بهره‌وری: ${toFaNum(state.productivityScore)} از ۱۰۰", style = MaterialTheme.typography.bodyMedium, color = GainGreen, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun PinLockScreen(
    onUnlockAttempt: (String) -> Boolean,
) {
    val extras = LocalHamrahExtras.current
    var pin by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        GlassCard(modifier = Modifier.fillMaxWidth(0.9f), contentPadding = 24.dp) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(
                            Brush.linearGradient(listOf(extras.accent.primary, extras.accent.secondary)),
                            RoundedCornerShape(20.dp),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                }
                Text("همراه هوشمند قفل است", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text("رمز ۴ رقمی خود را وارد کنید", style = MaterialTheme.typography.bodySmall, color = extras.subtleText)
                OutlinedTextField(
                    value = pin,
                    onValueChange = { raw ->
                        val v = toEnDigits(raw).filter { it.isDigit() }.take(4)
                        pin = v
                        wrong = false
                        if (v.length == 4) {
                            if (!onUnlockAttempt(v)) {
                                wrong = true
                                pin = ""
                            }
                        }
                    },
                    label = { Text("رمز ۴ رقمی") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    isError = wrong,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("pin_lock_input"),
                )
                if (wrong) {
                    Text(
                        "رمز واردشده اشتباه است",
                        color = LossRose,
                        style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}
