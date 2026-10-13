package com.example.replit_smish

import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import android.content.Context

class SmishingClassifier(context: Context) {

    private val appContext = context.applicationContext
    private val env: OrtEnvironment = OrtEnvironment.getEnvironment()
    private val session: OrtSession

    init {
        val modelBytes = appContext.assets.open("smishing_detector.onnx").use { it.readBytes() }
        session = env.createSession(modelBytes, OrtSession.SessionOptions())
    }

    fun classify(message: String): String {
        val cleaned = clean(message)

        OnnxTensor.createTensor(env, arrayOf(arrayOf(cleaned))).use { inputTensor ->
            session.run(mapOf("string_input" to inputTensor)).use { result ->
                val labelValue = result.get("output_label")
                    .orElseThrow { IllegalStateException("Model has no 'output_label' output — check names with Netron.") }
                    .value

                val label = when (labelValue) {
                    is Array<*> -> labelValue.getOrNull(0)?.toString() ?: "HAM"
                    is String -> labelValue
                    else -> labelValue.toString()
                }
                return label.uppercase()
            }
        }
    }

    private fun clean(text: String): String {
        val lower = text.lowercase()
        val stripped = lower.replace(Regex("[^a-z\\s]"), "")
        val words = stripped.split(Regex("\\s+")).filter { it.isNotBlank() }
        val stemmer = PorterStemmer()
        return words.joinToString(" ") { stemmer.stem(it) }
    }

    fun close() {
        session.close()
    }
}