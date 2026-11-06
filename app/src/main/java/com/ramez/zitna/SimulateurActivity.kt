package com.ramez.zitna

import android.os.Bundle
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.ramez.zitna.data.Reglages
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Ui
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * « Olives ou huile ? » : compare la vente des olives fraîches et la vente de l'huile
 * après pressage, puis recommande l'option la plus rentable et calcule le prix seuil.
 */
class SimulateurActivity : AppCompatActivity() {

    companion object {
        private const val RENDEMENT_MIN = 12.0   // la SeekBar va de 12 % (progress 0) à 30 % (progress 180)
    }

    private lateinit var etKg: TextInputEditText
    private lateinit var etPrixOlive: TextInputEditText
    private lateinit var etPrixHuile: TextInputEditText
    private lateinit var etMaasra: TextInputEditText
    private lateinit var seek: SeekBar
    private lateinit var carteOlives: MaterialCardView
    private lateinit var carteHuile: MaterialCardView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simulateur)
        Ui.entete(this, "Olives ou huile ?", "Le simulateur de décision")

        etKg = findViewById(R.id.etKgSim)
        etPrixOlive = findViewById(R.id.etPrixOlive)
        etPrixHuile = findViewById(R.id.etPrixHuile)
        etMaasra = findViewById(R.id.etMaasra)
        seek = findViewById(R.id.seekRendement)
        carteOlives = findViewById(R.id.carteOlives)
        carteHuile = findViewById(R.id.carteHuile)

        // Valeurs de départ : les vraies données de la saison quand elles existent
        val reglages = Reglages(this)
        val bilan = ZitnaDb(this).bilan()
        val kgDepart = if (bilan.kgEnAttente > 0) bilan.kgEnAttente else 1000.0
        val rendementDepart = if (bilan.rendementMoyen > 0) bilan.rendementMoyen else 20.0
        etKg.setText(Format.champ(Math.round(kgDepart).toDouble()))
        etPrixOlive.setText(Format.champ(reglages.prixOlive.toDouble()))
        etPrixHuile.setText(Format.champ(reglages.prixHuile.toDouble()))
        etMaasra.setText(Format.champ(reglages.prixMaasra.toDouble()))
        seek.progress = ((rendementDepart - RENDEMENT_MIN) * 10).roundToInt().coerceIn(0, 180)

        listOf(etKg, etPrixOlive, etPrixHuile, etMaasra).forEach { it.doAfterTextChanged { calculer() } }
        seek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) = calculer()
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        calculer()
    }

    private fun calculer() {
        val kg = Format.lire(etKg.text)
        val prixOlive = Format.lire(etPrixOlive.text)
        val prixHuile = Format.lire(etPrixHuile.text)
        val maasra = Format.lire(etMaasra.text)
        val rendement = RENDEMENT_MIN + seek.progress / 10.0
        findViewById<TextView>(R.id.tvRendementSim).text = Format.pct(rendement)

        // Option A : vendre les olives fraîches
        val gainOlives = kg * prixOlive
        // Option B : presser (payer le moulin) puis vendre l'huile
        val litres = kg * rendement / 100
        val gainHuile = litres * prixHuile - kg * maasra

        findViewById<TextView>(R.id.tvGainOlives).text = Format.dt(gainOlives)
        findViewById<TextView>(R.id.tvDetailOlives).text = "${Format.kg(kg)} × ${Format.prixUnitaire(prixOlive, "kg")}"
        findViewById<TextView>(R.id.tvGainHuile).text = Format.dt(gainHuile)
        findViewById<TextView>(R.id.tvDetailHuile).text =
            "${Format.litres(litres)} × ${Format.prixUnitaire(prixHuile, "L")} − moulin ${Format.dt(kg * maasra)}"

        val ecart = gainHuile - gainOlives
        val reco = findViewById<TextView>(R.id.tvReco)
        val recoDetail = findViewById<TextView>(R.id.tvRecoDetail)
        val gagnante: MaterialCardView?
        when {
            kg <= 0 -> {
                reco.text = "Indiquez une quantité d'olives"
                recoDetail.text = "Le calcul se met à jour à chaque chiffre."
                gagnante = null
            }
            abs(ecart) < 1 -> {
                reco.text = "Les deux options se valent"
                recoDetail.text = "Choisissez selon vos besoins : garder de l'huile pour la 3oula, ou être payé tout de suite."
                gagnante = null
            }
            ecart > 0 -> {
                val base = if (gainOlives > 0) " (+${(ecart / gainOlives * 100).roundToInt()} %)" else ""
                reco.text = "Pressez vos olives"
                recoDetail.text = "Vendre l'huile vous rapporte ${Format.dt(ecart)} de plus$base que vendre les olives."
                gagnante = carteHuile
            }
            else -> {
                reco.text = "Vendez les olives fraîches"
                recoDetail.text = "Vous gagnez ${Format.dt(-ecart)} de plus, sans frais de moulin ni attente."
                gagnante = carteOlives
            }
        }
        mettreEnAvant(gagnante)

        // Prix de l'huile à partir duquel presser devient rentable
        val seuil = if (rendement > 0) (prixOlive + maasra) / (rendement / 100) else 0.0
        findViewById<TextView>(R.id.tvSeuil).text =
            "Seuil : presser est rentable si l'huile se vend plus de ${Format.prixUnitaire(seuil, "L")}."
    }

    private fun mettreEnAvant(gagnante: MaterialCardView?) {
        val dp = resources.displayMetrics.density
        for (carte in listOf(carteOlives, carteHuile)) {
            val choisie = carte == gagnante
            carte.strokeColor = ContextCompat.getColor(this, if (choisie) R.color.or_huile else R.color.bordure)
            carte.strokeWidth = ((if (choisie) 3 else 1) * dp).toInt()
        }
    }
}
