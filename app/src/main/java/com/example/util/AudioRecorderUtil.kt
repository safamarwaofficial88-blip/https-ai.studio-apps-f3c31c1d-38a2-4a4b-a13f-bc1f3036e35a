package com.example.util

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import java.io.File

class AudioRecorderUtil(private val context: Context) {
    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var currentRecordingFile: File? = null

    fun startRecording(): File? {
        stopRecording()
        stopPlaying()

        val outputDir = File(context.cacheDir, "gulshan_audio")
        if (!outputDir.exists()) {
            outputDir.mkdirs()
        }

        val audioFile = File(outputDir, "order_voice_${System.currentTimeMillis()}.m4a")
        currentRecordingFile = audioFile

        return try {
            val recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            recorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(audioFile.absolutePath)
                prepare()
                start()
            }
            mediaRecorder = recorder
            audioFile
        } catch (e: Exception) {
            Log.e("AudioRecorderUtil", "Error starting recording", e)
            mediaRecorder?.release()
            mediaRecorder = null
            null
        }
    }

    fun stopRecording(): File? {
        return try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            currentRecordingFile
        } catch (e: Exception) {
            Log.e("AudioRecorderUtil", "Error stopping recording", e)
            mediaRecorder?.release()
            mediaRecorder = null
            currentRecordingFile
        }
    }

    fun playAudio(filePath: String, onCompletion: () -> Unit = {}) {
        stopPlaying()
        val file = File(filePath)
        if (!file.exists()) return

        try {
            mediaPlayer = MediaPlayer().apply {
                setDataSource(filePath)
                prepare()
                start()
                setOnCompletionListener {
                    stopPlaying()
                    onCompletion()
                }
            }
        } catch (e: Exception) {
            Log.e("AudioRecorderUtil", "Error playing audio", e)
        }
    }

    fun stopPlaying() {
        try {
            mediaPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                release()
            }
            mediaPlayer = null
        } catch (e: Exception) {
            Log.e("AudioRecorderUtil", "Error stopping audio player", e)
        }
    }

    fun release() {
        stopRecording()
        stopPlaying()
    }
}
