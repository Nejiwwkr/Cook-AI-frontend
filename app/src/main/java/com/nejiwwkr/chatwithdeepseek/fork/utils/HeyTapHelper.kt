package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.util.Log
import com.heytap.databaseengine.HeytapHealthApi
import com.heytap.databaseengine.apiv2.HResponse
import com.heytap.databaseengine.apiv3.DataReadRequest
import com.heytap.databaseengine.apiv3.data.DataSet
import com.heytap.databaseengine.apiv3.data.DataType
import com.heytap.databaseengine.type.SportMode

private const val TAG = "HeyTapHealthHelper"

/**
 * 获取体重数据（最近30天）
 * @param days 查询天数，默认30天，最大30天
 * @param onSuccess 成功回调
 * @param onFailure 失败回调
 */
fun getWeightData(
    days: Int = 30,
    onSuccess: (List<DataSet>) -> Unit,
    onFailure: (Int) -> Unit
) {
    Log.i(TAG, "的确尝试了使用0")
    val endTime = System.currentTimeMillis()
    val startTime = endTime - days.coerceAtMost(30) * 24 * 60 * 60 * 1000L

    Log.i(TAG, "的确尝试了使用1")
    val request = DataReadRequest.Builder()
        .read(DataType.TYPE_BODY_WEIGHT)
        .setTimeRange(startTime, endTime)
        .build()
    Log.i(TAG, "的确尝试了使用2")

    HeytapHealthApi.getInstance()
        .dataApi()
        .read(request, object : HResponse<List<DataSet>> {
            override fun onSuccess(dataSets: List<DataSet>) {
                try {
                    onSuccess(dataSets)
                } catch (e: Exception) {
                    Log.e(TAG, "解析体重数据异常", e)
                    onFailure(-1)
                }
            }
            override fun onFailure(errorCode: Int) {
                Log.i(TAG, "获取体重数据失败: $errorCode")
                onFailure(errorCode)
            }
        })
}

/**
 * 获取运动记录概要数据（最近30天）
 * @param days 查询天数，默认30天，最大30天
 * @param onSuccess 成功回调
 * @param onFailure 失败回调
 */
fun getSportRecords(
    days: Int = 30,
    onSuccess: (List<DataSet>) -> Unit,
    onFailure: (Int) -> Unit
) {
    val endTime = System.currentTimeMillis()
    val startTime = endTime - days.coerceAtMost(30) * 24 * 60 * 60 * 1000L

    val request = DataReadRequest.Builder()
        .read(DataType.TYPE_SPORT_METADATA)
        .setTimeRange(startTime, endTime)
        .build()

    HeytapHealthApi.getInstance()
        .dataApi()
        .read(request, object : HResponse<List<DataSet>> {
            override fun onSuccess(dataSets: List<DataSet>) {
                // 按开始时间倒序排列
                onSuccess(dataSets)
            }

            override fun onFailure(errorCode: Int) {
                Log.e(TAG, "获取运动记录失败: $errorCode")
                onFailure(errorCode)
            }
        })
}

/**
 * 获取健身力量训练数据（最近30天）
 * @param days 查询天数，默认30天，最大30天
 * @param onSuccess 成功回调
 * @param onFailure 失败回调
 */
fun getStrengthTrainings(
    days: Int = 30,
    onSuccess: (List<DataSet>) -> Unit,
    onFailure: (Int) -> Unit
) {
    val endTime = System.currentTimeMillis()
    val startTime = endTime - days.coerceAtMost(30) * 24 * 60 * 60 * 1000L

    val request = DataReadRequest.Builder()
        .read(DataType.TYPE_GYM_STRENGTH_TRAINING)
        .setTimeRange(startTime, endTime)
        .build()

    HeytapHealthApi.getInstance()
        .dataApi()
        .read(request, object : HResponse<List<DataSet>> {
            override fun onSuccess(dataSets: List<DataSet>) {
                onSuccess(dataSets)
            }

            override fun onFailure(errorCode: Int) {
                Log.e(TAG, "获取力量训练数据失败: $errorCode")
                onFailure(errorCode)
            }
        })
}

/**
 * 获取运动类型名称
 */
@Deprecated("UNUSED",ReplaceWith("None"))
private fun getSportModeName(mode: Int): String {
    return when (mode) {
        1 -> "室外健走"
        2 -> "室外跑步"
        3 -> "室外骑行"
        7 -> "泳池游泳"
        10 -> "室内跑"
        13 -> "室外体能跑"
        14 -> "室内体能跑"
        17 -> "室外减脂跑"
        18 -> "室内减脂跑"
        19 -> "室内健走"
        21 -> "跑步机"
        22 -> "马拉松"
        36 -> "登山"
        37 -> "越野"
        40 -> "自动识别跑步"
        41 -> "自动识别健走"
        43 -> "跑步课程（室内）"
        44 -> "跑步课程（室外）"
        127 -> "体能测试"
        505 -> "跑酷"
        506 -> "徒步"
        905 -> "遛狗"
        SportMode.GYM_STRENGTH_TRAINING -> "健身力量训练"
        else -> "其他运动"
    }
}