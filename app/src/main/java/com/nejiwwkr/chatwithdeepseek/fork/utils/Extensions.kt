package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.content.Context
import android.content.pm.PackageManager
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatDelegate
import org.json.JSONArray

fun JSONArray.toLongArray(): LongArray {
    return LongArray(this.length()) { index ->
        this.getLong(index)
    }
}

fun JSONArray.toStringList(): List<String> {
    return List(this.length()) { index ->
        this.getString(index)
    }
}

fun ConfigManager.getTheme(): Int {
    return when (this.getConfig().theme) {
        "light" -> AppCompatDelegate.MODE_NIGHT_NO
        "night" -> AppCompatDelegate.MODE_NIGHT_YES
        else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    }
}

fun String.truncate(maxLength: Int, suffix: String = "..."): String {
    return if (this.length > maxLength) {
        this.take(maxLength) + suffix
    } else {
        this
    }
}

fun View.hideKeyboard() {
    val inputMethodManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    inputMethodManager.hideSoftInputFromWindow(windowToken, 0)
}

fun Context.isHeyTapHealthInstalled(): Boolean {
    return try {
        this.packageManager.getPackageInfo("com.heytap.health", PackageManager.GET_ACTIVITIES)
        true
    } catch (e: PackageManager.NameNotFoundException) {
        false
    }
}


fun String.estimateSpeechDuration(): Long {
    // 中文播报速度：大约每秒3-4个字
    val chineseCharCount = this.count { it in '\u4e00'..'\u9fff' }
    val englishWordCount = this.split(" ").size

    // 粗略估算总字符数
    val totalChars = chineseCharCount + englishWordCount

    // 假设语速为每秒3.5个字符
    val seconds = (totalChars / 3.5).toLong()

    // 基础时间2秒 + 计算时间，并加上一些缓冲
    return (2000L + seconds * 1000L).coerceAtMost(30000L) // 最长30秒
}

