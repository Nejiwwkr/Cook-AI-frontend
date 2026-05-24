package com.nejiwwkr.chatwithdeepseek.fork.domain.model

import java.io.Serializable

/**
 * 输入详情数据包
 * @param imagePath 图片路径（本地/网络）
 * @param text 分析结果文本/数据库查询结果
 */
@Deprecated("skipped by photo activity")
data class IntoDetailDataPack(
    val imagePath: String,
    val text: String
) : Serializable