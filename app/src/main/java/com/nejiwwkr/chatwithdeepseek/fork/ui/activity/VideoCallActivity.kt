package com.nejiwwkr.chatwithdeepseek.fork.ui.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.nejiwwkr.chatwithdeepseek.fork.databinding.ActivityVideoCallBinding
import com.nejiwwkr.chatwithdeepseek.fork.utils.ConfigManager

@Deprecated("skipped by main activity")
class VideoCallActivity : AppCompatActivity() {
    private lateinit var binding: ActivityVideoCallBinding
    private var speechRecognizer: SpeechRecognizer? = null

    // 权限请求
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            startGoogleSpeech()
        } else {
            Log.e("AUDIO", "录音权限被拒绝")
            Toast.makeText(this, "需要录音权限", Toast.LENGTH_SHORT).show()
        }
    }

    // 系统语音识别（备选）
    private val systemSpeechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            result.data?.let { data ->
                val results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                if (!results.isNullOrEmpty()) {
                    binding.textViewRecognizedSpeech.text = results[0]
                }
            }
        } else {
            Log.e("AUDIO", "系统语音识别失败")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityVideoCallBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 初始化 Google Speech Recognizer
        try {
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
            speechRecognizer?.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    Log.d("AUDIO", "准备就绪")
                }

                override fun onBeginningOfSpeech() {
                    Log.d("AUDIO", "开始说话")
                }

                override fun onRmsChanged(rmsdB: Float) {}

                override fun onBufferReceived(buffer: ByteArray?) {}

                override fun onEndOfSpeech() {
                    Log.d("AUDIO", "说话结束")
                }

                override fun onError(error: Int) {
                    Log.e("AUDIO", "Google Speech 错误: $error")
                    // 出错时回退到系统语音识别
                    startSystemSpeechRecognition()
                }

                override fun onResults(results: Bundle?) {
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    if (!matches.isNullOrEmpty()) {
                        binding.textViewRecognizedSpeech.text = matches[0]
                        Log.d("AUDIO", "识别结果: ${matches[0]}")
                    } else {
                        Log.e("AUDIO", "无识别结果")
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
        } catch (e: Exception) {
            Log.e("AUDIO", "初始化Google Speech失败: ${e.message}")
        }

        binding.buttonStartSpeech.setOnClickListener {
            startSpeechRecognition()
        }
    }

    private fun startSpeechRecognition() {
        // 检查权限
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            return
        }

        // 优先使用 Google Speech
        if (speechRecognizer != null) {
            startGoogleSpeech()
        } else {
            startSystemSpeechRecognition()
        }
    }

    private fun startGoogleSpeech() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE,
                ConfigManager(this@VideoCallActivity).getConfig().language)
            putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, packageName)
        }

        try {
            speechRecognizer?.startListening(intent)
            Log.d("AUDIO", "Google Speech 启动成功")
        } catch (e: Exception) {
            Log.e("AUDIO", "Google Speech 启动失败: ${e.message}")
            startSystemSpeechRecognition()
        }
    }

    private fun startSystemSpeechRecognition() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE,
                ConfigManager(this@VideoCallActivity).getConfig().language)
        }

        try {
            systemSpeechLauncher.launch(intent)
            Log.d("AUDIO", "系统语音识别启动成功")
        } catch (e: Exception) {
            Log.e("AUDIO", "系统语音识别启动失败: ${e.message}")
            Toast.makeText(this, "语音识别不可用", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        speechRecognizer?.destroy()
    }
}