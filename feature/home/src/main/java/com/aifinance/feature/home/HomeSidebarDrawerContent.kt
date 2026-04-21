package com.aifinance.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aifinance.core.model.TransactionType
import com.aifinance.feature.home.component.DayActivity
import com.aifinance.feature.home.component.RecordHeatMap
import java.time.YearMonth

@Composable
fun HomeSidebarDrawerContent(
    onNavigateHome: () -> Unit,
    onNavigateStatistics: () -> Unit,
    onNavigateTransactions: () -> Unit,
    onNavigateSettings: () -> Unit,
    onNavigateAssetManagement: () -> Unit,
    onNavigateCategoryManagement: () -> Unit,
    onNavigateScheduledTransaction: () -> Unit = {},
    onNavigateToAllRecords: (java.time.LocalDate) -> Unit = {},
    // 💡 统一使用该命名，解决 MainActivity.kt 的报错
    onNavigateToImportExport: () -> Unit = {},
    onNavigateAutoRecord: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val recordStats by viewModel.recordStats.collectAsStateWithLifecycle()
    val transactions by viewModel.recentTransactions.collectAsStateWithLifecycle()
    val currentMonth = remember { YearMonth.now() }

    val monthRecords = remember(transactions, currentMonth) {
        transactions.filter {
            it.date.year == currentMonth.year && it.date.monthValue == currentMonth.monthValue && !it.isPending
        }
    }

    val dayMap = remember(monthRecords) {
        monthRecords.groupBy { it.date.dayOfMonth }
    }

    val monthRecordedDays = remember(dayMap) { dayMap.keys.size }
    val monthTotalRecords = remember(monthRecords) { monthRecords.size }
    val monthActivity = remember(dayMap) {
        dayMap.mapValues { (_, txs) ->
            val hasIncome = txs.any { it.type == TransactionType.INCOME }
            val hasExpense = txs.any { it.type == TransactionType.EXPENSE }
            when {
                hasIncome -> DayActivity.WithIncome
                hasExpense -> DayActivity.ExpenseOnly
                else -> DayActivity.None
            }
        }
    }

    Surface(
        modifier = modifier
            .width(328.dp)
            .fillMaxHeight(),
        color = Color(0xFFF3F4F8),
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. 登录头部
            LoginHeader(onNavigateHome = onNavigateHome)

            // 2. 日历热力图
            HeatmapCard(
                currentMonth = currentMonth,
                monthActivity = monthActivity,
                monthRecordedDays = monthRecordedDays,
                monthTotalRecords = monthTotalRecords,
                currentStreak = recordStats.currentStreak,
                onDateClick = { day ->
                    val date = java.time.LocalDate.of(currentMonth.year, currentMonth.monthValue, day)
                    onNavigateToAllRecords(date)
                },
            )

            // 3. 常用功能
            FunctionGridCard(
                onNavigateStatistics = onNavigateStatistics,
                onNavigateTransactions = onNavigateTransactions,
                onNavigateAssetManagement = onNavigateAssetManagement,
                onNavigateCategoryManagement = onNavigateCategoryManagement,
            )

            // 4. 快捷记账
            QuickAccountingCard(
                onNavigateToImportExport = onNavigateToImportExport, // 💡 修正后的参数传递
                onNavigateAutoRecord = onNavigateAutoRecord,
                onNavigateScheduledTransaction = onNavigateScheduledTransaction
            )

            // 5. 设置入口
            SettingEntryCard(onNavigateSettings = onNavigateSettings)
        }
    }
}

// --- 内部组件实现 ---

@Composable
private fun QuickAccountingCard(
    onNavigateToImportExport: () -> Unit, // 💡 统一命名
    onNavigateAutoRecord: () -> Unit,
    onNavigateScheduledTransaction: () -> Unit,
) {
    val defaultIconTint = Color(0xFF6B7280)
    val items = listOf(
        // 💡 修正点击回调
        DrawerFunctionItem("导入导出", Icons.Default.FileUpload, onNavigateToImportExport, defaultIconTint),
        DrawerFunctionItem("自动记账", Icons.Default.AutoGraph, onNavigateAutoRecord, defaultIconTint),
        DrawerFunctionItem("定时记账", Icons.Default.Sync, onNavigateScheduledTransaction, defaultIconTint),
    )

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "快捷记账",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                items.forEach { item ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = item.onClick),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = item.iconTint,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF374151)
                        )
                    }
                }
            }
        }
    }
}

// ... LoginHeader, PremiumAvatar, LoginChip 等其他私有组件保持您代码中的原有逻辑即可 ...

@Composable
private fun LoginHeader(onNavigateHome: () -> Unit) {
    var isLoggedIn by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { if (isLoggedIn) onNavigateHome() },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PremiumAvatar(isLoggedIn = isLoggedIn)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (isLoggedIn) "用户已登录" else "未登录",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1F2937)
                    )
                    Text(
                        text = if (isLoggedIn) "账号已绑定微信与手机号" else "登录后可同步微信账单与云端数据",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF6B7280)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = null,
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(14.dp)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LoginChip(
                    label = if (isLoggedIn) "用户中心" else "用户登录",
                    selected = !isLoggedIn,
                    onClick = { isLoggedIn = true }
                )
                if (isLoggedIn) {
                    LoginChip(
                        label = "退出",
                        selected = false,
                        onClick = { isLoggedIn = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumAvatar(isLoggedIn: Boolean) {
    val ringGradient = if (isLoggedIn) {
        Brush.linearGradient(listOf(Color(0xFF2E5FE6), Color(0xFF6A8EFF)))
    } else {
        Brush.linearGradient(listOf(Color(0xFFBDC3C7), Color(0xFF95A5A6)))
    }
    Box(
        modifier = Modifier
            .size(56.dp)
            .shadow(4.dp, CircleShape)
            .background(ringGradient, CircleShape)
            .padding(3.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AccountCircle,
                contentDescription = null,
                tint = Color(0xFF1D2E47),
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
private fun LoginChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .border(1.dp, Color(0xFFE5E7EB), RoundedCornerShape(14.dp))
            .background(if (selected) Color(0xFFDDEBFF) else Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color(0xFF2E5FE6) else Color(0xFF4B5563),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Composable
private fun HeatmapCard(
    currentMonth: YearMonth,
    monthActivity: Map<Int, DayActivity>,
    monthRecordedDays: Int,
    monthTotalRecords: Int,
    currentStreak: Int,
    onDateClick: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RecordHeatMap(
                currentMonth = currentMonth,
                monthActivity = monthActivity,
                onDateClick = onDateClick,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                HeatmapStatItem("${monthRecordedDays}天", "坚持记录")
                HeatmapStatItem("${monthTotalRecords}条", "总记录")
                HeatmapStatItem("${currentStreak}天", "连续记录")
            }
        }
    }
}

@Composable
private fun HeatmapStatItem(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF9CA3AF)
        )
    }
}

@Composable
private fun FunctionGridCard(
    onNavigateStatistics: () -> Unit,
    onNavigateTransactions: () -> Unit,
    onNavigateAssetManagement: () -> Unit,
    onNavigateCategoryManagement: () -> Unit
) {
    val items = listOf(
        DrawerFunctionItem("图表统计", Icons.Default.PieChart, onNavigateStatistics, Color(0xFF6B7280)),
        DrawerFunctionItem("资产管理", Icons.Default.CreditCard, onNavigateAssetManagement, Color(0xFF6B7280)),
        DrawerFunctionItem("预算管理", Icons.Default.AutoGraph, {}, Color(0xFF6B7280)),
        DrawerFunctionItem("分类管理", Icons.Default.Category, onNavigateCategoryManagement, Color(0xFF6B7280)),
    )
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "常用功能",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
            items.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    rowItems.forEach { item ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(onClick = item.onClick),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = item.iconTint,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF374151)
                            )
                        }
                    }
                    repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun SettingEntryCard(onNavigateSettings: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onNavigateSettings)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = Color(0xFF6B7280)
                )
                Text(
                    text = "设置",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = null,
                tint = Color(0xFF9CA3AF),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

private data class DrawerFunctionItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val onClick: () -> Unit,
    val iconTint: Color,
)