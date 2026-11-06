package com.ramez.zitna.vues

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import com.ramez.zitna.R
import kotlin.math.min

/** Anneau de progression (objectif de récolte), animé à l'affichage. */
class AnneauView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val dp = resources.displayMetrics.density
    private val epaisseur = 11 * dp
    private val zone = RectF()

    private val pinceauFond = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = epaisseur
        color = Color.argb(51, 255, 255, 255)
    }
    private val pinceauProgres = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = epaisseur
        strokeCap = Paint.Cap.ROUND
        color = ContextCompat.getColor(context, R.color.or_huile)
    }
    private val pinceauTexte = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
        textSize = 24 * dp
    }
    private val pinceauSous = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 255, 255, 255)
        textAlign = Paint.Align.CENTER
        textSize = 11 * dp
    }

    private var progression = 0f
    var texte: String = ""
        set(v) { field = v; invalidate() }
    var sousTexte: String = ""
        set(v) { field = v; invalidate() }

    /** Version claire (sur fond blanc). */
    fun styleClair() {
        pinceauFond.color = ContextCompat.getColor(context, R.color.olive_clair)
        pinceauProgres.color = ContextCompat.getColor(context, R.color.olive)
        pinceauTexte.color = ContextCompat.getColor(context, R.color.encre)
        pinceauSous.color = ContextCompat.getColor(context, R.color.gris)
        invalidate()
    }

    fun animer(cible: Float) {
        ValueAnimator.ofFloat(0f, cible.coerceIn(0f, 1f)).apply {
            duration = 1100
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                progression = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val taille = min(width, height) - epaisseur
        val gauche = (width - taille) / 2f
        val haut = (height - taille) / 2f
        zone.set(gauche, haut, gauche + taille, haut + taille)
        canvas.drawArc(zone, 0f, 360f, false, pinceauFond)
        if (progression > 0f) canvas.drawArc(zone, -90f, 360f * progression, false, pinceauProgres)

        val cx = width / 2f
        val cy = height / 2f
        canvas.drawText(texte, cx, cy + pinceauTexte.textSize * 0.2f, pinceauTexte)
        canvas.drawText(sousTexte, cx, cy + pinceauTexte.textSize * 0.2f + 16 * dp, pinceauSous)
    }
}
