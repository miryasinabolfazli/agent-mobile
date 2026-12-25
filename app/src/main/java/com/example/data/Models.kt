package com.example.data

import com.squareup.moshi.JsonClass

enum class AppTab(val id: String, val labelFa: String, val shortLabelFa: String) {
    DASHBOARD("dashboard", "داشبورد", "خانه"),
    MARKET("market", "بازار و طلافروشی", "بازار و طلا"),
    WIDGET("widget", "ویجت و Standby", "ویجت"),
    FINANCE("finance", "مالی و دنگ‌شمار", "مالی"),
    CHECKS("checks", "چک‌یار و پیامک", "چک‌یار"),
    INSTALLMENTS("installments", "اقساط و یادآوری", "اقساط"),
    INVOICE("invoice", "فاکتورساز رسمی", "فاکتور"),
    COMMS("comms", "مرکز ارتباطات", "ارتباطات"),
    PRODUCTIVITY("productivity", "بهره‌وری و ابزارها", "بهره‌وری"),
    SETTINGS("settings", "تنظیمات و امنیت", "تنظیمات"),
}

@JsonClass(generateAdapter = true)
data class AppPrefs(
    val darkTheme: Boolean = true,
    val amoled: Boolean = false,
    val accentId: String = "indigo",
    val fontSizeId: String = "md",
    val hapticEnabled: Boolean = true,
    val privacyMode: Boolean = false,
    val pinEnabled: Boolean = false,
    val pinCode: String = "",
    val autoRefreshSec: Int = 60,
    val monthlyBudget: Long = 25_000_000L,
    val pinnedLiveIds: List<String> = listOf("usd", "gold18"),
)

@JsonClass(generateAdapter = true)
data class MarketItem(
    val id: String,
    val name: String,
    val symbol: String,
    val category: String,
    val unit: String,
    val price: Long,
    val change: Double,
    val spark: List<Long>,
)

@JsonClass(generateAdapter = true)
data class PriceAlert(
    val id: String,
    val assetId: String,
    val condition: String, // "above" | "below"
    val target: Long,
)

@JsonClass(generateAdapter = true)
data class TransactionItem(
    val id: String,
    val title: String,
    val amount: Long,
    val type: String, // "income" | "expense"
    val category: String,
    val date: String,
)

@JsonClass(generateAdapter = true)
data class PortfolioItem(
    val id: String,
    val assetId: String,
    val amount: Double,
)

@JsonClass(generateAdapter = true)
data class SplitExpense(
    val id: String,
    val title: String,
    val amount: Long,
    val paidBy: String,
)

@JsonClass(generateAdapter = true)
data class SplitGroup(
    val id: String,
    val name: String,
    val members: List<String>,
    val expenses: List<SplitExpense>,
)

@JsonClass(generateAdapter = true)
data class CheckItem(
    val id: String,
    val sayadiId: String,
    val title: String,
    val amount: Long,
    val type: String, // "payable" | "receivable"
    val dueDate: String,
    val status: String, // "pending" | "passed"
    val bank: String,
)

@JsonClass(generateAdapter = true)
data class InstallmentItem(
    val id: String,
    val title: String,
    val amount: Long,
    val totalCount: Int,
    val paidCount: Int,
    val nextDue: String,
)

@JsonClass(generateAdapter = true)
data class ReminderItem(
    val id: String,
    val title: String,
    val date: String,
    val time: String,
    val repeat: String,
    val done: Boolean,
)

@JsonClass(generateAdapter = true)
data class InvoiceLine(
    val title: String,
    val qty: Int,
    val price: Long,
)

@JsonClass(generateAdapter = true)
data class InvoiceItem(
    val id: String,
    val number: String,
    val customer: String,
    val date: String,
    val total: Long,
    val status: String,
    val items: List<InvoiceLine>,
)

@JsonClass(generateAdapter = true)
data class ContactItem(
    val id: String,
    val name: String,
    val category: String,
    val phone: String,
    val email: String,
    val handle: String,
)

@JsonClass(generateAdapter = true)
data class MessageTemplate(
    val id: String,
    val title: String,
    val body: String,
)

@JsonClass(generateAdapter = true)
data class TaskItem(
    val id: String,
    val title: String,
    val category: String,
    val priority: String,
    val done: Boolean,
)

@JsonClass(generateAdapter = true)
data class NoteItem(
    val id: String,
    val title: String,
    val content: String,
    val pinned: Boolean,
)

@JsonClass(generateAdapter = true)
data class HabitItem(
    val id: String,
    val title: String,
    val streak: Int,
    val doneToday: Boolean,
)

@JsonClass(generateAdapter = true)
data class AppSnapshot(
    val prefs: AppPrefs = AppPrefs(),
    val marketItems: List<MarketItem> = SeedData.defaultMarketItems(),
    val priceAlerts: List<PriceAlert> = SeedData.defaultAlerts(),
    val transactions: List<TransactionItem> = SeedData.defaultTransactions(),
    val portfolio: List<PortfolioItem> = SeedData.defaultPortfolio(),
    val splitGroups: List<SplitGroup> = SeedData.defaultSplitGroups(),
    val checks: List<CheckItem> = SeedData.defaultChecks(),
    val installments: List<InstallmentItem> = SeedData.defaultInstallments(),
    val reminders: List<ReminderItem> = SeedData.defaultReminders(),
    val invoices: List<InvoiceItem> = SeedData.defaultInvoices(),
    val contacts: List<ContactItem> = SeedData.defaultContacts(),
    val templates: List<MessageTemplate> = SeedData.defaultTemplates(),
    val tasks: List<TaskItem> = SeedData.defaultTasks(),
    val notes: List<NoteItem> = SeedData.defaultNotes(),
    val habits: List<HabitItem> = SeedData.defaultHabits(),
    val pomodoroSessions: Int = 2,
)
