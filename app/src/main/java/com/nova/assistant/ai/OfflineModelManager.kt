package com.nova.assistant.ai

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/** Downloads the open-weight Qwen3 0.6B INT4 LiteRT-LM model once for fully local inference. */
class OfflineModelManager(context: Context) {
    private val appContext = context.applicationContext
    val modelFile: File get() = File(appContext.filesDir, MODEL_FILE_NAME)

    fun isDownloaded(): Boolean = modelFile.isFile && modelFile.length() > MIN_MODEL_BYTES

    suspend fun download(onProgress: (downloaded: Long, total: Long) -> Unit) = withContext(Dispatchers.IO) {
        if (isDownloaded()) return@withContext
        val partial = File(appContext.filesDir, "$MODEL_FILE_NAME.part")
        partial.delete()
        val connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
            connectTimeout = 30_000
            readTimeout = 60_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "NOVA-Android/3.1")
        }
        try {
            connection.connect()
            val code = connection.responseCode
            check(code in 200..299) { "Model download failed: HTTP $code" }
            val total = connection.contentLengthLong
            var downloaded = 0L
            connection.inputStream.use { input ->
                partial.outputStream().buffered().use { output ->
                    val buffer = ByteArray(1024 * 128)
                    while (true) {
                        currentCoroutineContext().ensureActive()
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        downloaded += count
                        onProgress(downloaded, total)
                    }
                    output.flush()
                }
            }
            check(downloaded > MIN_MODEL_BYTES && (total <= 0L || downloaded == total)) { "Downloaded model file is incomplete." }
            if (modelFile.exists()) modelFile.delete()
            check(partial.renameTo(modelFile)) { "Could not finalize model file." }
        } catch (t: Throwable) {
            partial.delete()
            throw t
        } finally {
            connection.disconnect()
        }
    }

    fun delete() {
        modelFile.delete()
        File(appContext.filesDir, "$MODEL_FILE_NAME.part").delete()
    }

    companion object {
        const val MODEL_FILE_NAME = "nova_qwen3_0.6b_int4.litertlm"
        const val MODEL_SIZE_LABEL = "حدود ۳۲۸ مگابایت"
        private const val MIN_MODEL_BYTES = 100L * 1024L * 1024L
        const val MODEL_URL = "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/main/Qwen3-0.6B_dynamic_wi4b32_afp32.litertlm?download=true"
    }
}
