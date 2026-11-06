package com.ramez.zitna.vues

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.core.content.ContextCompat
import com.ramez.zitna.R
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Jauge du rendement d'huilerie (0 à 30 %) en demi-cercle :
 * rouge < 18 %, or de 18 à 22 %, vert au-delà. L'aiguille se place avec un léger rebond.
 */
class JaugeView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val MAX = 30f
    }

    private val dp = resources.displayMetrics.density
    private val epaisseur = 14 * dp
    private val zone = RectF()
    private var valeur = 0f
    private var affichee = 0f

    private fun arc(couleur: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = epaisseur
        color = ContextCompat.getColor(context, couleur)
    }
    private val rouge = arc(R.color.danger)
    private val doree = arc(R.color.or_huile)
    private val vert = arc(R.color.succes)
    private val aiguille = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.encre)
        strokeWidth = 4 * dp
        strokeCap = Paint.Cap.ROUND
    }
    private val texte = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.encre)
        textAlign = Paint.Align.CENTER
        textSize = 26 * dp
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
    }
    private val graduation = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.gris)
        textAlign = Paint.Align.CENTER
        textSize = 10 * dp
    }

    fun definir(pourcentage: Double, animer: Boolean = true) {
        val depart = valeur
        valeur = pourcentage.toFloat().coerceIn(0f, MAX)
        if (!animer) {
            affichee = valeur
            invalidate()
            return
        }
        ValueAnimator.ofFloat(depart, valeur).apply {
            duration = 900
            interpolator = OvershootInterpolator(1.2f)
            addUpdateListener {
                affichee = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val rayon = min(width / 2f, height - 46 * dp) - epaisseur
        val cx = width / 2f
        val cy = epaisseur + rayon + 6 * dp
        zone.set(cx - rayon, cy - rayon, cx + rayon, cy + rayon)

        // 3 zones colorées : 0-18 / 18-22 / 22-30 (en degrés sur 180)
        val ecart = 1.5f
        canvas.drawArc(zone, 180f, 180f * 18f / MAX - ecart, false, rouge)
        canvas.drawArc(zone, 180f + 180f * 18f / MAX, 180f * 4f / MAX - ecart, false, doree)
        canvas.drawArc(zone, 180f + 180f * 22f / MAX, 180f * 8f / MAX, false, vert)

        // aiguille
        val angle = Math.toRadians((180.0 + 180.0 * affichee.coerceIn(0f, MAX) / MAX))
        val longueur = rayon - epaisseur
        canvas.drawLine(cx, cy, cx + (longueur * cos(angle)).toFloat(), cy + (longueur * sin(angle)).toFloat(), aiguille)
        canvas.drawCircle(cx, cy, 7 * dp, aiguille)

        canvas.drawText("0", cx - rayon, cy + 18 * dp, graduation)
        canvas.drawText("30 %", cx + rayon, cy + 18 * dp, graduation)
        canvas.drawText(String.format(Locale.FRANCE, "%.1f %%", affichee.coerceAtLeast(0f)), cx, cy + 36 * dp, texte)
    }
}
