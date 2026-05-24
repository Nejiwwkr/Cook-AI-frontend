package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.yalantis.ucrop.UCrop
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ImagePickerHelper(private val activity: AppCompatActivity) {
    private var currentPhotoUri: Uri? = null
    private var onImageCropped: ((File) -> Unit)? = null

    // 相册选择器
    private val pickImageLauncher = activity.registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { startCrop(it) }
    }

    // 裁剪结果处理
    private val cropResultLauncher = activity.registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == AppCompatActivity.RESULT_OK) {
            val resultUri = UCrop.getOutput(result.data!!)
            resultUri?.let {
                val file = getFileFromUri(activity, it)  // 修复：使用正确的方法
                onImageCropped?.invoke(file)
            }
        }
    }

    /**
     * 选择图片（仅从相册）
     */
    fun selectImage(onImageCropped: (File) -> Unit) {
        this.onImageCropped = onImageCropped
        pickImageLauncher.launch("image/*")
    }

    /**
     * 启动图片裁剪
     */
    private fun startCrop(sourceUri: Uri) {
        val destinationUri = createDestinationUri()
        currentPhotoUri = destinationUri

        // 给 UCrop 授予 URI 读取权限
        activity.grantUriPermission(
            "com.yalantis.ucrop",
            sourceUri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )

        val options = UCrop.Options().apply {
            setCompressionQuality(90)
            setCircleDimmedLayer(false)
            setShowCropFrame(true)
            setShowCropGrid(true)
            withAspectRatio(1f, 1f)
            setMaxBitmapSize(2048)
            setFreeStyleCropEnabled(false)
        }

        val uCrop = UCrop.of(sourceUri, destinationUri)
            .withAspectRatio(1f, 1f)
            .withMaxResultSize(1024, 1024)
            .withOptions(options)

        cropResultLauncher.launch(uCrop.getIntent(activity))
    }

    /**
     * 创建输出文件
     */
    private fun createDestinationUri(): Uri {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "AVATAR_$timeStamp.jpg"

        val file = File(activity.cacheDir, fileName)
        return FileProvider.getUriForFile(
            activity,
            "${activity.packageName}.fileprovider",
            file
        )
    }
}

/**
 * 从 Uri 获取实际的 File 对象
 * 处理 content:// URI 转换为实际可访问的文件
 */
fun getFileFromUri(context: Context, uri: Uri): File {
    // 如果是 file:// URI，直接返回
    if (uri.scheme == "file") {
        return File(requireNotNull(uri.path))
    }

    // 对于 content:// URI，需要复制到临时文件
    val tempFile = File(context.cacheDir, "temp_avatar_${System.currentTimeMillis()}.jpg")

    context.contentResolver.openInputStream(uri)?.use { input ->
        FileOutputStream(tempFile).use { output ->
            input.copyTo(output)
        }
    } ?: throw IllegalStateException("无法打开 URI: $uri")

    return tempFile
}