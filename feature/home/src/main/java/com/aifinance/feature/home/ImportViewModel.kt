package com.aifinance.feature.home

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aifinance.core.data.import.AlipayCsvParser
import com.aifinance.core.data.import.BillEntry
import com.aifinance.core.data.repository.TransactionRepository
import com.aifinance.core.database.entity.TransactionEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class ImportViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    var parsedEntries by mutableStateOf<List<BillEntry>>(emptyList())
        private set

    var isImporting by mutableStateOf(false)
        private set

    // 💡 声明一个可空的账户 ID，不要用随机生成的
    private var realAccountId: UUID? = null

    init {
        // 💡 初始化时获取数据库中第一个可用的账户 ID
        viewModelScope.launch(Dispatchers.IO) {
            // 注意：这里假设你的 repository 有获取所有账户的方法，或者类似的逻辑
            // 目的：确保 accountId 在数据库里是真实存在的
            repository.getAllTransactions().firstOrNull()?.firstOrNull()?.let {
                realAccountId = it.accountId
            }
        }
    }

    fun parseAlipayFile(context: Context, uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val content = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    inputStream.bufferedReader(charset("GBK")).readText()
                }

                if (content != null) {
                    val result = AlipayCsvParser.parse(content)
                    withContext(Dispatchers.Main) {
                        parsedEntries = result.filter { it.amount > 0 && it.type != "不计收支" }
                        Log.d("Import", "解析成功，准备导入条数: ${parsedEntries.size}")
                    }
                }
            } catch (e: Exception) {
                Log.e("Import", "文件解析失败", e)
            }
        }
    }

    fun saveAllToDatabase(onSuccess: () -> Unit) {
        if (parsedEntries.isEmpty()) return

        viewModelScope.launch(Dispatchers.IO) {
            isImporting = true
            try {
                // 💡 如果没找到真实账户，可以尝试再次寻找或抛出异常
                val accountId = realAccountId ?: repository.getAllTransactions().firstOrNull()?.firstOrNull()?.accountId

                if (accountId == null) {
                    Log.e("Import", "导入失败：没有找到可用的账户 ID，请先创建一个账户")
                    withContext(Dispatchers.Main) { isImporting = false }
                    return@launch
                }

                val importBatchId = UUID.randomUUID()
                val now = Instant.now()
                val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

                val transactionEntities = parsedEntries.map { entry ->
                    val cleanedDate = entry.date.trim().replace("\t", "")
                    val localDateTime = LocalDateTime.parse(cleanedDate, dateFormatter)

                    TransactionEntity(
                        id = UUID.randomUUID(),
                        accountId = accountId, // 💡 使用真实存在的账户 ID
                        categoryId = null,
                        type = if (entry.type == "支出") "EXPENSE" else "INCOME",
                        amount = BigDecimal(entry.amount.toString()),
                        currency = "CNY",
                        title = entry.counterparty,
                        description = entry.product,
                        date = localDateTime.toLocalDate(),
                        time = localDateTime.atZone(ZoneId.systemDefault()).toInstant(),
                        isPending = false,
                        receiptImagePath = null,
                        createdAt = now,
                        updatedAt = now,
                        sourceType = "ALIPAY_IMPORT",
                        importBatchId = importBatchId,
                        rawText = null,
                        aiCategory = null,
                        aiConfidence = null,
                        userConfirmed = false,
                        ocrSourceId = null,
                        paymentMethod = entry.status,
                        paymentAccount = null
                    )
                }

                Log.d("Import", "开始写入数据库...")
                repository.insertTransactions(transactionEntities)
                Log.d("Import", "数据库写入完成")

                withContext(Dispatchers.Main) {
                    isImporting = false
                    onSuccess()
                }
            } catch (e: Exception) {
                Log.e("Import", "保存到数据库时出错", e)
                withContext(Dispatchers.Main) {
                    isImporting = false
                }
            }
        }
    }
}