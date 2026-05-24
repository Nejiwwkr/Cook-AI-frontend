package com.nejiwwkr.chatwithdeepseek.fork.utils

import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage

fun project(src: List<ChatMessage>): List<ChatMessage> {
    // 用于存储最终的消息状态
    val messageMap = mutableMapOf<String, ChatMessage>()

    // 存储操作历史，按时间顺序（uid）
    val operationHistory = mutableListOf<Pair<String, Triple<String, String, String>>>() // (operationUid, (operationType, targetUid, content))

    // 第一步：收集所有消息和操作
    src.forEach { m ->
        when {
            m.role == "operation" -> {
                // 解析操作
                val parts = m.content.split(",", limit = 3)
                if (parts.size >= 2) {
                    val operationType = parts[0]
                    val targetUid = parts[1]
                    val content = if (parts.size > 2) parts[2] else ""
                    operationHistory.add(m.uid to Triple(operationType, targetUid, content))
                }
            }
            else -> {
                // 普通消息，初始状态
                messageMap[m.uid] = m
            }
        }
    }

    // 第二步：按时间顺序应用操作
    val appliedOperations = mutableListOf<Pair<String, Triple<String, String, String>>>()

    operationHistory.forEach { (operationUid, operation) ->
        val (operationType, targetUid, content) = operation

        when (operationType) {
            "undo" -> {
                // 撤销对应的操作：找到要撤销的操作的uid
                val targetOperationUid = targetUid
                // 找到最近一个对应这个操作uid的操作
                val index = appliedOperations.indexOfLast { it.first == targetOperationUid }
                if (index != -1) {
                    // 移除这个被撤销的操作
                    appliedOperations.removeAt(index)
                }
            }
            else -> {
                // 添加新操作，直接使用解析出来的content
                appliedOperations.add(operationUid to operation)
            }
        }
    }

    // 第三步：应用最终的操作
    val resultMessages = mutableListOf<ChatMessage>()
    val deletedUIDs = mutableSetOf<String>()
    val modifiedMessages = mutableMapOf<String, ChatMessage>()

    // 应用修改操作
    appliedOperations.forEach { (_, operation) ->
        val (operationType, targetUid, content) = operation
        val originalMessage = messageMap[targetUid]

        when (operationType) {
            "delete" -> {
                if (originalMessage != null) {
                    deletedUIDs.add(targetUid)
                }
            }
            "modify" -> {
                if (originalMessage != null) {
                    // 直接使用解析出来的content，不再查找操作消息
                    modifiedMessages[targetUid] = originalMessage.copy(content = content)
                }
            }
        }
    }

    // 第四步：构建最终结果
    messageMap.values.forEach { originalMessage ->
        when (originalMessage.uid) {
            in deletedUIDs -> {
                // 消息被删除，不加入结果
            }
            in modifiedMessages -> {
                // 消息被修改，使用修改后的版本
                resultMessages.add(modifiedMessages[originalMessage.uid]!!)
            }
            else -> {
                // 未受影响的消息
                resultMessages.add(originalMessage)
            }
        }
    }

    // 按原始顺序排序
    return resultMessages.sortedBy { src.indexOfFirst { m -> m.uid == it.uid } }
}