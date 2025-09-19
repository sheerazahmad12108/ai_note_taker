package com.example.ainotetaker.utils

import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.net.Uri
import org.vosk.Model
import org.vosk.Recognizer
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder

/** Copy picked URI to local file */
fun copyUriToFile(context: Context, uri: Uri): File {
    val inputStream = context.contentResolver.openInputStream(uri)!!
    val outputFile = File(context.cacheDir, "input_audio")
    FileOutputStream(outputFile).use { output ->
        inputStream.copyTo(output)
    }
    inputStream.close()
    return outputFile
}

data class PcmData(
    val file: File,
    val sampleRate: Int,
    val channels: Int
)

/** Decode audio (mp3/aac/etc.) to raw PCM using MediaExtractor + MediaCodec */
fun decodeAudioToPCMComplete(context: Context, inputFile: File, outputFile: File): PcmData {
    val extractor = MediaExtractor()
    extractor.setDataSource(inputFile.absolutePath)

    var trackIndex = -1
    var format: MediaFormat? = null
    for (i in 0 until extractor.trackCount) {
        val f = extractor.getTrackFormat(i)
        val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
        if (mime.startsWith("audio/")) {
            trackIndex = i
            format = f
            break
        }
    }
    if (trackIndex < 0 || format == null) throw RuntimeException("No audio track found")

    extractor.selectTrack(trackIndex)
    val mime = format.getString(MediaFormat.KEY_MIME)!!
    val codec = MediaCodec.createDecoderByType(mime)
    codec.configure(format, null, null, 0)
    codec.start()

    val bufferInfo = MediaCodec.BufferInfo()
    val outputStream = FileOutputStream(outputFile)

    var sawInputEOS = false
    var sawOutputEOS = false

    while (!sawOutputEOS) {
        if (!sawInputEOS) {
            val inputBufferIndex = codec.dequeueInputBuffer(10000)
            if (inputBufferIndex >= 0) {
                val inputBuffer = codec.getInputBuffer(inputBufferIndex)!!
                val sampleSize = extractor.readSampleData(inputBuffer, 0)
                if (sampleSize < 0) {
                    codec.queueInputBuffer(inputBufferIndex, 0, 0, 0,
                        MediaCodec.BUFFER_FLAG_END_OF_STREAM
                    )
                    sawInputEOS = true
                } else {
                    codec.queueInputBuffer(
                        inputBufferIndex, 0, sampleSize, extractor.sampleTime, 0
                    )
                    extractor.advance()
                }
            }
        }

        val outputBufferIndex = codec.dequeueOutputBuffer(bufferInfo, 10000)
        if (outputBufferIndex >= 0) {
            val outputBuffer = codec.getOutputBuffer(outputBufferIndex)!!
            val chunk = ByteArray(bufferInfo.size)
            outputBuffer.get(chunk)
            outputBuffer.clear()

            if (chunk.isNotEmpty()) {
                outputStream.write(chunk)
            }

            codec.releaseOutputBuffer(outputBufferIndex, false)
            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                sawOutputEOS = true
            }
        }
    }

    outputStream.close()
    codec.stop()
    codec.release()
    extractor.release()

    val sr = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
    val ch = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

    return PcmData(outputFile, sr, ch)
}

fun toPcm16Mono(input: ByteArray, channels: Int): ShortArray {
    val shorts = ShortArray(input.size / 2)
    ByteBuffer.wrap(input).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shorts)

    return if (channels == 2) {
        ShortArray(shorts.size / 2) { i ->
            ((shorts[i * 2].toInt() + shorts[i * 2 + 1].toInt()) / 2).toShort()
        }
    } else {
        shorts
    }
}

fun resampleTo16k(input: ShortArray, srcRate: Int): ShortArray {
    if (srcRate == 16000) return input
    val ratio = srcRate.toDouble() / 16000.0
    val out = ShortArray((input.size / ratio).toInt())
    for (i in out.indices) {
        out[i] = input[(i * ratio).toInt()]
    }
    return out
}

/** Convert PCM to WAV (16kHz mono) */
fun convertPCMToWav(
    pcmData: PcmData,
    wavFile: File,
    targetRate: Int = 16000,
    targetChannels: Int = 1
) {
    val raw = pcmData.file.readBytes()
    val mono = toPcm16Mono(raw, pcmData.channels)
    val resampled = resampleTo16k(mono, pcmData.sampleRate)

    val totalAudioLen = resampled.size * 2L
    val totalDataLen = totalAudioLen + 36
    val byteRate = 16 * targetRate * targetChannels / 8

    val header = ByteArray(44)
    val fos = FileOutputStream(wavFile)
    val bos = BufferedOutputStream(fos)

    writeString(header, 0, "RIFF")
    writeInt(header, 4, totalDataLen.toInt())
    writeString(header, 8, "WAVE")
    writeString(header, 12, "fmt ")
    writeInt(header, 16, 16)
    writeShort(header, 20, 1.toShort())
    writeShort(header, 22, targetChannels.toShort())
    writeInt(header, 24, targetRate)
    writeInt(header, 28, byteRate)
    writeShort(header, 32, (targetChannels * 16 / 8).toShort())
    writeShort(header, 34, 16.toShort())
    writeString(header, 36, "data")
    writeInt(header, 40, totalAudioLen.toInt())

    bos.write(header, 0, 44)

    val bb = ByteBuffer.allocate(resampled.size * 2).order(ByteOrder.LITTLE_ENDIAN)
    resampled.forEach { bb.putShort(it) }
    bos.write(bb.array())

    bos.close()
}

private fun writeInt(data: ByteArray, offset: Int, value: Int) {
    data[offset] = (value and 0xff).toByte()
    data[offset + 1] = ((value shr 8) and 0xff).toByte()
    data[offset + 2] = ((value shr 16) and 0xff).toByte()
    data[offset + 3] = ((value shr 24) and 0xff).toByte()
}

private fun writeShort(data: ByteArray, offset: Int, value: Short) {
    data[offset] = (value.toInt() and 0xff).toByte()
    data[offset + 1] = ((value.toInt() shr 8) and 0xff).toByte()
}

private fun writeString(data: ByteArray, offset: Int, value: String) {
    for (i in value.indices) {
        data[offset + i] = value[i].code.toByte()
    }
}

/** Transcribe audio with Vosk */
fun transcribeWithVosk(context: Context, wavFile: File): String {

    val modelDir = File(context.filesDir, "model-en-us")
    copyAssetFolderToFilesDir(context, "model-en-us", modelDir)

    val model = Model(modelDir.absolutePath)

//    val modelPath = File(context.filesDir, "model") // <-- put your vosk model folder here
//    if (!modelPath.exists()) throw RuntimeException("Vosk model not found in ${modelPath.absolutePath}")
//
//    val model = Model(modelPath.absolutePath)
    val recognizer = Recognizer(model, 16000.0f)

    val inputStream = BufferedInputStream(FileInputStream(wavFile))
    val buffer = ByteArray(4096)
    val sb = StringBuilder()
    var bytesRead: Int

    while (inputStream.read(buffer).also { bytesRead = it } >= 0) {
        if (recognizer.acceptWaveForm(buffer, bytesRead)) {
            sb.append(recognizer.result).append("\n")
        }
    }
    sb.append(recognizer.finalResult)
    inputStream.close()
    recognizer.close()
    model.close()

    return sb.toString()
}

fun copyAssetFolderToFilesDir(context: Context, assetFolder: String, outDir: File) {
    if (outDir.exists()) return  // already copied

    outDir.mkdirs()
    val assetManager = context.assets
    val files = assetManager.list(assetFolder) ?: return

    for (filename in files) {
        val inPath = if (assetFolder.isEmpty()) filename else "$assetFolder/$filename"
        val outFile = File(outDir, filename)

        val children = assetManager.list(inPath)
        if (children.isNullOrEmpty()) {
            // It's a file
            assetManager.open(inPath).use { `in` ->
                FileOutputStream(outFile).use { out ->
                    `in`.copyTo(out)
                }
            }
        } else {
            // It's a folder
            copyAssetFolderToFilesDir(context, inPath, outFile)
        }
    }
}

fun decodeAudioFromVideo(context: Context, videoFile: File, outputFile: File): PcmData {
    val extractor = MediaExtractor()
    extractor.setDataSource(videoFile.absolutePath)

    // Find audio track
    var trackIndex = -1
    var format: MediaFormat? = null
    for (i in 0 until extractor.trackCount) {
        val f = extractor.getTrackFormat(i)
        val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
        if (mime.startsWith("audio/")) {
            trackIndex = i
            format = f
            break
        }
    }
    if (trackIndex < 0 || format == null) throw RuntimeException("No audio track found in video")

    extractor.selectTrack(trackIndex)
    val mime = format.getString(MediaFormat.KEY_MIME)!!
    val codec = MediaCodec.createDecoderByType(mime)
    codec.configure(format, null, null, 0)
    codec.start()

    val bufferInfo = MediaCodec.BufferInfo()
    val outputStream = FileOutputStream(outputFile)

    var sawInputEOS = false
    var sawOutputEOS = false

    while (!sawOutputEOS) {
        if (!sawInputEOS) {
            val inputBufferIndex = codec.dequeueInputBuffer(10000)
            if (inputBufferIndex >= 0) {
                val inputBuffer = codec.getInputBuffer(inputBufferIndex)!!
                val sampleSize = extractor.readSampleData(inputBuffer, 0)
                if (sampleSize < 0) {
                    codec.queueInputBuffer(inputBufferIndex, 0, 0, 0,
                        MediaCodec.BUFFER_FLAG_END_OF_STREAM
                    )
                    sawInputEOS = true
                } else {
                    codec.queueInputBuffer(
                        inputBufferIndex, 0, sampleSize, extractor.sampleTime, 0
                    )
                    extractor.advance()
                }
            }
        }

        val outputBufferIndex = codec.dequeueOutputBuffer(bufferInfo, 10000)
        if (outputBufferIndex >= 0) {
            val outputBuffer = codec.getOutputBuffer(outputBufferIndex)!!
            val chunk = ByteArray(bufferInfo.size)
            outputBuffer.get(chunk)
            outputBuffer.clear()

            if (chunk.isNotEmpty()) {
                outputStream.write(chunk)
            }

            codec.releaseOutputBuffer(outputBufferIndex, false)
            if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                sawOutputEOS = true
            }
        }
    }

    outputStream.close()
    codec.stop()
    codec.release()
    extractor.release()

    val sr = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
    val ch = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)

    return PcmData(outputFile, sr, ch)
}
