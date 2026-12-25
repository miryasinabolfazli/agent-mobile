package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.InvoiceLine
import com.example.ui.components.AccentGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.PillChip
import com.example.ui.theme.GainGreen
import com.example.ui.theme.LocalHamrahExtras
import com.example.ui.theme.LossRose
import com.example.util.numberToPersianWords
import com.example.util.openMessenger
import com.example.util.shareText
import com.example.util.toEnDigits
import com.example.util.toFaNum
import com.example.viewmodel.HamrahUiState
import kotlin.math.roundToLong

@Composable
fun InvoiceScreen(
    state: HamrahUiState,
    onSaveInvoice: (String, List<InvoiceLine>, Long) -> Unit,
    onSendToComms: (String) -> Unit,
) {
    val context = LocalContext.current
    val extras = LocalHamrahExtras.current
    var customer by remember { mutableStateOf("مشتری گرامی") }
    var taxPct by remember { mutableStateOf("9") }
    val lines = remember {
        mutableStateListOf(InvoiceLine("خدمات طراحی و مشاوره", 1, 12_000_000L))
    }

    val subTotal = lines.sumOf { it.qty.toLong() * it.price }
    val taxRate = toEnDigits(taxPct).toDoubleOrNull() ?: 0.0
    val grandTotal = (subTotal * (1.0 + taxRate / 100.0)).roundToLong()
    val words = numberToPersianWords(grandTotal)

    fun buildInvoiceText(): String {
        val body = lines.joinToString("\n") {
            "• ${it.title} × ${toFaNum(it.qty)} = ${toFaNum(it.qty * it.price)} تومان"
        }
        return "فاکتور رسمی — همراه هوشمند\nمشتری: $customer\nتاریخ: ${state.shortDate}\n\n$body\n\nمالیات: ${toFaNum(taxRate, 1)}٪\nجمع کل: ${toFaNum(grandTotal)} تومان\nبه حروف: $words تومان"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("فاکتورساز رسمی و رسید دیجیتال", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = customer,
                            onValueChange = { customer = it },
                            label = { Text("نام مشتری") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = taxPct,
                            onValueChange = { taxPct = it },
                            label = { Text("مالیات (٪)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(0.55f),
                        )
                    }

                    lines.forEachIndexed { idx, line ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extras.elevatedBg,
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = line.title,
                                        onValueChange = { lines[idx] = line.copy(title = it) },
                                        label = { Text("شرح کالا / خدمت") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (lines.size > 1) {
                                        IconButton(onClick = { lines.removeAt(idx) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف ردیف", tint = LossRose, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = line.qty.toString(),
                                        onValueChange = {
                                            val q = toEnDigits(it).toIntOrNull() ?: 1
                                            lines[idx] = line.copy(qty = q.coerceAtLeast(1))
                                        },
                                        label = { Text("تعداد") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(0.45f),
                                    )
                                    OutlinedTextField(
                                        value = if (line.price == 0L) "" else line.price.toString(),
                                        onValueChange = {
                                            val p = toEnDigits(it).toLongOrNull() ?: 0L
                                            lines[idx] = line.copy(price = p)
                                        },
                                        label = { Text("فی واحد (تومان)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { lines.add(InvoiceLine("آیتم جدید", 1, 0L)) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extras.accent.soft,
                            contentColor = extras.accent.primary,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.height(48.dp),
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("افزودن ردیف", style = MaterialTheme.typography.labelLarge)
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = extras.accent.soft,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text("جمع کل: ${toFaNum(grandTotal)} تومان", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = extras.accent.primary)
                            Text("به حروف: $words تومان", style = MaterialTheme.typography.bodySmall, color = extras.subtleText)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AccentGradientButton(
                            text = "ذخیره",
                            icon = Icons.Rounded.Save,
                            modifier = Modifier.weight(1f),
                            onClick = { onSaveInvoice(customer, lines.toList(), grandTotal) },
                        )
                        AccentGradientButton(
                            text = "اشتراک",
                            icon = Icons.Rounded.Share,
                            modifier = Modifier.weight(1f),
                            onClick = { shareText(context, "فاکتور $customer", buildInvoiceText()) },
                        )
                    }
                    Button(
                        onClick = { onSendToComms(buildInvoiceText()) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GainGreen.copy(alpha = 0.2f), contentColor = GainGreen),
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("ارسال به مرکز ارتباطات", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (state.snapshot.invoices.isNotEmpty()) {
            item {
                Text("فاکتورهای ذخیره‌شده", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            }
            items(state.snapshot.invoices, key = { it.id }) { inv ->
                GlassCard(contentPadding = 12.dp, cornerRadius = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text("${inv.number} — ${inv.customer}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${inv.date} • ${inv.status}", style = MaterialTheme.typography.labelSmall, color = extras.subtleText)
                        }
                        Text("${toFaNum(inv.total)} تومان", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = GainGreen)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
fun CommsScreen(
    state: HamrahUiState,
    onClearDraft: () -> Unit,
    onToast: (String, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val extras = LocalHamrahExtras.current
    var platform by remember { mutableStateOf("whatsapp") }
    var target by remember { mutableStateOf("09123456789") }
    var message by remember { mutableStateOf(state.draftCommMessage) }

    LaunchedEffect(state.draftCommMessage) {
        if (state.draftCommMessage.isNotEmpty()) {
            message = state.draftCommMessage
            onClearDraft()
        }
    }

    val platforms = listOf(
        "whatsapp" to "واتساپ",
        "telegram" to "تلگرام",
        "rubika" to "روبیکا",
        "eitaa" to "ایتا",
        "bale" to "بله",
        "email" to "ایمیل",
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("مرکز ارتباطات و پیام‌رسان‌ها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        platforms.forEach { (id, lbl) ->
                            PillChip(label = lbl, selected = platform == id, onClick = { platform = id })
                        }
                    }
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it },
                        label = { Text("شماره موبایل، آیدی یا ایمیل") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("comms_target_input"),
                    )
                    OutlinedTextField(
                        value = message,
                        onValueChange = { message = it },
                        label = { Text("متن پیام") },
                        minLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("comms_message_input"),
                    )
                    AccentGradientButton(
                        text = "ارسال مستقیم",
                        icon = Icons.Rounded.Send,
                        modifier = Modifier.fillMaxWidth().testTag("comms_send_btn"),
                        onClick = {
                            val ok = openMessenger(context, platform, target, message)
                            if (ok) {
                                onToast(
                                    if (platform == "whatsapp" || platform == "email") "پیام‌رسان باز شد"
                                    else "متن کپی شد و پیام‌رسان باز گردید",
                                    false,
                                )
                            } else {
                                onToast("اپ پیام‌رسان یافت نشد؛ متن در کلیپ‌بورد کپی شد", true)
                            }
                        },
                    )
                }
            }
        }

        // Quick Contacts
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("مخاطبین سریع", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    state.snapshot.contacts.forEach { c ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extras.elevatedBg,
                            onClick = {
                                target = when (platform) {
                                    "email" -> c.email
                                    "whatsapp" -> c.phone
                                    else -> c.handle
                                }
                            },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(c.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${c.phone} • ${c.handle}", style = MaterialTheme.typography.labelSmall, color = extras.subtleText)
                                }
                                Text(c.category, style = MaterialTheme.typography.labelSmall, color = extras.accent.primary)
                            }
                        }
                    }
                }
            }
        }

        // Templates
        item {
            GlassCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("قالب‌های آماده پیام", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    state.snapshot.templates.forEach { tpl ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extras.elevatedBg,
                            onClick = { message = tpl.body },
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                            ) {
                                Text(tpl.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(tpl.body, style = MaterialTheme.typography.bodySmall, color = extras.subtleText)
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
    }
}
