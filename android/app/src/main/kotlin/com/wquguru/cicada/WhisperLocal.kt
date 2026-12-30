package com.wquguru.cicada

import android.content.Context
import cicada.LocalHeard
import cicada.LocalHearing
import cicada.Log
import com.k2fsa.sherpa.onnx.FeatureConfig
import com.k2fsa.sherpa.onnx.OfflineModelConfig
import com.k2fsa.sherpa.onnx.OfflineRecognizer
import com.k2fsa.sherpa.onnx.OfflineRecognizerConfig
import com.k2fsa.sherpa.onnx.OfflineWhisperModelConfig
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class WhisperLocal(
    private val context: Context,
    private val onStateChanged: () -> Unit,
) : LocalHearing {

    private data class ModelFile(val name: String, val url: String, val minBytes: Long)

    private val files = listOf(
        ModelFile("small-encoder.int8.onnx", "https://huggingface.co/csukuangfj/sherpa-onnx-whisper-small/resolve/main/small-encoder.int8.onnx", 100_000_000L),
        ModelFile("small-decoder.int8.onnx", "https://huggingface.co/csukuangfj/sherpa-onnx-whisper-small/resolve/main/small-decoder.int8.onnx", 200_000_000L),
        ModelFile("small-tokens.txt", "https://huggingface.co/csukuangfj/sherpa-onnx-whisper-small/resolve/main/small-tokens.txt", 500_000L),
    )

    private val dir = File(context.filesDir, "models/whisper-small")
    private val dlPool = Executors.newSingleThreadExecutor { r -> Thread(r, "WhisperDownload").apply { isDaemon = true } }
    private val lock = Any()
    private var recognizer: OfflineRecognizer? = null
    private var recConfig: OfflineRecognizerConfig? = null
    private var currentLang = ""

    @Volatile var downloading = false; private set
    @Volatile var progress = 0f; private set
    @Volatile var downloadedMb = 0L; private set
    @Volatile var totalMb = 358L; private set
    @Volatile var error: String? = null; private set

    override val ready: Boolean
        get() = files.all { f -> File(dir, f.name).let { it.isFile && it.length() >= f.minBytes } }

    fun warm() {
        if (ready && recognizer == null) dlPool.execute { ensureRecognizer() }
    }

    fun startDownload() {
        if (downloading || ready) return
        downloading = true
        error = null
        progress = 0f
        downloadedMb = 0L
        onStateChanged()
        dlPool.execute {
            try {
                dir.mkdirs()
                val sizes = LongArray(files.size)
                val done = LongArray(files.size)
                for (i in files.indices) {
                    val f = files[i]
                    val target = File(dir, f.name)
                    if (target.isFile && target.length() >= f.minBytes) {
                        sizes[i] = target.length()
                        done[i] = target.length()
                        continue
                    }
                    sizes[i] = f.minBytes
                }
                for (i in files.indices) {
                    val f = files[i]
                    val target = File(dir, f.name)
                    if (target.isFile && target.length() >= f.minBytes) continue
                    val part = File(dir, f.name + ".part")
                    downloadFile(f.url, part) { got, total ->
                        if (total > 0) sizes[i] = total
                        done[i] = got
                        val totalAll = sizes.sum().coerceAtLeast(1L)
                        val doneAll = done.sum()
                        totalMb = totalAll / (1024 * 1024)
                        downloadedMb = doneAll / (1024 * 1024)
                        progress = (doneAll.toFloat() / totalAll.toFloat()).coerceIn(0f, 1f)
                        onStateChanged()
                    }
                    if (!part.renameTo(target)) {
                        part.copyTo(target, overwrite = true)
                        part.delete()
                    }
                }
                ensureRecognizer()
                progress = 1f
                Log.d("whisper: model ready")
            } catch (e: Exception) {
                Log.d("whisper: download failed ${e.message}")
                error = e.message ?: "Download failed"
            } finally {
                downloading = false
                onStateChanged()
            }
        }
    }

    private fun downloadFile(urlStr: String, out: File, onProgress: (Long, Long) -> Unit) {
        var current = urlStr
        var redirects = 0
        var conn: HttpURLConnection
        while (true) {
            conn = (URL(current).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = false
            }
            val code = conn.responseCode
            if (code in 300..399) {
                val loc = conn.getHeaderField("Location") ?: error("Redirect without location")
                conn.disconnect()
                current = URL(URL(current), loc).toString()
                if (++redirects > 8) error("Too many redirects")
                continue
            }
            if (code !in 200..299) {
                conn.disconnect()
                error("HTTP $code")
            }
            break
        }
        try {
            val total = conn.contentLengthLong
            var got = 0L
            var lastReport = 0L
            conn.inputStream.use { input ->
                FileOutputStream(out).use { fos ->
                    val buf = ByteArray(64 * 1024)
                    while (true) {
                        val n = input.read(buf)
                        if (n <= 0) break
                        fos.write(buf, 0, n)
                        got += n
                        val now = System.currentTimeMillis()
                        if (now - lastReport >= 250) {
                            lastReport = now
                            onProgress(got, total)
                        }
                    }
                }
            }
            onProgress(got, total)
        } finally {
            conn.disconnect()
        }
    }

    private fun ensureRecognizer(): OfflineRecognizer? = synchronized(lock) {
        recognizer?.let { return it }
        if (!ready) return null
        val t = System.currentTimeMillis()
        val whisper = OfflineWhisperModelConfig().apply {
            encoder = File(dir, "small-encoder.int8.onnx").absolutePath
            decoder = File(dir, "small-decoder.int8.onnx").absolutePath
            language = ""
            task = "transcribe"
        }
        val model = OfflineModelConfig().apply {
            this.whisper = whisper
            tokens = File(dir, "small-tokens.txt").absolutePath
            modelType = "whisper"
            numThreads = 4
            debug = false
        }
        val cfg = OfflineRecognizerConfig().apply {
            featConfig = FeatureConfig(sampleRate = 16000, featureDim = 80)
            modelConfig = model
            decodingMethod = "greedy_search"
        }
        return try {
            OfflineRecognizer(null, cfg).also {
                recognizer = it
                recConfig = cfg
                currentLang = ""
                Log.d("whisper: loaded in ${System.currentTimeMillis() - t} ms")
            }
        } catch (e: Throwable) {
            Log.d("whisper: load failed ${e.message}")
            null
        }
    }

    override fun transcribe(pcm16k: ShortArray, languageHint: String?): LocalHeard? {
        if (pcm16k.isEmpty()) return null
        val rec = ensureRecognizer() ?: return null
        val samples = FloatArray(pcm16k.size) { pcm16k[it] / 32768f }
        val wantLang = when (languageHint?.lowercase()) {
            "vi" -> "vi"
            "zh", "zh-cn", "zh-tw" -> "zh"
            else -> ""
        }
        return synchronized(lock) {
            if (wantLang != currentLang) {
                recConfig?.let { cfg ->
                    cfg.modelConfig.whisper.language = wantLang
                    rec.setConfig(cfg)
                    currentLang = wantLang
                }
            }
            val stream = rec.createStream()
            try {
                stream.acceptWaveform(samples, 16000)
                rec.decode(stream)
                val res = rec.getResult(stream)
                val text = res.text.trim()
                if (text.isEmpty() || isNonSpeech(text)) return null
                val lang = normalizeLang(languageHint ?: res.lang)
                if (languageHint == null && lang != "vi" && lang != "zh-CN") return null
                LocalHeard(lang, text)
            } finally {
                stream.release()
            }
        }
    }

    private fun isNonSpeech(text: String): Boolean {
        val t = text.trim()
        if ((t.startsWith("(") && t.endsWith(")")) || (t.startsWith("[") && t.endsWith("]"))) return true
        if ((t.startsWith("（") && t.endsWith("）")) || (t.startsWith("【") && t.endsWith("】"))) return true
        return false
    }

    private fun normalizeLang(raw: String): String {
        val code = raw.trim().lowercase().removePrefix("<|").removeSuffix("|>")
        return when {
            code.isEmpty() -> "auto"
            code == "zh" || code.startsWith("zh-") -> "zh-CN"
            else -> code.substringBefore('-')
        }
    }
}
