package com.wquguru.cicada

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import cicada.Strings.L
import cicada.Strings.LF
import cicada.TranscriptLine

class FaceActivity : Activity() {
    private lateinit var ui: Ui
    private lateinit var theirLabel: TextView
    private lateinit var theirText: TextView
    private lateinit var theirSub: TextView
    private lateinit var myLabel: TextView
    private lateinit var myText: TextView
    private lateinit var mySub: TextView
    private lateinit var status: TextView
    private lateinit var hint: TextView
    private lateinit var holdVi: LinearLayout
    private lateinit var holdZh: LinearLayout
    private lateinit var holdViText: TextView
    private lateinit var holdZhText: TextView
    private lateinit var downloadBtn: LinearLayout
    private var activeHold: String? = null
    private var shown: String? = null
    private var unobserve: (() -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = Ui(this)
        window.statusBarColor = Palette.ground
        window.navigationBarColor = Palette.ground
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        theirLabel = ui.text("", 13f, Palette.secondary)
        theirText = ui.text("", 26f, Palette.ink, bold = true).apply { leading(1.3f) }
        theirSub = ui.text("", 14f, Palette.secondary).apply { leading(1.35f) }
        myLabel = ui.text("", 13f, Palette.secondary)
        myText = ui.text("", 22f, Palette.ink).apply { leading(1.4f) }
        mySub = ui.text("", 14f, Palette.secondary).apply { leading(1.35f) }
        status = ui.text("", 13f, Palette.secondary).apply { gravity = Gravity.CENTER; accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE }
        hint = ui.text("", 13f, Palette.secondary).apply { gravity = Gravity.CENTER }

        val theirs = ui.stack(8, theirLabel, theirText, theirSub).apply {
            background = ui.rounded(Palette.card, 28)
            setPadding(ui.dp(24), ui.dp(20), ui.dp(24), ui.dp(20))
            rotation = 180f
        }
        val mine = ui.stack(8, myLabel, myText, mySub).apply {
            background = ui.rounded(Palette.card, 28)
            setPadding(ui.dp(24), ui.dp(20), ui.dp(24), ui.dp(20))
        }

        holdViText = ui.text(L("按住说越南语"), 15f, android.graphics.Color.WHITE, bold = true).apply { gravity = Gravity.CENTER }
        holdVi = holdButton(holdViText) { isDown ->
            if (isDown) {
                activeHold = "vi"
                cicada.holdToSay(sourceLang = "vi", targetLang = "zh-CN", speaker = "me")
            } else {
                activeHold = null
                cicada.releaseToSay()
            }
            update()
        }

        holdZhText = ui.text(L("按住说中文"), 15f, android.graphics.Color.WHITE, bold = true).apply { gravity = Gravity.CENTER }
        holdZh = holdButton(holdZhText) { isDown ->
            if (isDown) {
                activeHold = "zh"
                cicada.holdToSay(sourceLang = "zh-CN", targetLang = "vi", speaker = "them")
            } else {
                activeHold = null
                cicada.releaseToSay()
            }
            update()
        }

        downloadBtn = ui.button(L("下载语音模型（约 358 MB）"), "primary") {
            cicada.whisper.startDownload()
            update()
        }.apply { visibility = View.GONE }

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(holdVi, LinearLayout.LayoutParams(0, ui.dp(64), 1f).apply { rightMargin = ui.dp(6) })
            addView(holdZh, LinearLayout.LayoutParams(0, ui.dp(64), 1f).apply { leftMargin = ui.dp(6) })
        }

        val close = ui.roundButton(R.drawable.i_close, L("收起")) { finish() }
        val middle = FrameLayout(this).apply {
            addView(status, FrameLayout.LayoutParams(-1, -2, Gravity.CENTER))
            addView(close, FrameLayout.LayoutParams(ui.dp(48), ui.dp(48), Gravity.END or Gravity.CENTER_VERTICAL))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(20))
            addView(theirs, LinearLayout.LayoutParams(-1, 0, 1.05f))
            addView(middle, LinearLayout.LayoutParams(-1, ui.dp(56)))
            addView(mine, LinearLayout.LayoutParams(-1, 0, 0.85f))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(0, ui.dp(16), 0, 0)
                addView(downloadBtn, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = ui.dp(10) })
                addView(buttonRow, LinearLayout.LayoutParams(-1, -2))
                addView(hint, LinearLayout.LayoutParams(-1, -2).apply { topMargin = ui.dp(10) })
            }, LinearLayout.LayoutParams(-1, -2))
        }

        setContentView(FrameLayout(this).apply {
            setBackgroundColor(Palette.ground)
            fitsSystemWindows = true
            addView(root, FrameLayout.LayoutParams(-1, -1))
        })
    }

    private fun holdButton(label: TextView, onHold: (Boolean) -> Unit): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(ui.dp(12), ui.dp(8), ui.dp(12), ui.dp(8))
            isClickable = true; isFocusable = true
            elevation = ui.dp(4).toFloat()
            addView(label)
            setOnTouchListener { v, e ->
                when (e.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onHold(true)
                        true
                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                        onHold(false)
                        true
                    }
                    else -> true
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!cicada.listen.listening || cicada.listen.sourceKind != "mic") { finish(); return }
        cicada.listen.ambientPaused = true
        unobserve = cicada.observe(::update)
        shown = null
        update()
    }

    override fun onPause() {
        super.onPause()
        cicada.listen.ambientPaused = false
        unobserve?.invoke()
        unobserve = null
    }

    private fun update() {
        val app = cicada
        val l = app.listen
        if (!l.listening) { finish(); return }
        val w = app.whisper
        val needModel = !app.ling.usable && !w.ready
        val line: TranscriptLine? = NotesViews.currentLines(app).lastOrNull()
        val key = listOf(
            line?.id, line?.shown, line?.dst, l.holding, l.saying, app.voice.speaking, l.sayProblem,
            activeHold, needModel, w.downloading, (w.progress * 100).toInt(), w.error,
        ).joinToString("|")
        if (key == shown) return
        shown = key

        val mine = line?.speaker == "me"
        val translated = line?.dst?.takeIf { it.isNotEmpty() && it != line.shown && it != line.src }

        theirLabel.text = "简体中文"
        theirText.text = when {
            line == null -> "…"
            mine -> translated ?: "…"
            else -> line.shown
        }
        theirSub.text = when {
            line == null -> ""
            mine -> line.shown
            else -> translated ?: ""
        }
        theirSub.visibility = if (theirSub.text.isEmpty()) View.GONE else View.VISIBLE

        myLabel.text = "Tiếng Việt"
        myText.text = when {
            line == null -> L("按住下方按钮说话，松开后自动翻译并朗读")
            mine -> line.shown
            else -> translated ?: line.shown
        }
        mySub.text = when {
            line == null -> ""
            mine -> translated ?: ""
            else -> line.shown
        }
        mySub.visibility = if (mySub.text.isEmpty()) View.GONE else View.VISIBLE
        myText.setTextColor(if (line == null) Palette.secondary else Palette.ink)

        if (needModel) {
            downloadBtn.visibility = if (w.downloading) View.GONE else View.VISIBLE
            (downloadBtn.getChildAt(0) as? TextView)?.text = if (w.error != null) L("重新下载") else L("下载语音模型（约 358 MB）")
            status.text = when {
                w.downloading -> LF("正在下载… %@ / %@ MB (%@%)", w.downloadedMb, w.totalMb, (w.progress * 100).toInt())
                w.error != null -> LF("下载失败：%@", w.error ?: "")
                else -> L("需要离线语音模型")
            }
            status.setTextColor(if (w.error != null) Palette.link else Palette.secondary)
        } else {
            downloadBtn.visibility = View.GONE
            status.text = l.sayProblem ?: when {
                l.holding -> if (activeHold == "zh") L("正在听中文…") else L("正在听越南语…")
                l.saying -> L("正在翻译…")
                app.voice.speaking -> L("正在朗读…")
                else -> L("已就绪")
            }
            status.setTextColor(if (l.sayProblem != null) Palette.link else Palette.secondary)
        }

        val viActive = l.holding && activeHold == "vi"
        val zhActive = l.holding && activeHold == "zh"
        holdVi.background = ui.ripple(ui.rounded(if (viActive) Palette.accent else Palette.ink, 24), 24, dark = true)
        holdZh.background = ui.ripple(ui.rounded(if (zhActive) Palette.accent else Palette.ink, 24), 24, dark = true)
        holdViText.setTextColor(if (viActive) Palette.ink else android.graphics.Color.WHITE)
        holdZhText.setTextColor(if (zhActive) Palette.ink else android.graphics.Color.WHITE)
        hint.text = if (l.holding) L("松开即可翻译并朗读") else L("按住按钮说话，松开后翻译")
    }
}
