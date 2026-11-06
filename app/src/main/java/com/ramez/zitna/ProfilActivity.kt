package com.ramez.zitna

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ramez.zitna.data.Reglages
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Dates
import com.ramez.zitna.util.Format
import kotlin.math.abs

/** Profil : bilan financier de la saison, réglages (SharedPreferences) et gestion de la saison. */
class ProfilActivity : AppCompatActivity() {

    private lateinit var db: ZitnaDb
    private lateinit var reglages: Reglages

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profil)
        db = ZitnaDb(this)
        reglages = Reglages(this)

        findViewById<View>(R.id.btnRetour).setOnClickListener { finish() }
        remplirReglages()
        afficherEntete()
        afficherBilan()

        findViewById<View>(R.id.btnEnregistrer).setOnClickListener { enregistrer() }
        findViewById<View>(R.id.btnExemple).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Charger la saison d'exemple ?")
                .setMessage("Vos parcelles, cueillettes, passages et sorties actuels seront remplacés.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Charger") { _, _ ->
                    db.chargerExemple(reglages.salaire.toDouble(), reglages.prixMaasra.toDouble(), reglages.prixHuile.toDouble())
                    afficherBilan()
                    Toast.makeText(this, "Saison d'exemple chargée", Toast.LENGTH_SHORT).show()
                }
                .show()
        }
        findViewById<View>(R.id.btnNouvelleSaison).setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Commencer une nouvelle saison ?")
                .setMessage("Toutes les données de la saison seront effacées. Vos réglages sont conservés.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Tout effacer") { _, _ ->
                    db.viderSaison()
                    afficherBilan()
                    Toast.makeText(this, "Bonne nouvelle saison !", Toast.LENGTH_SHORT).show()
                }
                .show()
        }
    }

    private fun champ(id: Int): TextInputEditText = findViewById(id)

    private fun remplirReglages() {
        champ(R.id.etPrenomP).setText(reglages.prenom)
        champ(R.id.etDomaineP).setText(reglages.domaine)
        champ(R.id.etObjectifP).setText(reglages.objectifKg.toString())
        champ(R.id.etSalaireP).setText(Format.champ(reglages.salaire.toDouble()))
        champ(R.id.etMaasraP).setText(Format.champ(reglages.prixMaasra.toDouble()))
        champ(R.id.etPrixOliveP).setText(Format.champ(reglages.prixOlive.toDouble()))
        champ(R.id.etPrixHuileP).setText(Format.champ(reglages.prixHuile.toDouble()))
        champ(R.id.etCapaciteP).setText(reglages.capaciteJarre.toString())
    }

    private fun afficherEntete() {
        findViewById<TextView>(R.id.tvAvatar).text = Format.initiales(reglages.prenom.ifEmpty { "Zitna" })
        findViewById<TextView>(R.id.tvNom).text = reglages.prenom.ifEmpty { "Oléiculteur" }
        findViewById<TextView>(R.id.tvDomaine).text = reglages.domaine
        findViewById<TextView>(R.id.tvSaison).text = "Saison ${Dates.saison()}"
    }

    private fun afficherBilan() {
        val b = db.bilan()
        findViewById<TextView>(R.id.tvRecettes).text = "+ ${Format.dt(b.recettes)}"
        findViewById<TextView>(R.id.tvCoutCueillette).text = "− ${Format.dt(b.coutCueillette)}"
        findViewById<TextView>(R.id.tvCoutHuilerie).text = "− ${Format.dt(b.coutHuilerie)}"
        val tvSolde = findViewById<TextView>(R.id.tvSolde)
        tvSolde.text = (if (b.solde >= 0) "+ " else "− ") + Format.dt(abs(b.solde))
        tvSolde.setTextColor(ContextCompat.getColor(this, if (b.solde >= 0) R.color.succes else R.color.danger))
        findViewById<TextView>(R.id.tvValeurStock).text =
            "Et ${Format.litres(b.stock)} encore en jarres, soit environ ${Format.dt(b.stock * reglages.prixHuile)} au prix actuel."
    }

    private fun enregistrer() {
        val prenom = champ(R.id.etPrenomP).text?.toString()?.trim().orEmpty()
        val tilPrenom = findViewById<TextInputLayout>(R.id.tilPrenomP)
        if (prenom.isEmpty()) {
            tilPrenom.error = "Le prénom est obligatoire"
            return
        }
        tilPrenom.error = null
        reglages.prenom = prenom
        reglages.domaine = champ(R.id.etDomaineP).text?.toString()?.trim().orEmpty().ifEmpty { "Domaine de $prenom" }
        champ(R.id.etObjectifP).text?.toString()?.toIntOrNull()?.takeIf { it > 0 }?.let { reglages.objectifKg = it }
        Format.lire(champ(R.id.etSalaireP).text).takeIf { it > 0 }?.let { reglages.salaire = it.toFloat() }
        Format.lire(champ(R.id.etMaasraP).text).takeIf { it > 0 }?.let { reglages.prixMaasra = it.toFloat() }
        Format.lire(champ(R.id.etPrixOliveP).text).takeIf { it > 0 }?.let { reglages.prixOlive = it.toFloat() }
        Format.lire(champ(R.id.etPrixHuileP).text).takeIf { it > 0 }?.let { reglages.prixHuile = it.toFloat() }
        champ(R.id.etCapaciteP).text?.toString()?.toIntOrNull()?.takeIf { it > 0 }?.let { reglages.capaciteJarre = it }

        afficherEntete()
        afficherBilan()
        Toast.makeText(this, "Réglages enregistrés", Toast.LENGTH_SHORT).show()
    }
}
