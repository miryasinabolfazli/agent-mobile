package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.AccentGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.PillChip
import com.example.ui.components.SparklineChart
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.GainGreen
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldAccentBg
import com.example.ui.theme.LocalHamrahExtras
import com.example.ui.theme.LossRose
import com.example.util.toEnDigits
import com.example.util.toFaNum
import com.example.viewmodel.HamrahUiState
import kotlin.math.roundToLong

@Composable
fun MarketScreen(
    state: HamrahUiState,
    onSync: () -> Unit,
    onTogglePin: (String) -> Unit,
    onCalibrateUsd: (String) -> Unit,
    onAddAlert: (String, String, String) -> Unit,
    onDeleteAlert: (String) -> Unit,
    onSendToComms: (String) -> Unit,
) {
    var subTab by remember { mutableStateOf("board") } // board | gold | fx | alerts
    var selectedCat by remember { mutableStateOf("همه") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Sub-tab selector
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "board" to "تابلوی زنده",
                    "gold" to "طلافروشی",
                    "fx" to "صرافی ارز",
                    "alerts" to "هشدارگر قیمت",
                ).forEach { (id, label) ->
                    PillChip(
                        label = label,
                        selected = subTab == id,
                        onClick = { subTab = id },
                        modifier = Modifier.testTag("market_sub_$id"),
                    )
                }
            }
        }

        when (subTab) {
            "board" -> {
                item {
                    var usdInput by remember { mutableStateOf("") }
                    GlassCard(contentPadding = 12.dp, cornerRadius = 18.dp) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedTextField(
                                value = usdInput,
                                onValueChange = { usdInput = it },
                                label = { Text("دلار مرجع (تومان)", style = MaterialTheme.typography.labelSmall) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f).testTag("usd_calibrate_input"),
                                shape = RoundedCornerShape(14.dp),
                            )
                            AccentGradientButton(
                                text = "همگام",
                                onClick = {
                                    onCalibrateUsd(usdInput)
                                    usdInput = ""
                                },
                                modifier = Modifier.testTag("usd_calibrate_btn"),
                            )
                            IconButton(
                                onClick = onSync,
                                modifier = Modifier.testTag("market_refresh_btn"),
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "بروزرسانی نرخ‌ها")
                            }
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf("همه", "ارز", "طلا", "سکه", "نقره", "جهانی", "کریپتو").forEach { cat ->
                            PillChip(
                                label = cat,
                                selected = selectedCat == cat,
                                onClick = { selectedCat = cat },
                            )
                        }
                    }
                }
                val filtered = state.snapshot.marketItems.filter { selectedCat == "همه" || it.category == selectedCat }
                items(filtered, key = { it.id }) { m ->
                    val pinned = state.snapshot.prefs.pinnedLiveIds.contains(m.id)
                    val flash = state.priceFlash[m.id] ?: 0
                    val bgOverride = when (flash) {
                        1 -> GainGreen.copy(alpha = 0.2f)
                        -1 -> LossRose.copy(alpha = 0.2f)
                        else -> null
                    }
                    GlassCard(
                        contentPadding = 12.dp,
                        cornerRadius = 18.dp,
                        containerColor = bgOverride,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { onTogglePin(m.id) }) {
                                Icon(
                                    imageVector = if (pinned) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "سنجاق در هدر",
                                    tint = if (pinned) GoldAccent else LocalHamrahExtras.current.subtleText,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        "${toFaNum(m.price)} ${m.unit}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                    )
                                    val pos = m.change >= 0
                                    Text(
                                        "${if (pos) "+" else ""}${m.change}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (pos) GainGreen else LossRose,
                                    )
                                }
                            }
                            SparklineChart(
                                values = m.spark,
                                positive = m.change >= 0,
                                modifier = Modifier
                                    .width(68.dp)
                                    .height(26.dp),
                            )
                        }
                    }
                }
            }

            "gold" -> item {
                GoldCalculatorCard(
                    gold18Price = state.gold18Price,
                    gold24Price = state.marketMap["gold24"]?.price ?: (state.gold18Price * 1.333).roundToLong(),
                    onSendToComms = onSendToComms,
                )
            }

            "fx" -> item {
                FxExchangeCard(usdPrice = state.usdPrice)
            }

            "alerts" -> item {
                PriceAlertsSection(
                    state = state,
                    onAddAlert = onAddAlert,
                    onDeleteAlert = onDeleteAlert,
                )
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun GoldCalculatorCard(
    gold18Price: Long,
    gold24Price: Long,
    onSendToComms: (String) -> Unit,
) {
    val extras = LocalHamrahExtras.current
    var mode by remember { mutableStateOf("buy") } // buy | sell | exchange
    var weight by remember { mutableStateOf("5") }
    var karat by remember { mutableStateOf("18") } // 18 | used | 21 | 24
    var wagePercent by remember { mutableStateOf(true) }
    var wage by remember { mutableStateOf("12") }
    var profit by remember { mutableStateOf("7") }
    var stone by remember { mutableStateOf("0") }
    var taxBasis by remember { mutableStateOf("union") } // union | total | fixed
    var taxPct by remember { mutableStateOf("9") }
    var taxFixed by remember { mutableStateOf("0") }
    var sellKarat by remember { mutableStateOf("750") }
    var sellCut by remember { mutableStateOf("1.5") }
    var oldWeight by remember { mutableStateOf("4") }

    val w = toEnDigits(weight).toDoubleOrNull() ?: 0.0
    val baseGram = when (karat) {
        "24" -> gold24Price.toDouble()
        "21" -> gold18Price * (21.0 / 18.0)
        else -> gold18Price.toDouble()
    }
    val rawGold = w * baseGram
    val wageNum = toEnDigits(wage).toDoubleOrNull() ?: 0.0
    val wageVal = when {
        karat == "used" -> 0.0
        wagePercent -> rawGold * (wageNum / 100.0)
        else -> w * wageNum
    }
    val profitVal = (rawGold + wageVal) * ((toEnDigits(profit).toDoubleOrNull() ?: 0.0) / 100.0)
    val stoneVal = toEnDigits(stone).toDoubleOrNull() ?: 0.0
    val taxP = toEnDigits(taxPct).toDoubleOrNull() ?: 0.0
    val taxVal = when (taxBasis) {
        "union" -> (wageVal + profitVal) * (taxP / 100.0)
        "total" -> (rawGold + wageVal + profitVal + stoneVal) * (taxP / 100.0)
        else -> toEnDigits(taxFixed).toDoubleOrNull() ?: 0.0
    }
    val buyTotal = rawGold + wageVal + profitVal + stoneVal + taxVal
    val sellTotal = w * gold18Price * ((sellKarat.toDoubleOrNull() ?: 750.0) / 750.0) * (1.0 - (toEnDigits(sellCut).toDoubleOrNull() ?: 0.0) / 100.0)
    val oldVal = (toEnDigits(oldWeight).toDoubleOrNull() ?: 0.0) * gold18Price * (740.0 / 750.0)
    val exchangeDiff = buyTotal - oldVal
    val finalValue = when (mode) {
        "sell" -> sellTotal
        "exchange" -> exchangeDiff
        else -> buyTotal
    }

    GlassCard(contentPadding = 16.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("ماشین‌حساب تخصصی طلافروشی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("buy" to "خرید", "sell" to "فروش", "exchange" to "معاوضه").forEach { (id, lbl) ->
                    PillChip(label = lbl, selected = mode == id, onClick = { mode = id }, modifier = Modifier.weight(1f))
                }
            }

            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("وزن طلا (گرم)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("gold_weight_input"),
            )

            if (mode != "sell") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf("18" to "۱۸ نو", "used" to "دست‌دوم", "21" to "۲۱ عیار", "24" to "۲۴ عیار").forEach { (k, l) ->
                        PillChip(label = l, selected = karat == k, onClick = { karat = k })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = wage,
                        onValueChange = { wage = it },
                        label = { Text(if (wagePercent) "اجرت (٪)" else "اجرت (تومان/گرم)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    PillChip(
                        label = if (wagePercent) "٪" else "تومان",
                        selected = wagePercent,
                        onClick = { wagePercent = !wagePercent },
                    )
                    OutlinedTextField(
                        value = profit,
                        onValueChange = { profit = it },
                        label = { Text("سود (٪)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = stone,
                    onValueChange = { stone = it },
                    label = { Text("هزینه سنگ و نگین (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (mode == "exchange") {
                    OutlinedTextField(
                        value = oldWeight,
                        onValueChange = { oldWeight = it },
                        label = { Text("وزن طلای کهنه شما (گرم)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                // Customizable tax card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = GoldAccentBg,
                    border = BorderStroke(1.dp, AmberPrimary.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            "تنظیمات مالیات دلخواه کاربر",
                            style = MaterialTheme.typography.titleSmall,
                            color = AmberPrimary,
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf("union" to "اتحادیه", "total" to "کل فاکتور", "fixed" to "مبلغ ثابت").forEach { (id, lbl) ->
                                PillChip(label = lbl, selected = taxBasis == id, onClick = { taxBasis = id })
                            }
                        }
                        if (taxBasis != "fixed") {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("0", "9", "10", "12").forEach { p ->
                                    PillChip(label = "${toFaNum(p.toInt())}٪", selected = taxPct == p, onClick = { taxPct = p }, modifier = Modifier.weight(1f))
                                }
                            }
                            OutlinedTextField(
                                value = taxPct,
                                onValueChange = { taxPct = it },
                                label = { Text("درصد مالیات دلخواه") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        } else {
                            OutlinedTextField(
                                value = taxFixed,
                                onValueChange = { taxFixed = it },
                                label = { Text("مبلغ مالیات دستی (تومان)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillChip(label = "عیار ۷۵۰", selected = sellKarat == "750", onClick = { sellKarat = "750" }, modifier = Modifier.weight(1f))
                    PillChip(label = "عیار ۷۴۰", selected = sellKarat == "740", onClick = { sellKarat = "740" }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(
                    value = sellCut,
                    onValueChange = { sellCut = it },
                    label = { Text("کسر توافقی (٪)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            // Final Summary
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = extras.elevatedBg,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        when (mode) {
                            "sell" -> "مبلغ دریافتی فروش طلا"
                            "exchange" -> "مابه‌التفاوت معاوضه"
                            else -> "مبلغ نهایی خرید طلا"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = extras.subtleText,
                    )
                    Text(
                        "${toFaNum(finalValue.roundToLong())} تومان",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = GainGreen,
                    )
                    if (mode != "sell") {
                        Text(
                            "خام: ${toFaNum(rawGold.roundToLong())} | اجرت: ${toFaNum(wageVal.roundToLong())} | سود: ${toFaNum(profitVal.roundToLong())} | مالیات: ${toFaNum(taxVal.roundToLong())}",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.subtleText,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    AccentGradientButton(
                        text = "ارسال فاکتور به پیام‌رسان",
                        icon = Icons.Rounded.Send,
                        modifier = Modifier.fillMaxWidth().testTag("send_gold_invoice_btn"),
                        onClick = {
                            onSendToComms(
                                "فاکتور طلا ($weight گرم)\nمبلغ نهایی: ${toFaNum(finalValue.roundToLong())} تومان\n— همراه هوشمند"
                            )
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun FxExchangeCard(usdPrice: Long) {
    var amount by remember { mutableStateOf("100") }
    var spread by remember { mutableStateOf("1500") }
    var feePct by remember { mutableStateOf("0.5") }

    val qty = toEnDigits(amount).toDoubleOrNull() ?: 0.0
    val unit = usdPrice + (toEnDigits(spread).toDoubleOrNull() ?: 0.0)
    val total = qty * unit * (1.0 + (toEnDigits(feePct).toDoubleOrNull() ?: 0.0) / 100.0)

    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("محاسبه‌گر خرید دلار و ارز (صرافی)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("مقدار دلار") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = spread,
                    onValueChange = { spread = it },
                    label = { Text("اسپرد صرافی (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = feePct,
                    onValueChange = { feePct = it },
                    label = { Text("کارمزد (٪)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = LocalHamrahExtras.current.accent.soft,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("مبلغ تمام‌شده خرید دلار", style = MaterialTheme.typography.labelMedium)
                    Text(
                        "${toFaNum(total.roundToLong())} تومان",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = LocalHamrahExtras.current.accent.primary,
                    )
                    Text(
                        "نرخ موثر هر دلار: ${toFaNum(unit.roundToLong())} تومان",
                        style = MaterialTheme.typography.bodySmall,
                        color = LocalHamrahExtras.current.subtleText,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PriceAlertsSection(
    state: HamrahUiState,
    onAddAlert: (String, String, String) -> Unit,
    onDeleteAlert: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var selectedAsset by remember { mutableStateOf("usd") }
    var condition by remember { mutableStateOf("above") }
    var target by remember { mutableStateOf("") }

    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("هشدارگر هوشمند قیمت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
            ) {
                val curName = state.marketMap[selectedAsset]?.name ?: "دلار آزاد"
                OutlinedTextField(
                    value = curName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("دارایی") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    state.snapshot.marketItems.forEach { m ->
                        DropdownMenuItem(
                            text = { Text("${m.name} (${toFaNum(m.price)})") },
                            onClick = {
                                selectedAsset = m.id
                                expanded = false
                            },
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillChip(label = "بالاتر از", selected = condition == "above", onClick = { condition = "above" }, modifier = Modifier.weight(1f))
                PillChip(label = "پایین‌تر از", selected = condition == "below", onClick = { condition = "below" }, modifier = Modifier.weight(1f))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = target,
                    onValueChange = { target = it },
                    label = { Text("قیمت هدف") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
                AccentGradientButton(
                    text = "ثبت",
                    icon = Icons.Rounded.Add,
                    onClick = {
                        onAddAlert(selectedAsset, condition, target)
                        target = ""
                    },
                )
            }

            state.snapshot.priceAlerts.forEach { alert ->
                val m = state.marketMap[alert.assetId]
                val hit = m != null && ((alert.condition == "above" && m.price >= alert.target) || (alert.condition == "below" && m.price <= alert.target))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (hit) GainGreen.copy(alpha = 0.16f) else LocalHamrahExtras.current.elevatedBg,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Rounded.NotificationsActive,
                            contentDescription = null,
                            tint = if (hit) GainGreen else AmberPrimary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "${m?.name ?: alert.assetId} ${if (alert.condition == "above") "بالاتر از" else "پایین‌تر از"} ${toFaNum(alert.target)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                            )
                            if (hit) {
                                Text("هدف لمس شد!", style = MaterialTheme.typography.labelSmall, color = GainGreen)
                            }
                        }
                        IconButton(onClick = { onDeleteAlert(alert.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف هشدار", tint = LossRose)
                        }
                    }
                }
            }
        }
    }
}
