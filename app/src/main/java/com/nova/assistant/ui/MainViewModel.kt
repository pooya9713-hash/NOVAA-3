package com.nova.assistant.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nova.assistant.NovaApp
import com.nova.assistant.ai.OfflineModelManager
import com.nova.assistant.ai.OfflineAIEngine
import kotlinx.coroutines.flow.MutableStateFlow
import com.nova.assistant.data.CustomCommand
import com.nova.assistant.data.NovaSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    val a = app as NovaApp
    val settings: StateFlow<NovaSettings> = a.settings.flow.stateIn(viewModelScope, SharingStarted.Eagerly, NovaSettings())
    val commands = a.db.commands().all().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    val history = a.db.history().all().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val offlineManager = OfflineModelManager(a)
    val localModelReady = MutableStateFlow(offlineManager.isDownloaded())
    val modelDownloadProgress = MutableStateFlow(-1f)
    val modelStatus = MutableStateFlow("")

    fun downloadOfflineModel() {
        if (modelDownloadProgress.value >= 0f) return
        viewModelScope.launch {
            modelDownloadProgress.value = 0f
            modelStatus.value = "در حال دانلود مدل..."
            try {
                offlineManager.download { done, total ->
                    modelDownloadProgress.value = if (total > 0) (done.toFloat() / total).coerceIn(0f, 1f) else 0f
                }
                localModelReady.value = true
                modelStatus.value = "مدل نصب شد؛ مکالمه هوشمند آفلاین آماده است."
            } catch (t: Throwable) {
                modelStatus.value = "دانلود کامل نشد: ${t.message ?: "خطای نامشخص"}"
            } finally {
                modelDownloadProgress.value = -1f
            }
        }
    }

    fun deleteOfflineModel() {
        viewModelScope.launch {
            OfflineAIEngine.release()
            offlineManager.delete()
            localModelReady.value = false
            modelStatus.value = "مدل آفلاین حذف شد."
        }
    }

    fun save(s: NovaSettings) { viewModelScope.launch { a.settings.save(s) } }
    fun upsert(c: CustomCommand) { viewModelScope.launch { a.db.commands().upsert(c) } }
    fun delete(c: CustomCommand) { viewModelScope.launch { a.db.commands().delete(c) } }
    fun clearHistory() { viewModelScope.launch { a.db.history().clear() } }
    fun setApiKey(k: String) = a.secure.put("api_key", k.trim())
    fun hasApiKey() = a.secure.has("api_key")
}
