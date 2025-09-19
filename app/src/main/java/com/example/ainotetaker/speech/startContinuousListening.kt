package com.example.ainotetaker.speech

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import java.util.Locale

@SuppressLint("ComposableNaming")
fun startContinuousListening(
    context: Context,
    onResult: (String) -> Unit,
    onPartial: (String) -> Unit
): SpeechRecognizer {
    val speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)

    val recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
    }

    speechRecognizer.setRecognitionListener(object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}

        override fun onError(error: Int) {
            // restart on error
            speechRecognizer.startListening(recognizerIntent)
        }

        override fun onResults(results: Bundle?) {
            val final = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            if (final != null) {
                onResult(final) // append final text
            }
            // restart listening again
            speechRecognizer.startListening(recognizerIntent)
        }

        override fun onPartialResults(partialResults: Bundle?) {
            val partial =
                partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
            if (partial != null) {
                onPartial(partial) // update UI with live partials
            }
        }

        override fun onEvent(eventType: Int, params: Bundle?) {}
    })

    speechRecognizer.startListening(recognizerIntent)
    return speechRecognizer
}
