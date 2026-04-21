package com.aifinance.feature.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlipayImportScreen(
    onBack: () -> Unit,
    // 💡 确保使用 hiltViewModel，这会自动处理 Repository 的注入
    viewModel: ImportViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    // 💡 文件选择启动器
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.parseAlipayFile(context, it) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("支付宝账单导入") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        // 💡 4. 底部导入按钮：只有当有解析结果时才显示
        bottomBar = {
            if (viewModel.parsedEntries.isNotEmpty()) {
                Surface(
                    tonalElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            viewModel.saveAllToDatabase {
                                // 导入成功后关闭页面
                                onBack()
                            }
                        },
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth()
                            .height(50.dp),
                        enabled = !viewModel.isImporting // 导入中禁用按钮
                    ) {
                        if (viewModel.isImporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("确认导入 ${viewModel.parsedEntries.size} 条记录")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 💡 2. 引导上传区
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "请上传支付宝导出的 CSV 账单文件",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Button(
                        onClick = { launcher.launch("text/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("选择并解析账单")
                    }
                }
            }

            // 💡 3. 解析结果列表
            if (viewModel.parsedEntries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("暂无数据，请先选择文件", color = Color.Gray)
                }
            } else {
                Text(
                    text = "解析预览 (已过滤0元记录)",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(viewModel.parsedEntries) { entry ->
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                        ListItem(
                            headlineContent = { Text(entry.counterparty) },
                            supportingContent = { Text("${entry.date} | ${entry.product}") },
                            trailingContent = {
                                Text(
                                    text = "${if (entry.type == "支出") "-" else "+"}${entry.amount}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (entry.type == "支出") Color(0xFFE53935) else Color(0xFF43A047)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}