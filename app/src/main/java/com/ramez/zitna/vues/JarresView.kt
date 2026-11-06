package com.ramez.zitna.vues

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import androidx.core.content.ContextCompat
import com.ramez.zitna.R
import kotlin.math.ceil
import kotlin.math.min

/**
 * Le stock d'huile dessiné en jarres traditionnelles (khabia).
 * Chaque jarre contient « capacite » litres ; la dernière n'est remplie qu'en partie.
 */
class JarresView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    companion object {
        private const val MAX_JARRES = 5
    }

    private val dp = resources.displayMetrics.density
    private var stock = 0f
    private var capacite = 20f
    private var remplissage = 1f

    /** Silhouette d'une jarre dans un carré 1 × 1 (redimensionnée avec une Matrix). */
    private val modele = Path().apply {
        moveTo(0.36f, 0f); lineTo(0.64f, 0f); lineTo(0.64f, 0.06f); lineTo(0.6f, 0.085f); lineTo(0.6f, 0.16f)
        cubicTo(0.92f, 0.24f, 1.0f, 0.5f, 0.9f, 0.7f)
        cubicTo(0.82f, 0.88f, 0.72f, 0.97f, 0.66f, 1f)
        lineTo(0.34f, 1f)
        cubicTo(0.28f, 0.97f, 0.18f, 0.88f, 0.1f, 0.7f)
        cubicTo(0.0f, 0.5f, 0.08f, 0.24f, 0.4f, 0.16f)
        lineTo(0.4f, 0.085f); lineTo(0.36f, 0.06f); close()
    }
    private val jarre = Path()
    private val matrice = Matrix()

    private val pinceauArgile = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ContextCompat.getColor(context, R.color.terre_clair) }
    private val pinceauContour = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * dp
        color = ContextCompat.getColor(context, R.color.terre)
    }
    private val pinceauHuile = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pinceauTexte = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.encre)
        textAlign = Paint.Align.CENTER
        textSize = 12 * dp
        typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    }
    private val pinceauPlus = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.terre)
        textAlign = Paint.Align.CENTER
        textSize = 18 * dp
        typeface = Typeface.create("sans-serif-black", Typeface.NORMAL)
    }

    fun definir(litres: Double, capaciteJarre: Int) {
        stock = litres.toFloat().coerceAtLeast(0f)
        capacite = capaciteJarre.coerceAtLeast(1).toFloat()
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1200
            interpolator = DecelerateInterpolator()
            addUpdateListener {
                remplissage = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val total = ceil(stock / capacite).toInt().coerceAtLeast(1)
        val visibles = min(total, MAX_JARRES)
        val reste = total - visibles
        val emplacements = visibles + if (reste > 0) 1 else 0
        val pas = width / emplacements.toFloat()
        val hauteur = height - 22 * dp
        val taille = min(pas * 0.86f, hauteur)

        for (i in 0 until visibles) {
            val gauche = pas * i + (pas - taille) / 2
            val haut = (hauteur - taille) / 2
            matrice.reset()
            matrice.setScale(taille, taille)
            matrice.postTranslate(gauche, haut)
            modele.transform(matrice, jarre)

            val contenu = (stock - i * capacite).coerceIn(0f, capacite)
            val niveau = contenu / capacite * remplissage

            canvas.drawPath(jarre, pinceauArgile)
            if (niveau > 0f) {
                val surface = haut + taille * (1f - 0.84f * niveau)
                pinceauHuile.shader = LinearGradient(
                    0f, surface, 0f, haut + taille,
                    ContextCompat.getColor(context, R.color.or_huile),
                    ContextCompat.getColor(context, R.color.or_fonce),
                    Shader.TileMode.CLAMP
                )
                canvas.save()
                canvas.clipPath(jarre)
                canvas.drawRect(gauche, surface, gauche + taille, haut + taille, pinceauHuile)
                canvas.restore()
            }
            canvas.drawPath(jarre, pinceauContour)
            canvas.drawText("${contenu.toInt()} L", gauche + taille / 2, height - 4 * dp, pinceauTexte)
        }
        if (reste > 0) {
            canvas.drawText("+$reste", pas * visibles + pas / 2, hauteur / 2 + 6 * dp, pinceauPlus)
        }
    }
}
