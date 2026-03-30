package com.s14p21a404.shutter.presentation.overlay

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.animation.LinearInterpolator
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.s14p21a404.shutter.data.detector.real.RealDeepfakeDetector

/**
 * 레퍼런스 기반 스캐닝 인디케이터.
 *
 * 흰색(80%) 반투명 + backdrop-blur + rounded-2xl 카드:
 * ┌────────────────────────┐
 * │  [로고]  |||||||||||   │  ← 로고 아이콘 + 음파 애니메이션
 * │  ⟳ 대화 내용 분석      │  ← 스피너 + 텍스트
 * └────────────────────────┘
 * 
 * 변경 후
 * ┌─────────────────────────────┐
 * │  대화 내용 분석  |||||||||||  │  ← 텍스트 + 음파 애니메이션
 * │  딥페이크 탐지  [ㅁㅁㅁㅁ]     │  ← 텍스트 + progress bar(칸 개수 : RealDeepfakeDetector.BUFFER_SIZE)
 * └─────────────────────────────┘
 * 
 */
class ScanningPillView(context: Context) : LinearLayout(context) {

    private val waveView: SoundWaveView
    private var progressBarContainer: LinearLayout? = null

    init {
        orientation = VERTICAL
        gravity = Gravity.START

        // 카드 배경: white/80% + rounded 16dp + 그림자
        val cardBg = GradientDrawable().apply {
            setColor(Color.parseColor("#CCF0F0F0")) // white/80%
            cornerRadius = dpToPx(16).toFloat()
            setStroke(dpToPx(1), Color.parseColor("#1AF3F4F6")) // border-gray-100 / ~10%
        }
        background = cardBg
        elevation = dpToPx(4).toFloat()

        val hPad = dpToPx(16)
        val vPad = dpToPx(12)
        setPadding(hPad, vPad, hPad, vPad)

        // ── Row 1: "대화 내용 분석" + 음파 애니메이션 ──
        val row1 = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        // "대화 내용 분석" 텍스트
        val label1Tv = TextView(context).apply {
            text = "대화 내용 분석"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(Color.parseColor("#4B5563")) // gray-600
        }
        row1.addView(label1Tv, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            marginEnd = dpToPx(8)
        })

        // 음파 애니메이션 (가로 넓게)
        waveView = SoundWaveView(context)
        row1.addView(waveView, LayoutParams(dpToPx(110), dpToPx(24)))

        addView(row1, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            bottomMargin = dpToPx(8)
        })

        // ── Row 2: "딥페이크 탐지" + 프로그레스바 ──
        val row2 = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        // "딥페이크 탐지" 텍스트
        val label2Tv = TextView(context).apply {
            text = "딥페이크 탐지"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(Color.parseColor("#4B5563")) // gray-600
        }
        row2.addView(label2Tv, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            marginEnd = dpToPx(8)
        })

        progressBarContainer = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        
        val maxBlocks = RealDeepfakeDetector.BUFFER_SIZE
        for (i in 0 until maxBlocks) {
            val block = View(context).apply {
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#E5E7EB")) // gray-200 base
                    cornerRadius = dpToPx(4).toFloat()
                }
            }
            // 음파 애니메이션과 같은 너비를 가져가기 위해 weight 사용
            val params = LayoutParams(0, dpToPx(8), 1f)
            if (i < maxBlocks - 1) {
                params.marginEnd = dpToPx(4)
            }
            progressBarContainer?.addView(block, params)
        }
        // 전체 길이를 waveView 길이(110dp)에 맞춤
        row2.addView(progressBarContainer, LayoutParams(dpToPx(110), LayoutParams.WRAP_CONTENT))

        addView(row2, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))

        // 안드로이드 스튜디오 미리보기(Design 탭)에서 데이터 연동 UI를 확인하기 위한 코드
        if (isInEditMode) {
            // 임의의 데이터: 가짜(true), 진짜(false)를 넣어서 1번째와 2번째 탭 색상 표시
            updateDeepfakeProgress(listOf(true, false))
        }
    }

    /**
     * 진행 상황 및 각 판별 결과에 따라 프로그레스 바의 칸 색상을 채움
     * @param history 진행된 칸들의 참거짓 이력 리스트 (가짜면 true, 진짜면 false)
     */
    fun updateDeepfakeProgress(history: List<Boolean>) {
        val container = progressBarContainer ?: return
        val maxBlocks = container.childCount

        for (i in 0 until maxBlocks) {
            val block = container.getChildAt(i)
            
            val bg = GradientDrawable().apply {
                if (i < history.size) {
                    val isFake = history[i]
                    // 가짜면 분홍색(#D03770), 진짜면 파란색(#6CAEEA)
                    val color = if (isFake) Color.parseColor("#D03770") else Color.parseColor("#6CAEEA")
                    setColor(color)
                } else {
                    setColor(Color.parseColor("#E5E7EB")) // 회색 빈칸
                }
                cornerRadius = dpToPx(4).toFloat()
            }
            block.background = bg
        }
    }

    fun startAnimation() {
        waveView.startAnimation()
    }

    fun stopAnimation() {
        waveView.stopAnimation()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        stopAnimation()
    }

    private fun dpToPx(dp: Int): Int = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP, dp.toFloat(),
        context.resources.displayMetrics
    ).toInt()


    // ─────────────────────────────────────────────
    // 내부: 음파 애니메이션
    // ─────────────────────────────────────────────

    /**
     * Home 페이지 시그니처 음파 애니메이션과 동일한 디자인.
     * 28개 세로 바, blue(#6CAEEA)/pink(#D03770) 교차 색상,
     * sin(phase + i*0.45) 패턴, 1400ms 주기.
     */
    private class SoundWaveView(context: Context) : View(context) {
        // Home 페이지와 동일한 바 스케일 (28개)
        private val barScales = floatArrayOf(
            0.55f, 0.9f, 0.45f, 1.0f, 0.6f, 0.8f, 0.4f, 0.95f, 0.65f, 0.5f,
            0.85f, 0.4f, 1.0f, 0.55f, 0.75f, 0.45f, 0.9f, 0.6f, 0.5f, 0.85f,
            0.7f, 0.4f, 1.0f, 0.5f, 0.8f, 0.6f, 0.9f, 0.45f
        )
        private val barCount = barScales.size

        // Home 페이지와 동일한 색상 패턴 (7개 순환)
        private val barColors = intArrayOf(
            Color.parseColor("#6CAEEA"),
            Color.parseColor("#D03770"),
            Color.parseColor("#6CAEEA"),
            Color.parseColor("#D03770"),
            Color.parseColor("#6CAEEA"),
            Color.parseColor("#D03770"),
            Color.parseColor("#6CAEEA")
        )

        private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
        }

        private var phase = 0f
        private var animator: ValueAnimator? = null

        fun startAnimation() {
            animator?.cancel()
            animator = ValueAnimator.ofFloat(0f, (2 * Math.PI).toFloat()).apply {
                duration = 1400
                repeatCount = ValueAnimator.INFINITE
                repeatMode = ValueAnimator.RESTART
                interpolator = LinearInterpolator()
                addUpdateListener { anim ->
                    phase = anim.animatedValue as Float
                    invalidate()
                }
                start()
            }
        }

        fun stopAnimation() {
            animator?.cancel()
            animator = null
        }

        override fun onDetachedFromWindow() {
            super.onDetachedFromWindow()
            stopAnimation()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            if (w <= 0 || h <= 0) return

            // Home 페이지와 동일: barWidth ≈ 4dp 비율, gap ≈ 3dp 비율
            // 전체 폭에 맞게 스케일링
            val totalUnits = barCount * 4f + (barCount - 1) * 3f // 4dp bar + 3dp gap 비율
            val unit = w / totalUnits
            val barWidth = unit * 4f
            val gap = unit * 3f
            val radius = barWidth / 2f

            for (i in 0 until barCount) {
                val x = i * (barWidth + gap)
                // Home 페이지와 동일한 높이 계산: sin(phase + i * 0.45) 패턴
                val heightFraction = ((Math.sin((phase + i * 0.45f).toDouble()).toFloat() + 1f) / 2f) * barScales[i] * 0.8f + 0.1f
                val barH = h * heightFraction
                val top = (h - barH) / 2f  // 수직 중앙 정렬

                barPaint.shader = null
                barPaint.color = barColors[i % barColors.size]

                canvas.drawRoundRect(x, top, x + barWidth, top + barH, radius, radius, barPaint)
            }
        }
    }

}
