package com.nova.assistant.ai

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Single on-device conversation. User text is processed locally and is not sent to a server. */
object OfflineAIEngine {
    private val mutex = Mutex()
    private var engine: Engine? = null
    private var conversation: Conversation? = null
    private var loadedPath: String? = null

    suspend fun reply(context: Context, systemPrompt: String, userText: String): String = withContext(Dispatchers.Default) {
        mutex.withLock {
            val manager = OfflineModelManager(context)
            check(manager.isDownloaded()) { "Offline model is not installed." }
            val path = manager.modelFile.absolutePath
            if (conversation == null || loadedPath != path) {
                closeLocked()
                val candidate = Engine(
                    EngineConfig(
                        modelPath = path,
                        backend = Backend.CPU(),
                        cacheDir = context.cacheDir.absolutePath,
                    )
                )
                try {
                    candidate.initialize()
                    val chat = candidate.createConversation(
                        ConversationConfig(
                            systemInstruction = Contents.of(
                                "You are NOVA, a natural, friendly Android voice assistant. " +
                                    "Reply in the same language as the latest user message (Persian or English). " +
                                    "Be concise and conversational. Do not output JSON or markdown unless asked. " +
                                    "Never claim to have performed phone actions.\n\n" + systemPrompt
                            ),
                            samplerConfig = SamplerConfig(topK = 24, topP = 0.85, temperature = 0.7),
                        )
                    )
                    engine = candidate
                    conversation = chat
                    loadedPath = path
                } catch (t: Throwable) {
                    runCatching { candidate.close() }
                    throw t
                }
            }
            val answer = conversation!!.sendMessage(userText).text.trim()
            answer.ifBlank { "متوجه شدم؛ می‌تونی کمی بیشتر توضیح بدی؟" }
        }
    }

    suspend fun release() = withContext(Dispatchers.Default) {
        mutex.withLock { closeLocked() }
    }

    private fun closeLocked() {
        runCatching { conversation?.close() }
        conversation = null
        runCatching { engine?.close() }
        engine = null
        loadedPath = null
    }
}
