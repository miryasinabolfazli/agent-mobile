package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.CheckItem
import com.example.data.InstallmentItem
import com.example.ui.components.AccentGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.PillChip
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.GainGreen
import com.example.ui.theme.LocalHamrahExtras
import com.example.ui.theme.LossRose
import com.example.util.maskMoney
import com.example.util.playChimeBeep
import com.example.util.toFaNum
import com.example.viewmodel.HamrahUiState

@Composable
fun ChecksSmsScreen(
    state: HamrahUiState,
    onAddCheck: (String, String, String, String, String, String) -> Unit,
    onMarkPassed: (CheckItem) -> Unit,
    onDeleteCheck: (String) -> Unit,
    onParseSms: (String) -> Boolean,
) {
    val extras = LocalHamrahExtras.current
    val privacy = state.snapshot.prefs.privacyMode
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf(state.shortDate) }
    var type by remember { mutableStateOf("payable") }
    var sayadi by remember { mutableStateOf("") }
    var bank by remember { mutableStateOf("ملت") }
    var smsText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Offline Bank SMS Parser
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Sms, contentDescription = null, tint = extras.accent.primary)
                        Text("خواندن هوشمند پیامک بانکی (۱۰۰٪ آفلاین)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedTextField(
                        value = smsText,
                        onValueChange = { smsText = it },
                        label = { Text("متن پیامک بانک را اینجا جای‌گذاری کنید") },
                        minLines = 3,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("sms_input"),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillChip(
                            label = "نمونه بلوبانک",
                            selected = false,
                            onClick = { smsText = "بلوبانک: برداشت 1,250,000 تومان از کارت 4821 مانده 27,150,000 تومان" },
                            modifier = Modifier.weight(1f),
                        )
                        PillChip(
                            label = "نمونه ملت (ریال)",
                            selected = false,
                            onClick = { smsText = "بانک ملت: واریز 45,000,000 ریال به حساب شما" },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    AccentGradientButton(
                        text = "تحلیل و ثبت در مالی",
                        modifier = Modifier.fillMaxWidth().testTag("sms_parse_btn"),
                        onClick = {
                            if (onParseSms(smsText)) smsText = ""
                        },
                    )
                }
            }
        }

        // Sayadi Check Entry
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("ثبت چک صیادی جدید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillChip("پرداختی", type == "payable", { type = "payable" }, Modifier.weight(1f))
                        PillChip("دریافتی", type == "receivable", { type = "receivable" }, Modifier.weight(1f))
                    }
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("بابت...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text("مبلغ (تومان)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = dueDate,
                            onValueChange = { dueDate = it },
                            label = { Text("سررسید") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(0.8f),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = sayadi,
                            onValueChange = { sayadi = it },
                            label = { Text("شناسه ۱۶ رقمی (اختیاری)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = bank,
                            onValueChange = { bank = it },
                            label = { Text("بانک") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(0.6f),
                        )
                    }
                    AccentGradientButton(
                        text = "ثبت چک صیادی",
                        icon = Icons.Rounded.Add,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onAddCheck(title, amount, dueDate, type, sayadi, bank)
                            title = ""
                            amount = ""
                            sayadi = ""
                        },
                    )
                }
            }
        }

        items(state.snapshot.checks, key = { it.id }) { c ->
            val passed = c.status == "passed"
            GlassCard(contentPadding = 13.dp, cornerRadius = 18.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${c.title} (${if (c.type == "receivable") "دریافتی" else "پرداختی"})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            maskMoney(c.amount, privacy),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (c.type == "receivable") GainGreen else AmberPrimary,
                        )
                        Text(
                            "صیاد: ${c.sayadiId} • ${c.bank} • سررسید ${c.dueDate}",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.subtleText,
                        )
                    }
                    if (!passed) {
                        Button(
                            onClick = { onMarkPassed(c) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GainGreen.copy(alpha = 0.2f),
                                contentColor = GainGreen,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("پاس شد", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text("پاس‌شده", color = GainGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    IconButton(onClick = { onDeleteCheck(c.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف چک", tint = LossRose, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
fun InstallmentsScreen(
    state: HamrahUiState,
    onAddInstallment: (String, String, String, String) -> Unit,
    onPayInstallment: (InstallmentItem) -> Unit,
    onDeleteInstallment: (String) -> Unit,
    onAddReminder: (String, String, String, String) -> Unit,
    onToggleReminder: (String) -> Unit,
    onDeleteReminder: (String) -> Unit,
) {
    val extras = LocalHamrahExtras.current
    val privacy = state.snapshot.prefs.privacyMode
    var loanTitle by remember { mutableStateOf("") }
    var loanAmount by remember { mutableStateOf("") }
    var loanCount by remember { mutableStateOf("12") }
    var loanDue by remember { mutableStateOf(state.shortDate) }
    var remTitle by remember { mutableStateOf("") }
    var remDate by remember { mutableStateOf(state.shortDate) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("مدیریت وام‌ها و اقساط", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    OutlinedTextField(
                        value = loanTitle,
                        onValueChange = { loanTitle = it },
                        label = { Text("نام وام یا قسط") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = loanAmount,
                            onValueChange = { loanAmount = it },
                            label = { Text("مبلغ هر قسط") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = loanCount,
                            onValueChange = { loanCount = it },
                            label = { Text("تعداد") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(0.55f),
                        )
                    }
                    OutlinedTextField(
                        value = loanDue,
                        onValueChange = { loanDue = it },
                        label = { Text("تاریخ سررسید بعدی") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    AccentGradientButton(
                        text = "ثبت وام جدید",
                        icon = Icons.Rounded.Add,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            onAddInstallment(loanTitle, loanAmount, loanCount, loanDue)
                            loanTitle = ""
                            loanAmount = ""
                        },
                    )
                }
            }
        }

        items(state.snapshot.installments, key = { it.id }) { ln ->
            val progress = (ln.paidCount.toFloat() / ln.totalCount.coerceAtLeast(1)).coerceIn(0f, 1f)
            GlassCard(contentPadding = 14.dp, cornerRadius = 18.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ln.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${toFaNum(ln.paidCount)} از ${toFaNum(ln.totalCount)} قسط • ${maskMoney(ln.amount, privacy)} • سررسید ${ln.nextDue}",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.subtleText,
                            )
                        }
                        IconButton(onClick = { onDeleteInstallment(ln.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف وام", tint = LossRose, modifier = Modifier.size(18.dp))
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = extras.accent.primary,
                        trackColor = extras.elevatedBg,
                    )
                    if (ln.paidCount < ln.totalCount) {
                        Button(
                            onClick = { onPayInstallment(ln) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GainGreen.copy(alpha = 0.2f),
                                contentColor = GainGreen,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.align(Alignment.End).height(48.dp),
                        ) {
                            Text("پرداخت قسط بعدی", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text("تسویه کامل!", color = GainGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }

        // Smart Reminders
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("یادآورهای هوشمند", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Button(
                            onClick = { playChimeBeep() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extras.accent.soft,
                                contentColor = extras.accent.primary,
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = "تست صدا", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.size(4.dp))
                            Text("تست صدا", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    OutlinedTextField(
                        value = remTitle,
                        onValueChange = { remTitle = it },
                        label = { Text("عنوان یادآور") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedTextField(
                            value = remDate,
                            onValueChange = { remDate = it },
                            label = { Text("تاریخ") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                        )
                        AccentGradientButton(
                            text = "ثبت",
                            icon = Icons.Rounded.Add,
                            onClick = {
                                onAddReminder(remTitle, remDate, "۱۰:۰۰", "ماهانه")
                                remTitle = ""
                            },
                        )
                    }
                    state.snapshot.reminders.forEach { r ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extras.elevatedBg,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IconButton(onClick = { onToggleReminder(r.id) }) {
                                    Icon(
                                        if (r.done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = "تکمیل یادآور",
                                        tint = if (r.done) GainGreen else extras.subtleText,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        r.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        textDecoration = if (r.done) TextDecoration.LineThrough else TextDecoration.None,
                                    )
                                    Text("${r.date} • ${r.time} • ${r.repeat}", style = MaterialTheme.typography.labelSmall, color = extras.subtleText)
                                }
                                IconButton(onClick = { onDeleteReminder(r.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف یادآور", tint = LossRose, modifier = Modifier.size(18.dp))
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
