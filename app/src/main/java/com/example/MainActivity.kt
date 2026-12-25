package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppTab
import com.example.ui.screens.ChecksSmsScreen
import com.example.ui.screens.CommsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FinanceScreen
import com.example.ui.screens.InstallmentsScreen
import com.example.ui.screens.InvoiceScreen
import com.example.ui.screens.LivePricesModal
import com.example.ui.screens.MarketScreen
import com.example.ui.screens.NotificationsDialog
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.ProductivityScreen
import com.example.ui.screens.QuickSearchDialog
import com.example.ui.screens.SettingsSecurityScreen
import com.example.ui.screens.SmartSummaryDialog
import com.example.ui.screens.StandbyOverlay
import com.example.ui.screens.WidgetStandbyScreen
import com.example.ui.theme.AccentOption
import com.example.ui.theme.FontSizeOption
import com.example.ui.theme.GainGreen
import com.example.ui.theme.HamrahTheme
import com.example.ui.theme.LocalHamrahExtras
import com.example.ui.theme.LossRose
import com.example.util.toFaNum
import com.example.util.triggerHapticTap
import com.example.viewmodel.HamrahUiState
import com.example.viewmodel.HamrahViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: HamrahViewModel = viewModel()
            val state by vm.uiState.collectAsStateWithLifecycle()
            val prefs = state.snapshot.prefs

            HamrahTheme(
                darkTheme = prefs.darkTheme,
                amoled = prefs.amoled,
                accent = AccentOption.fromId(prefs.accentId),
                fontScale = FontSizeOption.fromId(prefs.fontSizeId),
            ) {
                if (!state.loaded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                } else if (!state.unlocked) {
                    PinLockScreen(onUnlockAttempt = vm::tryUnlockPin)
                } else {
                    HamrahRootShell(state = state, vm = vm)
                }
            }
        }
    }
}

private fun tabIcon(tab: AppTab): ImageVector = when (tab) {
    AppTab.DASHBOARD -> Icons.Rounded.Home
    AppTab.MARKET -> Icons.Rounded.TrendingUp
    AppTab.WIDGET -> Icons.Rounded.Layers
    AppTab.FINANCE -> Icons.Rounded.AccountBalanceWallet
    AppTab.CHECKS -> Icons.Rounded.CreditCard
    AppTab.INSTALLMENTS -> Icons.Rounded.CalendarMonth
    AppTab.INVOICE -> Icons.Rounded.Description
    AppTab.COMMS -> Icons.Rounded.Forum
    AppTab.PRODUCTIVITY -> Icons.Rounded.CheckBox
    AppTab.SETTINGS -> Icons.Rounded.Settings
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HamrahRootShell(
    state: HamrahUiState,
    vm: HamrahViewModel,
) {
    val context = LocalContext.current
    val extras = LocalHamrahExtras.current
    val haptic = state.snapshot.prefs.hapticEnabled

    var showMoreSheet by remember { mutableStateOf(false) }
    var showLiveModal by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    var showNotifDialog by remember { mutableStateOf(false) }
    var showStandby by remember { mutableStateOf(false) }
    var showSummary by remember { mutableStateOf(false) }

    // Hardware back handling for overlays and secondary tabs
    BackHandler(enabled = showStandby || showLiveModal || showSearchDialog || showNotifDialog || showSummary || showMoreSheet || state.activeTab != AppTab.DASHBOARD) {
        when {
            showStandby -> showStandby = false
            showLiveModal -> showLiveModal = false
            showSearchDialog -> showSearchDialog = false
            showNotifDialog -> showNotifDialog = false
            showSummary -> showSummary = false
            showMoreSheet -> showMoreSheet = false
            else -> vm.navigateBack()
        }
    }

    val navigateWithHaptic: (AppTab) -> Unit = { tab ->
        triggerHapticTap(context, haptic)
        vm.navigateTo(tab)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                HamrahTopBar(
                    state = state,
                    onOpenLiveModal = {
                        triggerHapticTap(context, haptic)
                        showLiveModal = true
                    },
                    onSync = {
                        triggerHapticTap(context, haptic)
                        vm.syncLivePrices(silent = false)
                    },
                    onOpenSearch = {
                        triggerHapticTap(context, haptic)
                        showSearchDialog = true
                    },
                    onTogglePrivacy = {
                        triggerHapticTap(context, haptic)
                        vm.togglePrivacyMode()
                    },
                    onOpenNotifs = {
                        triggerHapticTap(context, haptic)
                        showNotifDialog = true
                    },
                    onToggleTheme = {
                        triggerHapticTap(context, haptic)
                        vm.toggleTheme()
                    },
                )
            },
            bottomBar = {
                NavigationBar(
                    containerColor = extras.cardBg,
                    tonalElevation = 0.dp,
                ) {
                    val primaryTabs = listOf(AppTab.DASHBOARD, AppTab.MARKET, AppTab.FINANCE, AppTab.PRODUCTIVITY)
                    primaryTabs.forEach { tab ->
                        val selected = state.activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateWithHaptic(tab) },
                            icon = { Icon(tabIcon(tab), contentDescription = tab.shortLabelFa) },
                            label = {
                                Text(
                                    tab.shortLabelFa,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Color.White,
                                selectedTextColor = extras.accent.primary,
                                indicatorColor = extras.accent.primary,
                                unselectedIconColor = extras.subtleText,
                                unselectedTextColor = extras.subtleText,
                            ),
                            modifier = Modifier.testTag("nav_${tab.id}"),
                        )
                    }
                    val moreSelected = state.activeTab !in primaryTabs
                    NavigationBarItem(
                        selected = moreSelected,
                        onClick = {
                            triggerHapticTap(context, haptic)
                            showMoreSheet = true
                        },
                        icon = { Icon(Icons.Rounded.GridView, contentDescription = "بیشتر") },
                        label = { Text("بیشتر", style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = extras.accent.primary,
                            indicatorColor = extras.accent.primary,
                            unselectedIconColor = extras.subtleText,
                            unselectedTextColor = extras.subtleText,
                        ),
                        modifier = Modifier.testTag("nav_more"),
                    )
                }
            },
            floatingActionButton = {
                if (state.activeTab == AppTab.DASHBOARD) {
                    FloatingActionButton(
                        onClick = {
                            triggerHapticTap(context, haptic)
                            showSummary = true
                        },
                        containerColor = extras.accent.primary,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("fab_summary"),
                    ) {
                        Icon(Icons.Rounded.Analytics, contentDescription = "گزارش سریع")
                    }
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                AnimatedContent(
                    targetState = state.activeTab,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "tab_content",
                ) { tab ->
                    when (tab) {
                        AppTab.DASHBOARD -> DashboardScreen(
                            state = state,
                            onNavigate = navigateWithHaptic,
                            onOpenLiveModal = { showLiveModal = true },
                            onOpenStandby = { showStandby = true },
                        )
                        AppTab.MARKET -> MarketScreen(
                            state = state,
                            onSync = { vm.syncLivePrices(false) },
                            onTogglePin = vm::togglePinLiveItem,
                            onCalibrateUsd = vm::calibrateMarketByUsd,
                            onAddAlert = vm::addPriceAlert,
                            onDeleteAlert = vm::deletePriceAlert,
                            onSendToComms = vm::sendToComms,
                        )
                        AppTab.WIDGET -> WidgetStandbyScreen(
                            state = state,
                            onOpenStandby = { showStandby = true },
                            onToast = vm::showToast,
                        )
                        AppTab.FINANCE -> FinanceScreen(
                            state = state,
                            onAddTransaction = vm::addTransaction,
                            onDeleteTransaction = vm::deleteTransaction,
                            onAddPortfolio = vm::addPortfolioItem,
                            onDeletePortfolio = vm::deletePortfolioItem,
                            onAddSplitExpense = vm::addSplitExpense,
                            onDeleteSplitExpense = vm::deleteSplitExpense,
                            onAddSplitMember = vm::addSplitMember,
                            onSendToComms = vm::sendToComms,
                        )
                        AppTab.CHECKS -> ChecksSmsScreen(
                            state = state,
                            onAddCheck = vm::addCheck,
                            onMarkPassed = vm::markCheckPassed,
                            onDeleteCheck = vm::deleteCheck,
                            onParseSms = vm::parseAndSaveBankSms,
                        )
                        AppTab.INSTALLMENTS -> InstallmentsScreen(
                            state = state,
                            onAddInstallment = vm::addInstallment,
                            onPayInstallment = vm::payInstallment,
                            onDeleteInstallment = vm::deleteInstallment,
                            onAddReminder = vm::addReminder,
                            onToggleReminder = vm::toggleReminder,
                            onDeleteReminder = vm::deleteReminder,
                        )
                        AppTab.INVOICE -> InvoiceScreen(
                            state = state,
                            onSaveInvoice = vm::saveInvoice,
                            onSendToComms = vm::sendToComms,
                        )
                        AppTab.COMMS -> CommsScreen(
                            state = state,
                            onClearDraft = vm::clearDraftComm,
                            onToast = vm::showToast,
                        )
                        AppTab.PRODUCTIVITY -> ProductivityScreen(
                            state = state,
                            onAddTask = { vm.addTask(it) },
                            onToggleTask = vm::toggleTask,
                            onDeleteTask = vm::deleteTask,
                            onAddNote = vm::addNote,
                            onToggleNotePin = vm::toggleNotePin,
                            onDeleteNote = vm::deleteNote,
                            onAddHabit = vm::addHabit,
                            onToggleHabit = vm::toggleHabit,
                            onDeleteHabit = vm::deleteHabit,
                            onTogglePomodoro = vm::togglePomodoro,
                            onResetPomodoro = { vm.resetPomodoro() },
                        )
                        AppTab.SETTINGS -> SettingsSecurityScreen(
                            state = state,
                            onUpdatePrefs = vm::updatePrefs,
                            onEnablePin = vm::enablePin,
                            onDisablePin = vm::disablePin,
                            onLockNow = vm::lockNow,
                            onExportBackup = vm::exportBackupJson,
                            onImportBackup = vm::importBackupJson,
                            onResetAll = vm::resetAllData,
                        )
                    }
                }
            }
        }

        // Bottom Sheet ("همه امکانات همراه هوشمند")
        if (showMoreSheet) {
            ModalBottomSheet(
                onDismissRequest = { showMoreSheet = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = extras.cardBg,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = "همه امکانات همراه هوشمند",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    AppTab.entries.chunked(3).forEach { rowTabs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            rowTabs.forEach { tab ->
                                val active = state.activeTab == tab
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(84.dp)
                                        .testTag("sheet_${tab.id}")
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            showMoreSheet = false
                                            navigateWithHaptic(tab)
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (active) extras.accent.primary else extras.elevatedBg,
                                    border = if (active) null else BorderStroke(1.dp, extras.cardBorder),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center,
                                    ) {
                                        Icon(
                                            tabIcon(tab),
                                            contentDescription = tab.labelFa,
                                            tint = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(22.dp),
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = tab.shortLabelFa,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            repeat(3 - rowTabs.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Modals & Overlays
        if (showLiveModal) {
            LivePricesModal(
                state = state,
                onDismiss = { showLiveModal = false },
                onSync = { vm.syncLivePrices(false) },
                onSetAutoRefresh = vm::setAutoRefreshSec,
                onCalibrateUsd = vm::calibrateMarketByUsd,
                onTogglePin = vm::togglePinLiveItem,
                onSendToComms = vm::sendToComms,
                onToast = vm::showToast,
            )
        }
        if (showSearchDialog) {
            QuickSearchDialog(
                onDismiss = { showSearchDialog = false },
                onSelect = navigateWithHaptic,
            )
        }
        if (showNotifDialog) {
            NotificationsDialog(
                state = state,
                onDismiss = { showNotifDialog = false },
                onNavigate = navigateWithHaptic,
            )
        }
        if (showSummary) {
            SmartSummaryDialog(
                state = state,
                onDismiss = { showSummary = false },
            )
        }
        if (showStandby) {
            StandbyOverlay(
                state = state,
                onDismiss = { showStandby = false },
            )
        }

        // Toast Pill
        val toast = state.toast
        if (toast != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 92.dp, start = 20.dp, end = 20.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (toast.isError) LossRose else if (extras.isDark) Color.White else Color(0xFF0F172A),
                    shadowElevation = 6.dp,
                    onClick = vm::dismissToast,
                ) {
                    Text(
                        text = toast.message,
                        color = if (toast.isError) Color.White else if (extras.isDark) Color(0xFF0F172A) else Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HamrahTopBar(
    state: HamrahUiState,
    onOpenLiveModal: () -> Unit,
    onSync: () -> Unit,
    onOpenSearch: () -> Unit,
    onTogglePrivacy: () -> Unit,
    onOpenNotifs: () -> Unit,
    onToggleTheme: () -> Unit,
) {
    val extras = LocalHamrahExtras.current
    val firstPinned = state.snapshot.prefs.pinnedLiveIds.firstOrNull()?.let { state.marketMap[it] }

    Surface(
        color = extras.cardBg,
        border = BorderStroke(0.5.dp, extras.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f),
            ) {
                // Pulsing live pill button
                Surface(
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("header_live_pill")
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenLiveModal),
                    shape = RoundedCornerShape(16.dp),
                    color = GainGreen.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, GainGreen.copy(alpha = 0.35f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(GainGreen),
                        )
                        Text(
                            text = if (firstPinned != null) "${firstPinned.symbol}: ${toFaNum(firstPinned.price)}" else "قیمت زنده",
                            color = GainGreen,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                        )
                    }
                }

                IconButton(
                    onClick = onSync,
                    modifier = Modifier.testTag("header_sync_btn"),
                ) {
                    if (state.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = GainGreen,
                        )
                    } else {
                        Icon(Icons.Rounded.Refresh, contentDescription = "بروزرسانی نرخ‌ها", tint = GainGreen)
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onOpenSearch, modifier = Modifier.testTag("header_search_btn")) {
                    Icon(Icons.Rounded.Search, contentDescription = "جستجوی سریع")
                }
                IconButton(onClick = onTogglePrivacy, modifier = Modifier.testTag("header_privacy_btn")) {
                    Icon(
                        if (state.snapshot.prefs.privacyMode) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                        contentDescription = "حالت حریم خصوصی",
                    )
                }
                Box {
                    IconButton(onClick = onOpenNotifs, modifier = Modifier.testTag("header_notif_btn")) {
                        Icon(Icons.Rounded.Notifications, contentDescription = "اعلان‌ها")
                    }
                    if (state.smartNotifications.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-10).dp, y = 10.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(LossRose),
                        )
                    }
                }
                IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("header_theme_btn")) {
                    Icon(
                        if (extras.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = "تغییر تم",
                        tint = if (extras.isDark) Color(0xFFFBBF24) else MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}
