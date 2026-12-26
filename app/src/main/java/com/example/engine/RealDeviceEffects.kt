package com.example.engine

import androidx.compose.ui.graphics.ColorMatrix
import com.example.model.ColorGradeState

/**
 * Builds a real GPU ColorMatrix combining exposure, brightness, contrast,
 * saturation, temperature, tint, highlights, shadows, whites, and blacks.
 */
fun buildGradingColorMatrix(grade: ColorGradeState): ColorMatrix {
    val exposureGain = Math.pow(2.0, (grade.exposure * 0.9f).toDouble()).toFloat()
    val c = (grade.contrast * exposureGain).coerceIn(0.35f, 2.5f)
    val t = 0.5f * (1f - grade.contrast) * 255f
    val brightOffset = (grade.brightness * 120f) +
        (grade.whites * 26f) +
        (grade.blacks * 22f) +
        (grade.highlights * 18f) +
        (grade.shadows * 18f)

    val rWarm = (1f + grade.temperature * 0.24f + grade.tint * 0.08f).coerceIn(0.55f, 1.45f)
    val gTint = (1f - grade.tint * 0.14f).coerceIn(0.65f, 1.35f)
    val bCool = (1f - grade.temperature * 0.24f + grade.tint * 0.06f).coerceIn(0.55f, 1.45f)

    val sat = ColorMatrix().apply { setToSaturation(grade.saturation.coerceIn(0f, 2.2f)) }
    val tone = ColorMatrix(
        floatArrayOf(
            c * rWarm, 0f, 0f, 0f, t + brightOffset,
            0f, c * gTint, 0f, 0f, t + brightOffset,
            0f, 0f, c * bCool, 0f, t + brightOffset,
            0f, 0f, 0f, 1f, 0f,
        )
    )
    tone.timesAssign(sat)
    return tone
}
