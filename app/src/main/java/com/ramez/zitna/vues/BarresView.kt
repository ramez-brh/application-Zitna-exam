package com.ramez.zitna.vues

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import com.ramez.zitna.R

/** Histogramme des kilos récoltés par jour : la dernière journée est mise en avant en or. */
class BarresView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val dp = resources.displayMetrics.density
    private var donnees: List<Pair<String, Float>> = emptyList()
    private var croissance = 1f
    private val barre = RectF()

    private val pinceauBarre = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.olive_moyen) }
    private val pinceauDerniere = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.or_huile) }
    private val pinceauFond = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.olive_clair) }
    private val pinceauLegende = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.gris)
        textSize = 11 * dp
        textAlign = Paint.Align.CENTER
    }
    private val pinceauValeur = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.encre)
        textSize = 11 * dp
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }

    fun definir(valeurs: List<Pair<String, Float>>) {
        donnees = valeurs
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 900
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                croissance = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (donnees.isEmpty()) {
            canvas.drawText("Aucune cueillette enregistrée", width / 2f, height / 2f, pinceauLegende)
            return
        }
        val bas = height - 22 * dp
        val haut = 20 * dp
        val hauteurMax = bas - haut
        val maximum = donnees.maxOf { it.second }.coerceAtLeast(1f)
        val pas = width / donnees.size.toFloat()
        val largeur = (pas * 0.46f).coerceAtMost(30 * dp)
        val rayon = 8 * dp

        donnees.forEachIndexed { i, (legende, valeur) ->
            val cx = pas * i + pas / 2
            // piste de fond
            barre.set(cx - largeur / 2, haut, cx + largeur / 2, bas)
            canvas.drawRoundRect(barre, rayon, rayon, pinceauFond)
            // barre de valeur
            val h = hauteurMax * (valeur / maximum) * croissance
            barre.set(cx - largeur / 2, bas - h, cx + largeur / 2, bas)
            canvas.drawRoundRect(barre, rayon, rayon, if (i == donnees.lastIndex) pinceauDerniere else pinceauBarre)
            canvas.drawText(legende, cx, height - 6 * dp, pinceauLegende)
            if (croissance > 0.95f) canvas.drawText(valeur.toInt().toString(), cx, bas - h - 6 * dp, pinceauValeur)
        }
    }
}
