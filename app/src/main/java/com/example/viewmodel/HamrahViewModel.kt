package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.AppPrefs
import com.example.data.AppSnapshot
import com.example.data.AppTab
import com.example.data.CheckItem
import com.example.data.HamrahRepository
import com.example.data.HabitItem
import com.example.data.InstallmentItem
import com.example.data.InvoiceItem
import com.example.data.InvoiceLine
import com.example.data.MarketItem
import com.example.data.NoteItem
import com.example.data.PortfolioItem
import com.example.data.PriceAlert
import com.example.data.ReminderItem
import com.example.data.SplitExpense
import com.example.data.TaskItem
import com.example.data.TransactionItem
import com.example.util.currentJalaliDate
import com.example.util.formatClockNow
import com.example.util.parseBankSms
import com.example.util.playChimeBeep
import com.example.util.toEnDigits
import com.example.util.toFaNum
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToLong
import kotlin.random.Random

data class ToastEvent(val id: Long, val message: String, val isError: Boolean = false)

data class SmartNotif(val id: String, val text: String, val targetTab: AppTab)

data class HamrahUiState(
    val loaded: Boolean = false,
    val snapshot: AppSnapshot = AppSnapshot(),
    val activeTab: AppTab = AppTab.DASHBOARD,
    val tabHistory: List<AppTab> = emptyList(),
    val liveTime: String = formatClockNow(),
    val liveDate: String = currentJalaliDate().formattedLong(),
    val shortDate: String = currentJalaliDate().formattedShort(),
    val lastUpdated: String = formatClockNow(),
    val isSyncing: Boolean = false,
    val syncOnline: Boolean = false,
    val countdownSec: Int = 60,
    val priceFlash: Map<String, Int> = emptyMap(), // 1 = up, -1 = down
    val unlocked: Boolean = true,
    val draftCommMessage: String = "",
    val pomodoroSec: Int = 25 * 60,
    val pomodoroRunning: Boolean = false,
    val toast: ToastEvent? = null,
) {
    val marketMap: Map<String, MarketItem> get() = snapshot.marketItems.associateBy { it.id }
    val usdPrice: Long get() = marketMap["usd"]?.price ?: 291_700L
    val gold18Price: Long get() = marketMap["gold18"]?.price ?: 25_680_000L

    val incomeTotal: Long
        get() = snapshot.transactions.filter { it.type == "income" }.sumOf { it.amount }
    val expenseTotal: Long
        get() = snapshot.transactions.filter { it.type == "expense" }.sumOf { it.amount }
    val balance: Long get() = incomeTotal - expenseTotal

    val portfolioTotal: Long
        get() = snapshot.portfolio.sumOf { pf ->
            val m = marketMap[pf.assetId] ?: return@sumOf 0L
            val unitToman = if (m.unit == "دلار") m.price * usdPrice else m.price
            (unitToman * pf.amount).roundToLong()
        }

    val pendingChecksCount: Int
        get() = snapshot.checks.count { it.status == "pending" }

    val activeLoansCount: Int
        get() = snapshot.installments.count { it.paidCount < it.totalCount }

    val productivityScore: Int
        get() {
            val tTotal = snapshot.tasks.size.coerceAtLeast(1)
            val tDone = snapshot.tasks.count { it.done }
            val hTotal = snapshot.habits.size.coerceAtLeast(1)
            val hDone = snapshot.habits.count { it.doneToday }
            val budgetScore = if (expenseTotal <= snapshot.prefs.monthlyBudget.coerceAtLeast(1L)) 25 else 10
            return ((tDone.toDouble() / tTotal) * 40 + (hDone.toDouble() / hTotal) * 35 + budgetScore)
                .roundToLong()
                .toInt()
                .coerceIn(0, 100)
        }

    val smartNotifications: List<SmartNotif>
        get() {
            val out = mutableListOf<SmartNotif>()
            snapshot.priceAlerts.forEach { a ->
                val m = marketMap[a.assetId] ?: return@forEach
                val hit = (a.condition == "above" && m.price >= a.target) ||
                    (a.condition == "below" && m.price <= a.target)
                if (hit) {
                    out += SmartNotif("hit_${a.id}", "هشدار قیمت فعال شد: ${m.name} (${toFaNum(m.price)})", AppTab.MARKET)
                }
            }
            snapshot.checks.filter { it.status == "pending" }.forEach { c ->
                out += SmartNotif(c.id, "چک صیادی «${c.title}» سررسید ${c.dueDate}", AppTab.CHECKS)
            }
            snapshot.installments.filter { it.paidCount < it.totalCount }.forEach { ln ->
                out += SmartNotif(ln.id, "قسط «${ln.title}» سررسید ${ln.nextDue}", AppTab.INSTALLMENTS)
            }
            snapshot.tasks.filter { !it.done }.take(2).forEach { t ->
                out += SmartNotif(t.id, "کار در انتظار: ${t.title}", AppTab.PRODUCTIVITY)
            }
            return out
        }

    fun buildLiveBoardText(): String {
        val lines = snapshot.marketItems.take(14).joinToString("\n") { m ->
            val sign = if (m.change >= 0) "+" else ""
            "• ${m.name}: ${toFaNum(m.price)} ${m.unit} ($sign${m.change}%)"
        }
        return "گزارش قیمت زنده بازار ($liveDate - ساعت $lastUpdated)\n\n$lines\n\n— همراه هوشمند"
    }
}

class HamrahViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HamrahRepository(AppDatabase.getInstance(application).appStateDao())

    private val _uiState = MutableStateFlow(HamrahUiState())
    val uiState: StateFlow<HamrahUiState> = _uiState.asStateFlow()

    private var pomodoroJob: Job? = null
    private var flashJob: Job? = null

    init {
        viewModelScope.launch {
            val initial = repository.loadOnce()
            _uiState.update {
                it.copy(
                    loaded = true,
                    snapshot = initial,
                    unlocked = !initial.prefs.pinEnabled || initial.prefs.pinCode.length != 4,
                    countdownSec = initial.prefs.autoRefreshSec,
                )
            }
            syncLivePrices(silent = true)
        }

        // Live clock & auto-refresh ticker
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val nowClock = formatClockNow()
                val jalali = currentJalaliDate()
                var shouldSync = false
                _uiState.update { s ->
                    val autoSec = s.snapshot.prefs.autoRefreshSec
                    val nextCountdown = if (autoSec > 0 && s.loaded && !s.isSyncing) {
                        if (s.countdownSec <= 1) {
                            shouldSync = true
                            autoSec
                        } else {
                            s.countdownSec - 1
                        }
                    } else 0
                    s.copy(
                        liveTime = nowClock,
                        liveDate = jalali.formattedLong(),
                        shortDate = jalali.formattedShort(),
                        countdownSec = nextCountdown,
                    )
                }
                if (shouldSync) syncLivePrices(silent = true)
            }
        }
    }

    private fun updateSnapshot(transform: (AppSnapshot) -> AppSnapshot) {
        val next = transform(_uiState.value.snapshot)
        _uiState.update { it.copy(snapshot = next) }
        viewModelScope.launch { repository.save(next) }
    }

    fun showToast(message: String, isError: Boolean = false) {
        val event = ToastEvent(System.currentTimeMillis(), message, isError)
        _uiState.update { it.copy(toast = event) }
        viewModelScope.launch {
            delay(2800L)
            _uiState.update { if (it.toast?.id == event.id) it.copy(toast = null) else it }
        }
    }

    fun dismissToast() {
        _uiState.update { it.copy(toast = null) }
    }

    // ---- Navigation ----
    fun navigateTo(tab: AppTab) {
        _uiState.update { s ->
            if (s.activeTab == tab) s
            else s.copy(activeTab = tab, tabHistory = (s.tabHistory + s.activeTab).takeLast(12))
        }
    }

    fun navigateBack(): Boolean {
        val cur = _uiState.value
        return when {
            cur.tabHistory.isNotEmpty() -> {
                val prev = cur.tabHistory.last()
                _uiState.update { it.copy(activeTab = prev, tabHistory = it.tabHistory.dropLast(1)) }
                true
            }
            cur.activeTab != AppTab.DASHBOARD -> {
                _uiState.update { it.copy(activeTab = AppTab.DASHBOARD) }
                true
            }
            else -> false
        }
    }

    fun sendToComms(message: String) {
        _uiState.update {
            it.copy(
                draftCommMessage = message,
                tabHistory = (it.tabHistory + it.activeTab).takeLast(12),
                activeTab = AppTab.COMMS,
            )
        }
        showToast("متن به مرکز ارتباطات منتقل شد")
    }

    fun clearDraftComm() {
        _uiState.update { it.copy(draftCommMessage = "") }
    }

    // ---- Security / Prefs ----
    fun tryUnlockPin(pin: String): Boolean {
        val expected = _uiState.value.snapshot.prefs.pinCode
        return if (pin == expected) {
            _uiState.update { it.copy(unlocked = true) }
            true
        } else false
    }

    fun updatePrefs(transform: (AppPrefs) -> AppPrefs) {
        updateSnapshot { it.copy(prefs = transform(it.prefs)) }
    }

    fun setAutoRefreshSec(seconds: Int) {
        updatePrefs { it.copy(autoRefreshSec = seconds) }
        _uiState.update { it.copy(countdownSec = seconds) }
    }

    fun togglePrivacyMode() {
        updatePrefs { it.copy(privacyMode = !it.privacyMode) }
    }

    fun toggleTheme() {
        updatePrefs { it.copy(darkTheme = !it.darkTheme) }
    }

    fun enablePin(pin: String) {
        val clean = toEnDigits(pin).filter { it.isDigit() }
        if (clean.length != 4) {
            showToast("رمز باید دقیقاً ۴ رقم باشد", isError = true)
            return
        }
        updatePrefs { it.copy(pinEnabled = true, pinCode = clean) }
        showToast("قفل ۴ رقمی PIN فعال شد")
    }

    fun disablePin() {
        updatePrefs { it.copy(pinEnabled = false, pinCode = "") }
        _uiState.update { it.copy(unlocked = true) }
        showToast("قفل امنیتی غیرفعال شد")
    }

    fun lockNow() {
        if (_uiState.value.snapshot.prefs.pinEnabled) {
            _uiState.update { it.copy(unlocked = false) }
        }
    }

    fun exportBackupJson(): String = repository.exportJson(_uiState.value.snapshot)

    fun importBackupJson(json: String): Boolean {
        val parsed = repository.importJson(json) ?: run {
            showToast("فایل پشتیبان نامعتبر است", isError = true)
            return false
        }
        updateSnapshot { parsed }
        showToast("اطلاعات پشتیبان با موفقیت بازیابی شد")
        return true
    }

    fun resetAllData() {
        viewModelScope.launch {
            val fresh = repository.resetAll()
            _uiState.update { it.copy(snapshot = fresh, unlocked = true) }
            showToast("حافظه برنامه بازنشانی شد")
        }
    }

    // ---- Live Market ----
    fun syncLivePrices(silent: Boolean = false) {
        if (_uiState.value.isSyncing) return
        _uiState.update { it.copy(isSyncing = true) }
        viewModelScope.launch {
            val result = repository.fetchLiveQuotes()
            val flashes = mutableMapOf<String, Int>()
            updateSnapshot { prev ->
                val curUsd = prev.marketItems.firstOrNull { it.id == "usd" }?.price ?: 291_700L
                val usdtLive = result.usdtIrtToman
                val usdAnchor = when {
                    usdtLive != null && usdtLive > 10_000L -> (usdtLive * 1.0017).roundToLong()
                    !result.gotOnline -> {
                        val drift = (Random.nextDouble() - 0.48) * 0.0025
                        (curUsd * (1.0 + drift)).roundToLong().coerceAtLeast(10_000L)
                    }
                    else -> curUsd
                }
                val usdRatio = if (curUsd > 0) usdAnchor.toDouble() / curUsd.toDouble() else 1.0
                val fx = result.fxRates

                val updatedItems = prev.marketItems.map { item ->
                    val nextPrice = when {
                        item.id == "usdt" && usdtLive != null -> usdtLive
                        item.id == "usd" -> usdAnchor
                        item.id == "eur" && fx["EUR"] != null -> (usdAnchor / fx["EUR"]!!).roundToLong()
                        item.id == "gbp" && fx["GBP"] != null -> (usdAnchor / fx["GBP"]!!).roundToLong()
                        item.id == "aed" && fx["AED"] != null -> (usdAnchor / fx["AED"]!!).roundToLong()
                        item.id == "try" && fx["TRY"] != null -> (usdAnchor / fx["TRY"]!!).roundToLong()
                        item.id == "btc" && result.btcUsd != null -> result.btcUsd
                        !result.gotOnline -> {
                            val localDrift = (Random.nextDouble() - 0.48) * 0.003
                            (item.price * usdRatio * (1.0 + localDrift)).roundToLong().coerceAtLeast(100L)
                        }
                        else -> item.price
                    }
                    if (nextPrice != item.price && item.price > 0) {
                        flashes[item.id] = if (nextPrice > item.price) 1 else -1
                        val deltaPct = ((nextPrice - item.price).toDouble() / item.price.toDouble()) * 100.0
                        val nextChange = ((item.change + deltaPct) * 100.0).roundToLong() / 100.0
                        item.copy(
                            price = nextPrice,
                            change = nextChange,
                            spark = (item.spark.takeLast(5) + nextPrice),
                        )
                    } else item
                }
                prev.copy(marketItems = updatedItems)
            }
            _uiState.update {
                it.copy(
                    isSyncing = false,
                    syncOnline = result.gotOnline,
                    lastUpdated = formatClockNow(),
                    countdownSec = it.snapshot.prefs.autoRefreshSec,
                    priceFlash = flashes,
                )
            }
            flashJob?.cancel()
            flashJob = viewModelScope.launch {
                delay(1200L)
                _uiState.update { it.copy(priceFlash = emptyMap()) }
            }
            if (!silent) {
                showToast(if (result.gotOnline) "نرخ‌های زنده آنلاین بروزرسانی شد" else "نرخ‌های زنده کالیبره و بروزرسانی شد")
            }
        }
    }

    fun calibrateMarketByUsd(rawInput: String) {
        val clean = toEnDigits(rawInput).replace(",", "").replace("٬", "").trim()
        val newUsd = clean.toLongOrNull()
        if (newUsd == null || newUsd < 10_000L) {
            showToast("نرخ معتبر دلار وارد کنید", isError = true)
            return
        }
        val curUsd = _uiState.value.usdPrice
        val ratio = if (curUsd > 0) newUsd.toDouble() / curUsd.toDouble() else 1.0
        val flashes = mutableMapOf<String, Int>()
        updateSnapshot { prev ->
            prev.copy(
                marketItems = prev.marketItems.map { item ->
                    if (item.unit != "تومان") item
                    else {
                        val nextPrice = if (item.id == "usd") newUsd else (item.price * ratio).roundToLong()
                        if (nextPrice != item.price) flashes[item.id] = if (nextPrice > item.price) 1 else -1
                        item.copy(price = nextPrice, spark = item.spark.takeLast(5) + nextPrice)
                    }
                }
            )
        }
        _uiState.update { it.copy(lastUpdated = formatClockNow(), priceFlash = flashes) }
        flashJob?.cancel()
        flashJob = viewModelScope.launch {
            delay(1200L)
            _uiState.update { it.copy(priceFlash = emptyMap()) }
        }
        showToast("کل بازار با دلار ${toFaNum(newUsd)} تومان همگام شد")
    }

    fun togglePinLiveItem(assetId: String) {
        val cur = _uiState.value.snapshot.prefs.pinnedLiveIds
        if (cur.contains(assetId)) {
            if (cur.size <= 1) {
                showToast("حداقل ۱ ارز باید سنجاق بماند", isError = true)
                return
            }
            updatePrefs { it.copy(pinnedLiveIds = cur - assetId) }
        } else {
            if (cur.size >= 3) {
                showToast("حداکثر ۳ ارز قابل سنجاق در هدر است", isError = true)
                return
            }
            updatePrefs { it.copy(pinnedLiveIds = cur + assetId) }
        }
    }

    // ---- Price Alerts ----
    fun addPriceAlert(assetId: String, condition: String, targetRaw: String) {
        val target = toEnDigits(targetRaw).replace(",", "").replace("٬", "").toLongOrNull()
        if (target == null || target <= 0L) {
            showToast("قیمت هدف معتبر وارد کنید", isError = true)
            return
        }
        val alert = PriceAlert("pa_${System.currentTimeMillis()}", assetId, condition, target)
        updateSnapshot { it.copy(priceAlerts = listOf(alert) + it.priceAlerts) }
        showToast("هشدار قیمت ثبت شد")
    }

    fun deletePriceAlert(id: String) {
        updateSnapshot { it.copy(priceAlerts = it.priceAlerts.filterNot { a -> a.id == id }) }
    }

    // ---- Finance / Portfolio / Split ----
    fun addTransaction(title: String, amountRaw: String, type: String, category: String) {
        val amount = toEnDigits(amountRaw).replace(",", "").replace("٬", "").toLongOrNull()
        if (title.isBlank() || amount == null || amount <= 0L) {
            showToast("عنوان و مبلغ معتبر وارد کنید", isError = true)
            return
        }
        val tx = TransactionItem(
            id = "tx_${System.currentTimeMillis()}",
            title = title.trim(),
            amount = amount,
            type = type,
            category = category,
            date = _uiState.value.shortDate,
        )
        updateSnapshot { it.copy(transactions = listOf(tx) + it.transactions) }
        showToast("تراکنش ثبت شد")
    }

    fun deleteTransaction(id: String) {
        updateSnapshot { it.copy(transactions = it.transactions.filterNot { t -> t.id == id }) }
    }

    fun addPortfolioItem(assetId: String, amountRaw: String) {
        val qty = toEnDigits(amountRaw).replace("٫", ".").toDoubleOrNull()
        if (qty == null || qty <= 0.0) {
            showToast("مقدار معتبر وارد کنید", isError = true)
            return
        }
        val item = PortfolioItem("pf_${System.currentTimeMillis()}", assetId, qty)
        updateSnapshot { it.copy(portfolio = it.portfolio + item) }
        showToast("دارایی به پرتفوی اضافه شد")
    }

    fun deletePortfolioItem(id: String) {
        updateSnapshot { it.copy(portfolio = it.portfolio.filterNot { p -> p.id == id }) }
    }

    fun addSplitExpense(title: String, amountRaw: String, paidBy: String) {
        val amount = toEnDigits(amountRaw).replace(",", "").replace("٬", "").toLongOrNull()
        if (title.isBlank() || amount == null || amount <= 0L) {
            showToast("عنوان و مبلغ معتبر وارد کنید", isError = true)
            return
        }
        updateSnapshot { prev ->
            if (prev.splitGroups.isEmpty()) return@updateSnapshot prev
            val g0 = prev.splitGroups.first()
            val updated = g0.copy(expenses = listOf(SplitExpense("se_${System.currentTimeMillis()}", title.trim(), amount, paidBy)) + g0.expenses)
            prev.copy(splitGroups = listOf(updated) + prev.splitGroups.drop(1))
        }
        showToast("هزینه گروهی ثبت شد")
    }

    fun deleteSplitExpense(expenseId: String) {
        updateSnapshot { prev ->
            if (prev.splitGroups.isEmpty()) return@updateSnapshot prev
            val g0 = prev.splitGroups.first()
            val updated = g0.copy(expenses = g0.expenses.filterNot { it.id == expenseId })
            prev.copy(splitGroups = listOf(updated) + prev.splitGroups.drop(1))
        }
    }

    fun addSplitMember(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        updateSnapshot { prev ->
            if (prev.splitGroups.isEmpty()) return@updateSnapshot prev
            val g0 = prev.splitGroups.first()
            if (g0.members.contains(clean)) return@updateSnapshot prev
            val updated = g0.copy(members = g0.members + clean)
            prev.copy(splitGroups = listOf(updated) + prev.splitGroups.drop(1))
        }
    }

    // ---- Checks & Bank SMS ----
    fun addCheck(title: String, amountRaw: String, dueDate: String, type: String, sayadiRaw: String, bank: String) {
        val amount = toEnDigits(amountRaw).replace(",", "").replace("٬", "").toLongOrNull()
        if (title.isBlank() || amount == null || amount <= 0L) {
            showToast("مشخصات چک را کامل وارد کنید", isError = true)
            return
        }
        val sid = toEnDigits(sayadiRaw).filter { it.isDigit() }.ifBlank {
            (4000_0000_0000_0000L + Random.nextLong(9000_0000_0000_000L)).toString()
        }
        val check = CheckItem(
            id = "ch_${System.currentTimeMillis()}",
            sayadiId = sid,
            title = title.trim(),
            amount = amount,
            type = type,
            dueDate = dueDate.ifBlank { _uiState.value.shortDate },
            status = "pending",
            bank = bank.ifBlank { "ملت" },
        )
        updateSnapshot { it.copy(checks = listOf(check) + it.checks) }
        showToast("چک صیادی ثبت شد")
    }

    fun markCheckPassed(check: CheckItem) {
        if (check.status == "passed") return
        val tx = TransactionItem(
            id = "chtx_${System.currentTimeMillis()}",
            title = "پاس شدن چک ${check.title}",
            amount = check.amount,
            type = if (check.type == "receivable") "income" else "expense",
            category = "چک",
            date = _uiState.value.shortDate,
        )
        updateSnapshot { prev ->
            prev.copy(
                checks = prev.checks.map { if (it.id == check.id) it.copy(status = "passed") else it },
                transactions = listOf(tx) + prev.transactions,
            )
        }
        showToast("چک پاس شد و در تراکنش‌های مالی ثبت گردید")
    }

    fun deleteCheck(id: String) {
        updateSnapshot { it.copy(checks = it.checks.filterNot { c -> c.id == id }) }
    }

    fun parseAndSaveBankSms(raw: String): Boolean {
        val parsed = parseBankSms(raw) ?: run {
            showToast("مبلغ معتبری در متن پیامک شناسایی نشد", isError = true)
            return false
        }
        val type = if (parsed.isIncome) "income" else "expense"
        val label = if (parsed.isIncome) "واریز" else "برداشت"
        val tx = TransactionItem(
            id = "sms_${System.currentTimeMillis()}",
            title = "پیامک ${parsed.bankName} ($label)",
            amount = parsed.amountToman,
            type = type,
            category = "بانکی",
            date = _uiState.value.shortDate,
        )
        updateSnapshot { it.copy(transactions = listOf(tx) + it.transactions) }
        showToast("پیامک $label به مبلغ ${toFaNum(parsed.amountToman)} تومان ثبت شد")
        return true
    }

    // ---- Installments & Reminders ----
    fun addInstallment(title: String, amountRaw: String, totalCountRaw: String, nextDue: String) {
        val amount = toEnDigits(amountRaw).replace(",", "").replace("٬", "").toLongOrNull()
        val total = toEnDigits(totalCountRaw).toIntOrNull()?.coerceIn(1, 360) ?: 12
        if (title.isBlank() || amount == null || amount <= 0L) {
            showToast("نام وام و مبلغ قسط را وارد کنید", isError = true)
            return
        }
        val loan = InstallmentItem(
            id = "in_${System.currentTimeMillis()}",
            title = title.trim(),
            amount = amount,
            totalCount = total,
            paidCount = 0,
            nextDue = nextDue.ifBlank { _uiState.value.shortDate },
        )
        updateSnapshot { it.copy(installments = listOf(loan) + it.installments) }
        showToast("وام جدید ثبت شد")
    }

    fun payInstallment(loan: InstallmentItem) {
        if (loan.paidCount >= loan.totalCount) return
        val tx = TransactionItem(
            id = "lntx_${System.currentTimeMillis()}",
            title = "پرداخت قسط ${loan.title}",
            amount = loan.amount,
            type = "expense",
            category = "اقساط",
            date = _uiState.value.shortDate,
        )
        updateSnapshot { prev ->
            prev.copy(
                installments = prev.installments.map { if (it.id == loan.id) it.copy(paidCount = it.paidCount + 1) else it },
                transactions = listOf(tx) + prev.transactions,
            )
        }
        showToast("قسط پرداخت و در مالی ثبت شد")
    }

    fun deleteInstallment(id: String) {
        updateSnapshot { it.copy(installments = it.installments.filterNot { ln -> ln.id == id }) }
    }

    fun addReminder(title: String, date: String, time: String, repeat: String) {
        if (title.isBlank()) {
            showToast("عنوان یادآور را وارد کنید", isError = true)
            return
        }
        val r = ReminderItem(
            id = "rm_${System.currentTimeMillis()}",
            title = title.trim(),
            date = date.ifBlank { _uiState.value.shortDate },
            time = time.ifBlank { "۱۰:۰۰" },
            repeat = repeat,
            done = false,
        )
        updateSnapshot { it.copy(reminders = listOf(r) + it.reminders) }
        showToast("یادآور ثبت شد")
    }

    fun toggleReminder(id: String) {
        updateSnapshot { prev ->
            prev.copy(reminders = prev.reminders.map { if (it.id == id) it.copy(done = !it.done) else it })
        }
    }

    fun deleteReminder(id: String) {
        updateSnapshot { it.copy(reminders = it.reminders.filterNot { r -> r.id == id }) }
    }

    // ---- Invoices ----
    fun saveInvoice(customer: String, lines: List<InvoiceLine>, total: Long) {
        val num = "${_uiState.value.shortDate.take(4)}-${100 + _uiState.value.snapshot.invoices.size + 1}"
        val inv = InvoiceItem(
            id = "inv_${System.currentTimeMillis()}",
            number = num,
            customer = customer.ifBlank { "مشتری گرامی" },
            date = _uiState.value.shortDate,
            total = total,
            status = "ثبت‌شده",
            items = lines,
        )
        updateSnapshot { it.copy(invoices = listOf(inv) + it.invoices) }
        showToast("فاکتور شماره $num ذخیره شد")
    }

    // ---- Tasks / Notes / Habits / Pomodoro ----
    fun addTask(title: String, category: String = "شخصی", priority: String = "متوسط") {
        if (title.isBlank()) return
        val task = TaskItem("t_${System.currentTimeMillis()}", title.trim(), category, priority, false)
        updateSnapshot { it.copy(tasks = listOf(task) + it.tasks) }
    }

    fun toggleTask(id: String) {
        updateSnapshot { prev ->
            prev.copy(tasks = prev.tasks.map { if (it.id == id) it.copy(done = !it.done) else it })
        }
    }

    fun deleteTask(id: String) {
        updateSnapshot { it.copy(tasks = it.tasks.filterNot { t -> t.id == id }) }
    }

    fun addNote(title: String, content: String) {
        if (title.isBlank() && content.isBlank()) return
        val note = NoteItem("n_${System.currentTimeMillis()}", title.ifBlank { "یادداشت" }, content.trim(), false)
        updateSnapshot { it.copy(notes = listOf(note) + it.notes) }
        showToast("یادداشت ذخیره شد")
    }

    fun toggleNotePin(id: String) {
        updateSnapshot { prev ->
            prev.copy(notes = prev.notes.map { if (it.id == id) it.copy(pinned = !it.pinned) else it }.sortedByDescending { it.pinned })
        }
    }

    fun deleteNote(id: String) {
        updateSnapshot { it.copy(notes = it.notes.filterNot { n -> n.id == id }) }
    }

    fun addHabit(title: String) {
        if (title.isBlank()) return
        val h = HabitItem("hb_${System.currentTimeMillis()}", title.trim(), 1, false)
        updateSnapshot { it.copy(habits = it.habits + h) }
    }

    fun toggleHabit(id: String) {
        updateSnapshot { prev ->
            prev.copy(
                habits = prev.habits.map { h ->
                    if (h.id != id) h
                    else {
                        val nextDone = !h.doneToday
                        val nextStreak = if (nextDone) h.streak + 1 else (h.streak - 1).coerceAtLeast(0)
                        h.copy(doneToday = nextDone, streak = nextStreak)
                    }
                }
            )
        }
    }

    fun deleteHabit(id: String) {
        updateSnapshot { it.copy(habits = it.habits.filterNot { h -> h.id == id }) }
    }

    fun togglePomodoro() {
        val running = _uiState.value.pomodoroRunning
        if (running) {
            pomodoroJob?.cancel()
            _uiState.update { it.copy(pomodoroRunning = false) }
        } else {
            _uiState.update { it.copy(pomodoroRunning = true) }
            pomodoroJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    var finished = false
                    _uiState.update { s ->
                        if (s.pomodoroSec <= 1) {
                            finished = true
                            s.copy(pomodoroRunning = false, pomodoroSec = 25 * 60)
                        } else {
                            s.copy(pomodoroSec = s.pomodoroSec - 1)
                        }
                    }
                    if (finished) {
                        playChimeBeep()
                        updateSnapshot { it.copy(pomodoroSessions = it.pomodoroSessions + 1) }
                        showToast("جلسه تمرکز پومودورو با موفقیت تمام شد!")
                        break
                    }
                }
            }
        }
    }

    fun resetPomodoro(minutes: Int = 25) {
        pomodoroJob?.cancel()
        _uiState.update { it.copy(pomodoroRunning = false, pomodoroSec = minutes * 60) }
    }
}
