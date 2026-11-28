package com.ramez.zitna

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.ColorUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ramez.zitna.data.Parcelle
import com.ramez.zitna.data.Recolte
import com.ramez.zitna.data.Varietes
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Cartes
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Ui
import kotlin.math.roundToInt

/** Fiche d'une parcelle : en-tête à la couleur de sa variété et ses journées de cueillette. */
class ParcelleDetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "parcelle_id"
    }

    private lateinit var db: ZitnaDb
    private var parcelleId = 0L
    private var parcelle: Parcelle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parcelle_detail)
        db = ZitnaDb(this)
        parcelleId = intent.getLongExtra(EXTRA_ID, 0L)

        findViewById<View>(R.id.btnRetour).setOnClickListener { finish() }
        findViewById<View>(R.id.btnModifier).setOnClickListener {
            startActivity(Intent(this, ParcelleFormActivity::class.java).putExtra(ParcelleFormActivity.EXTRA_ID, parcelleId))
        }
        findViewById<View>(R.id.btnSupprimer).setOnClickListener { confirmerSuppression() }
        findViewById<View>(R.id.btnAjouterRecolte).setOnClickListener {
            startActivity(Intent(this, RecolteFormActivity::class.java).putExtra(RecolteFormActivity.EXTRA_PARCELLE, parcelleId))
        }
    }

    override fun onResume() {
        super.onResume()
        afficher()
    }

    private fun afficher() {
        val p = db.parcelle(parcelleId)
        if (p == null) {
            finish()
            return
        }
        parcelle = p
        val variete = Varietes.parNom(this, p.variete)
        val couleur = Ui.couleurVariete(this, variete?.couleur)
        findViewById<ImageView>(R.id.ivEntete).setImageResource(Ui.photoVariete(this, variete?.couleur))
        // voile à la couleur de la variété (opacité ≈ 75 %) pour que le texte blanc reste lisible
        findViewById<View>(R.id.vVoile).setBackgroundColor(ColorUtils.setAlphaComponent(couleur, 190))
        findViewById<View>(R.id.cadreEntete).clipToOutline = true
        window.statusBarColor = couleur

        findViewById<TextView>(R.id.tvVariete).text = if (variete != null) "${p.variete} · ${variete.rendement}" else p.variete
        findViewById<TextView>(R.id.tvNom).text = p.nom
        findViewById<TextView>(R.id.tvLieu).text =
            "${p.lieu.ifEmpty { "Lieu non précisé" }} · ${if (p.irriguee) "irriguée" else "en sec"}"

        val recoltes = db.recoltes(parcelleId)
        val total = recoltes.sumOf { it.kg }
        val pct = if (p.estimationKg > 0) (total / p.estimationKg * 100).roundToInt() else 0
        findViewById<TextView>(R.id.tvArbres).text = p.arbres.toString()
        findViewById<TextView>(R.id.tvRecolte).text = Format.kg(total)
        findViewById<TextView>(R.id.tvAvancement).text = "$pct %"
        findViewById<TextView>(R.id.tvNbJournees).text = if (recoltes.size > 1) "${recoltes.size} journées" else "${recoltes.size} journée"

        val conteneur = findViewById<LinearLayout>(R.id.listeRecoltes)
        conteneur.removeAllViews()
        for (r in recoltes) {
            val carte = layoutInflater.inflate(R.layout.item_recolte, conteneur, false)
            Cartes.recolte(carte, r, false)
            carte.setOnLongClickListener {
                confirmerSuppressionRecolte(r)
                true
            }
            conteneur.addView(carte)
        }
        findViewById<View>(R.id.tvAucune).visibility = if (recoltes.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmerSuppression() {
        val p = parcelle ?: return
        MaterialAlertDialogBuilder(this)
            .setTitle("Supprimer « ${p.nom} » ?")
            .setMessage("Ses journées de cueillette seront aussi supprimées (suppression en cascade).")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ ->
                db.supprimerParcelle(p.id)
                Toast.makeText(this, "Parcelle supprimée", Toast.LENGTH_SHORT).show()
                finish()
            }
            .show()
    }

    private fun confirmerSuppressionRecolte(r: Recolte) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Supprimer cette journée ?")
            .setMessage("${Format.date(r.date)} · ${Format.kg(r.kg)}")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ ->
                db.supprimerRecolte(r.id)
                afficher()
            }
            .show()
    }
}
