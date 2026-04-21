package com.aifinance.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillImportScreen(
    onBack: () -> Unit,
    onSelectAlipay: () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("账单导入") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    TextButton(onClick = { /* 查看导入记录 */ }) {
                        Text("导入记录")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "请选择账单来源",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // 💡 支付宝选项 - 现在只传递文字和点击事件
                    SourceItem(
                        label = "支付宝",
                        onClick = onSelectAlipay
                    )

                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                    SourceItem(
                        label = "微信",
                        onClick = { /* 💡 预留微信导入逻辑 */ }
                    )

                    Divider(modifier = Modifier.padding(vertical = 4.dp))

                    SourceItem(
                        label = "其他来源",
                        onClick = { /* 💡 预留其他来源逻辑 */ }
                    )
                }
            }
        }
    }
}

/**
 * 💡 简化后的来源选择项
 * 去掉了图标参数，仅保留文字描述和右侧的选择框
 */
@Composable
fun SourceItem(
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick) // 💡 确保整个行都可以点击跳转
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 💡 仅展示文字
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(start = 8.dp)
        )

        Spacer(modifier = Modifier.weight(1f))

        // 💡 保留右侧的圆形选择按钮以符合 UI 样式
        RadioButton(
            selected = false,
            onClick = null // 由 Row 的 clickable 处理点击
        )
    }
}