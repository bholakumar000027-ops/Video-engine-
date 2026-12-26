package com.example.engine

import android.content.Context
import android.media.MediaRecorder
import android.os.Build
import java.io.File

class AudioRecorderEngine(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    var isRecording: Boolean = false
        private set

    fun startRecording(): Result<File> = runCatching {
        stopRecording()
        val outDir = File(context.filesDir, "voiceovers").apply { mkdirs() }
        val file = File(outDir, "vo_${System.currentTimeMillis()}.m4a")
        val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        mr.setAudioSource(MediaRecorder.AudioSource.MIC)
        mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
        mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
        mr.setAudioEncodingBitRate(128_000)
        mr.setAudioSamplingRate(44_100)
        mr.setOutputFile(file.absolutePath)
        mr.prepare()
        mr.start()
        recorder = mr
        currentFile = file
        isRecording = true
        file
    }

    fun getMaxAmplitudeNormalized(): Float {
        if (!isRecording) return 0f
        return runCatching {
            val raw = recorder?.maxAmplitude ?: 0
            (raw / 32767f).coerceIn(0f, 1f)
        }.getOrDefault(0f)
    }

    fun stopRecording(): File? {
        if (!isRecording) return null
        isRecording = false
        runCatching {
            recorder?.stop()
        }
        runCatching {
            recorder?.release()
        }
        recorder = null
        return currentFile
    }

    fun release() {
        stopRecording()
    }
}
