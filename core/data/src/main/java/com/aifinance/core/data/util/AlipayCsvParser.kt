package com.aifinance.core.data.import

data class BillEntry(
    val date: String,
    val type: String,
    val counterparty: String,
    val product: String,
    val amount: Double,
    val status: String
)

object AlipayCsvParser {
    fun parse(content: String): List<BillEntry> {
        val lines = content.split(Regex("\\r?\\n"))
        val result = mutableListOf<BillEntry>()

        // 1. 定位表头行 (官方这一行的开头是 "交易时间")
        var headerIndex = -1
        for (i in lines.indices) {
            val line = lines[i]
            if (line.contains("交易时间") && line.contains("收/支")) {
                headerIndex = i
                break
            }
        }

        if (headerIndex == -1) {
            println("DEBUG: 未找到包含 '交易时间' 的官方表头")
            return emptyList()
        }

        // 2. 解析数据区
        for (i in (headerIndex + 1) until lines.size) {
            val rawLine = lines[i].trim()

            // 过滤无效行
            if (rawLine.isEmpty() || rawLine.startsWith("-") || rawLine.startsWith("#")) continue

            // 💡 关键清洗逻辑
            val parts = rawLine.split(",").map {
                it.trim()
                    .removeSurrounding("\"")
                    .replace("\t", "") // 必须移除官方自带的制表符
                    .trim()
            }

            // 官方收支明细格式通常有 10-12 列
            if (parts.size < 8) continue

            try {
                // 💡 严格对应官方 CSV 列索引
                // [0] 交易时间 (2026-03-24 16:22:05)
                // [1] 交易分类 (生活服务)
                // [2] 交易对方 (深圳市凯路创新科技有限公司)
                // [4] 商品说明 (热水表记账)
                // [5] 收/支 (支出)
                // [6] 金额 (0.00)
                // [8] 交易状态 (交易成功)

                val dateStr = parts[0]
                val counterparty = parts[2]
                val product = parts[4]
                val typeStr = parts[5]   // 支出 / 收入
                val amountStr = parts[6]
                val statusStr = parts[8]

                val amount = amountStr.toDoubleOrNull() ?: continue

                // 过滤掉“不计收支”或者金额为 0 的无效记录（可选）
                if (typeStr == "支出" || typeStr == "收入") {
                    result.add(
                        BillEntry(
                            date = dateStr,
                            type = typeStr,
                            counterparty = counterparty.ifBlank { "未知对象" },
                            product = product,
                            amount = amount,
                            status = statusStr
                        )
                    )
                }
            } catch (e: Exception) {
                continue
            }
        }

        println("DEBUG: 官方格式解析完成，条数: ${result.size}")
        return result
    }
}