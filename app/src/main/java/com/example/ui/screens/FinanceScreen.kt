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
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Send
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.components.AccentGradientButton
import com.example.ui.components.GlassCard
import com.example.ui.components.PillChip
import com.example.ui.theme.GainGreen
import com.example.ui.theme.LocalHamrahExtras
import com.example.ui.theme.LossRose
import com.example.util.maskMoney
import com.example.util.toFaNum
import com.example.viewmodel.HamrahUiState
import kotlin.math.roundToLong

@Composable
fun FinanceScreen(
    state: HamrahUiState,
    onAddTransaction: (String, String, String, String) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onAddPortfolio: (String, String) -> Unit,
    onDeletePortfolio: (String) -> Unit,
    onAddSplitExpense: (String, String, String) -> Unit,
    onDeleteSplitExpense: (String) -> Unit,
    onAddSplitMember: (String) -> Unit,
    onSendToComms: (String) -> Unit,
) {
    var subTab by remember { mutableStateOf("tx") } // tx | portfolio | split
    val privacy = state.snapshot.prefs.privacyMode
    val extras = LocalHamrahExtras.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillChip("درآمد و هزینه", subTab == "tx", { subTab = "tx" }, Modifier.weight(1f).testTag("fin_sub_tx"))
                PillChip("پرتفوی زنده", subTab == "portfolio", { subTab = "portfolio" }, Modifier.weight(1f).testTag("fin_sub_portfolio"))
                PillChip("دنگ‌شمار", subTab == "split", { subTab = "split" }, Modifier.weight(1f).testTag("fin_sub_split"))
            }
        }

        // Compact summary banner
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassCard(modifier = Modifier.weight(1f), contentPadding = 12.dp, cornerRadius = 18.dp) {
                    Text("درآمد کل", style = MaterialTheme.typography.labelSmall, color = extras.subtleText)
                    Text(maskMoney(state.incomeTotal, privacy), style = MaterialTheme.typography.titleSmall, color = GainGreen, fontWeight = FontWeight.ExtraBold)
                }
                GlassCard(modifier = Modifier.weight(1f), contentPadding = 12.dp, cornerRadius = 18.dp) {
                    Text("هزینه کل", style = MaterialTheme.typography.labelSmall, color = extras.subtleText)
                    Text(maskMoney(state.expenseTotal, privacy), style = MaterialTheme.typography.titleSmall, color = LossRose, fontWeight = FontWeight.ExtraBold)
                }
            }
        }

        when (subTab) {
            "tx" -> {
                item {
                    TransactionsEntryCard(onAdd = onAddTransaction)
                }
                items(state.snapshot.transactions, key = { it.id }) { tx ->
                    GlassCard(contentPadding = 12.dp, cornerRadius = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tx.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${tx.category} • ${tx.date}", style = MaterialTheme.typography.bodySmall, color = extras.subtleText)
                            }
                            Text(
                                text = "${if (tx.type == "income") "+" else "-"} ${maskMoney(tx.amount, privacy)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (tx.type == "income") GainGreen else LossRose,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            IconButton(onClick = { onDeleteTransaction(tx.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف تراکنش", modifier = Modifier.size(18.dp), tint = extras.subtleText)
                            }
                        }
                    }
                }
            }

            "portfolio" -> {
                item {
                    PortfolioEntryCard(state = state, onAdd = onAddPortfolio)
                }
                item {
                    GlassCard(contentPadding = 14.dp, containerColor = extras.accent.soft) {
                        Text("جمع ارزش زنده پرتفوی", style = MaterialTheme.typography.labelMedium)
                        Text(
                            maskMoney(state.portfolioTotal, privacy),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = extras.accent.primary,
                        )
                    }
                }
                items(state.snapshot.portfolio, key = { it.id }) { pf ->
                    val m = state.marketMap[pf.assetId]
                    val unitToman = if (m?.unit == "دلار") (m.price * state.usdPrice) else (m?.price ?: 0L)
                    val totalVal = (unitToman * pf.amount).roundToLong()
                    GlassCard(contentPadding = 12.dp, cornerRadius = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m?.name ?: pf.assetId, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("مقدار: ${toFaNum(pf.amount, 2)}", style = MaterialTheme.typography.bodySmall, color = extras.subtleText)
                            }
                            Text(
                                maskMoney(totalVal, privacy),
                                style = MaterialTheme.typography.titleSmall,
                                color = extras.accent.primary,
                                fontWeight = FontWeight.ExtraBold,
                            )
                            IconButton(onClick = { onDeletePortfolio(pf.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف دارایی", modifier = Modifier.size(18.dp), tint = LossRose)
                            }
                        }
                    }
                }
            }

            "split" -> item {
                SplitGroupSection(
                    state = state,
                    onAddExpense = onAddSplitExpense,
                    onDeleteExpense = onDeleteSplitExpense,
                    onAddMember = onAddSplitMember,
                    onSendToComms = onSendToComms,
                )
            }
        }

        item { Spacer(Modifier.height(14.dp)) }
    }
}

@Composable
private fun TransactionsEntryCard(
    onAdd: (String, String, String, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("expense") }
    var category by remember { mutableStateOf("خوراک") }

    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("ثبت تراکنش جدید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PillChip("هزینه", type == "expense", { type = "expense" }, Modifier.weight(1f))
                PillChip("درآمد", type == "income", { type = "income" }, Modifier.weight(1f))
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("شرح تراکنش") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("tx_title_input"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("مبلغ (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).testTag("tx_amount_input"),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("دسته") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.75f),
                )
            }
            AccentGradientButton(
                text = "ثبت تراکنش",
                icon = Icons.Rounded.Add,
                modifier = Modifier.fillMaxWidth().testTag("tx_submit_btn"),
                onClick = {
                    onAdd(title, amount, type, category)
                    title = ""
                    amount = ""
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PortfolioEntryCard(
    state: HamrahUiState,
    onAdd: (String, String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var assetId by remember { mutableStateOf("usd") }
    var amount by remember { mutableStateOf("") }

    GlassCard {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("افزودن دارایی به پرتفوی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                OutlinedTextField(
                    value = state.marketMap[assetId]?.name ?: "دلار آزاد",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("نوع دارایی") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().menuAnchor(),
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    state.snapshot.marketItems.forEach { m ->
                        DropdownMenuItem(
                            text = { Text("${m.name} (${toFaNum(m.price)})") },
                            onClick = {
                                assetId = m.id
                                expanded = false
                            },
                        )
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("مقدار / گرم / عدد") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f),
                )
                AccentGradientButton(
                    text = "افزودن",
                    icon = Icons.Rounded.Add,
                    onClick = {
                        onAdd(assetId, amount)
                        amount = ""
                    },
                )
            }
        }
    }
}

@Composable
private fun SplitGroupSection(
    state: HamrahUiState,
    onAddExpense: (String, String, String) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onAddMember: (String) -> Unit,
    onSendToComms: (String) -> Unit,
) {
    val group = state.snapshot.splitGroups.firstOrNull() ?: return
    val extras = LocalHamrahExtras.current
    var expTitle by remember { mutableStateOf("") }
    var expAmount by remember { mutableStateOf("") }
    var payer by remember { mutableStateOf(group.members.firstOrNull() ?: "") }
    var newMember by remember { mutableStateOf("") }

    val total = group.expenses.sumOf { it.amount }
    val memberCount = group.members.size.coerceAtLeast(1)
    val share = (total.toDouble() / memberCount).roundToLong()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlassCard {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("دنگ‌شمار هوشمند — ${group.name}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = newMember,
                        onValueChange = { newMember = it },
                        label = { Text("افزودن عضو جدید") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f),
                    )
                    AccentGradientButton(
                        text = "عضو",
                        icon = Icons.Rounded.Add,
                        onClick = {
                            onAddMember(newMember)
                            newMember = ""
                        },
                    )
                }
                OutlinedTextField(
                    value = expTitle,
                    onValueChange = { expTitle = it },
                    label = { Text("عنوان هزینه") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = expAmount,
                    onValueChange = { expAmount = it },
                    label = { Text("مبلغ (تومان)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    group.members.forEach { m ->
                        PillChip(label = m, selected = payer == m, onClick = { payer = m })
                    }
                }
                AccentGradientButton(
                    text = "ثبت هزینه گروهی",
                    icon = Icons.Rounded.Add,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onAddExpense(expTitle, expAmount, payer.ifBlank { group.members.firstOrNull() ?: "عضو" })
                        expTitle = ""
                        expAmount = ""
                    },
                )
            }
        }

        // Settlement summary
        GlassCard(containerColor = GainGreen.copy(alpha = 0.14f)) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    "جمع کل: ${toFaNum(total)} تومان • سهم هر نفر: ${toFaNum(share)} تومان",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = GainGreen,
                )
                group.members.forEach { member ->
                    val paid = group.expenses.filter { it.paidBy == member }.sumOf { it.amount }
                    val diff = paid - share
                    val status = when {
                        diff > 0 -> "طلبکار ${toFaNum(diff)} تومان"
                        diff < 0 -> "بدهکار ${toFaNum(-diff)} تومان"
                        else -> "تسویه کامل"
                    }
                    Text(
                        "• $member: پرداختی ${toFaNum(paid)} — $status",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Spacer(Modifier.height(4.dp))
                AccentGradientButton(
                    text = "ارسال گزارش دنگ به پیام‌رسان",
                    icon = Icons.Rounded.Send,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        val details = group.members.joinToString("\n") { m ->
                            val diff = group.expenses.filter { it.paidBy == m }.sumOf { it.amount } - share
                            "• $m: ${if (diff >= 0) "طلبکار ${toFaNum(diff)}" else "بدهکار ${toFaNum(-diff)}"} تومان"
                        }
                        onSendToComms("گزارش دنگ ${group.name}\nجمع کل: ${toFaNum(total)} تومان\nسهم هر نفر: ${toFaNum(share)} تومان\n\n$details")
                    },
                )
            }
        }

        group.expenses.forEach { e ->
            GlassCard(contentPadding = 12.dp, cornerRadius = 16.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(e.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("پرداخت‌کننده: ${e.paidBy}", style = MaterialTheme.typography.bodySmall, color = extras.subtleText)
                    }
                    Text("${toFaNum(e.amount)} تومان", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold)
                    IconButton(onClick = { onDeleteExpense(e.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف هزینه", modifier = Modifier.size(18.dp), tint = LossRose)
                    }
                }
            }
        }
    }
}
