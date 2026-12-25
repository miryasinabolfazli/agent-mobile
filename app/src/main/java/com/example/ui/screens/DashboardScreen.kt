package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppTab
import com.example.ui.components.GlassCard
import com.example.ui.components.ScoreGauge
import com.example.ui.components.SectionHeader
import com.example.ui.components.SparklineChart
import com.example.ui.theme.AmberPrimary
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GainGreen
import com.example.ui.theme.LocalHamrahExtras
import com.example.ui.theme.LossRose
import com.example.ui.theme.SkyInfo
import com.example.util.maskMoney
import com.example.util.toFaNum
import com.example.viewmodel.HamrahUiState

@Composable
fun DashboardScreen(
    state: HamrahUiState,
    onNavigate: (AppTab) -> Unit,
    onOpenLiveModal: () -> Unit,
    onOpenStandby: () -> Unit,
) {
    val extras = LocalHamrahExtras.current
    val privacy = state.snapshot.prefs.privacyMode

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Hero banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(extras.accent.primary, extras.accent.secondary)
                        )
                    )
                    .padding(20.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = Color.White.copy(alpha = 0.2f),
                        ) {
                            Text(
                                text = if (state.syncOnline) "● نرخ زنده آنلاین" else "● حالت آفلاین کالیبره",
                                color = Color.White,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                        Text(
                            text = state.liveDate,
                            color = Color.White.copy(alpha = 0.9f),
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }

                    Text(
                        text = "همراه هوشمند، داشبورد مالی و روزمره شما",
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Text(
                        text = "پایش لحظه‌ای بازار، ماشین‌حساب طلافروشی، مدیریت مالی، چک‌یار، اقساط و فاکتورساز رسمی — همه‌جا با شما.",
                        color = Color.White.copy(alpha = 0.88f),
                        style = MaterialTheme.typography.bodySmall,
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(top = 4.dp),
                    ) {
                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_standby_button")
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenStandby),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Layers,
                                    contentDescription = "حالت نمایشگر",
                                    tint = extras.accent.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "نمایشگر Standby",
                                    color = extras.accent.primary,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_gold_calc_button")
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onNavigate(AppTab.MARKET) },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Calculate,
                                    contentDescription = "طلافروشی",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "حساب طلافروشی",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Live ticker 2x2 grid
        item {
            SectionHeader(
                title = "نبض زنده بازار",
                subtitle = "آخرین بروزرسانی: ${state.lastUpdated}",
                trailing = {
                    Surface(
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("dashboard_see_all_market")
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenLiveModal),
                        shape = RoundedCornerShape(12.dp),
                        color = extras.accent.soft,
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "مشاهده همه",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (extras.isDark) Color.White else extras.accent.primary,
                            )
                        }
                    }
                },
            )
        }

        item {
            val topIds = listOf("usd", "gold18", "emami", "btc")
            val topItems = topIds.mapNotNull { state.marketMap[it] }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                topItems.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        pair.forEach { item ->
                            val flash = state.priceFlash[item.id] ?: 0
                            val bgOverride = when (flash) {
                                1 -> GainGreen.copy(alpha = 0.2f)
                                -1 -> LossRose.copy(alpha = 0.2f)
                                else -> null
                            }
                            GlassCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("dash_market_${item.id}"),
                                contentPadding = 13.dp,
                                cornerRadius = 20.dp,
                                containerColor = bgOverride,
                                onClick = onOpenLiveModal,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = item.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extras.subtleText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    val pos = item.change >= 0
                                    Text(
                                        text = "${if (pos) "+" else ""}${item.change}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (pos) GainGreen else LossRose,
                                    )
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = toFaNum(item.price),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Text(
                                        text = item.unit,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extras.subtleText,
                                    )
                                    SparklineChart(
                                        values = item.spark,
                                        positive = item.change >= 0,
                                        modifier = Modifier
                                            .width(58.dp)
                                            .height(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // KPI Bento 2x2
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KpiMiniCard(
                        title = "تراز مالی ماه",
                        value = maskMoney(state.balance, privacy),
                        accent = GainGreen,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppTab.FINANCE) },
                    )
                    KpiMiniCard(
                        title = "ارزش پرتفوی زنده",
                        value = maskMoney(state.portfolioTotal, privacy),
                        accent = extras.accent.primary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppTab.FINANCE) },
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KpiMiniCard(
                        title = "چک‌های در انتظار",
                        value = "${toFaNum(state.pendingChecksCount)} فقره",
                        accent = AmberPrimary,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppTab.CHECKS) },
                    )
                    KpiMiniCard(
                        title = "اقساط فعال",
                        value = "${toFaNum(state.activeLoansCount)} وام",
                        accent = SkyInfo,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppTab.INSTALLMENTS) },
                    )
                }
            }
        }

        // Productivity Score Gauge Card
        item {
            GlassCard(onClick = { onNavigate(AppTab.PRODUCTIVITY) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = "نمره هوشمند بهره‌وری",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                        )
                        Text(
                            text = "محاسبه‌شده بر اساس کارها، عادت‌های روزانه و رعایت بودجه ماهانه",
                            style = MaterialTheme.typography.bodySmall,
                            color = extras.subtleText,
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "مدیریت کارها و پومودورو",
                                style = MaterialTheme.typography.labelMedium,
                                color = extras.accent.primary,
                            )
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = extras.accent.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    ScoreGauge(score = state.productivityScore)
                }
            }
        }

        // Quick Module Grid
        item {
            SectionHeader(title = "دسترسی سریع به ابزارها")
        }
        item {
            val shortcuts = listOf(
                Triple(AppTab.CHECKS, "چک‌یار و پیامک", Icons.Rounded.CreditCard),
                Triple(AppTab.INSTALLMENTS, "اقساط و یادآوری", Icons.Rounded.CalendarMonth),
                Triple(AppTab.INVOICE, "فاکتورساز رسمی", Icons.Rounded.Description),
                Triple(AppTab.COMMS, "مرکز ارتباطات", Icons.Rounded.Forum),
                Triple(AppTab.WIDGET, "ویجت و Standby", Icons.Rounded.Layers),
                Triple(AppTab.SETTINGS, "تنظیمات و امنیت", Icons.Rounded.Settings),
            )
            val colors = listOf(AmberPrimary, SkyInfo, extras.accent.primary, EmeraldPrimary, LossRose, Color(0xFF64748B))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                shortcuts.chunked(3).forEachIndexed { rowIdx, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        rowItems.forEachIndexed { colIdx, (tab, title, icon) ->
                            val c = colors[(rowIdx * 3 + colIdx) % colors.size]
                            ShortcutTile(
                                title = title,
                                icon = icon,
                                color = c,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("shortcut_${tab.id}"),
                                onClick = { onNavigate(tab) },
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun KpiMiniCard(
    title: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    GlassCard(
        modifier = modifier,
        contentPadding = 14.dp,
        cornerRadius = 18.dp,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.AccountBalanceWallet,
                contentDescription = title,
                tint = accent,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = LocalHamrahExtras.current.subtleText,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ShortcutTile(
    title: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val extras = LocalHamrahExtras.current
    Surface(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = extras.cardBg,
        border = BorderStroke(1.dp, extras.cardBorder),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = title, tint = color, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
