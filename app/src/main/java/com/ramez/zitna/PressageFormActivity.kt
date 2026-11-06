package com.ramez.zitna

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ramez.zitna.data.Pressage
import com.ramez.zitna.data.Reglages
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Dates
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Rendement
import com.ramez.zitna.util.Ui
import com.ramez.zitna.vues.JaugeView
import java.util.Calendar
import java.util.Locale

/** Saisie d'un passage au moulin : la jauge de rendement réagit à chaque chiffre tapé. */
class PressageFormActivity : AppCompatActivity() {

    companion object {
        /** Au-delà, la saisie est sûrement une erreur (le record mondial tourne autour de 30 %). */
        const val RENDEMENT_MAX = 35.0
    }

    private lateinit var db: ZitnaDb
    private var date = Dates.aujourdhui()

    private lateinit var etKg: TextInputEditText
    private lateinit var etLitres: TextInputEditText
    private lateinit var etPrix: TextInputEditText
    private lateinit var etHuilerie: TextInputEditText
    private lateinit var tilLitres: TextInputLayout
    private lateinit var jauge: JaugeView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pressage_form)
        db = ZitnaDb(this)
        Ui.entete(this, "Passage au moulin", "Olives pesées, huile récupérée")

        etKg = findViewById(R.id.etKgOlives)
        etLitres = findViewById(R.id.etLitres)
        etPrix = findViewById(R.id.etPrixKg)
        etHuilerie = findViewById(R.id.etHuilerie)
        tilLitres = findViewById(R.id.tilLitres)
        jauge = findViewById(R.id.jaugeLive)

        val etDate = findViewById<TextInputEditText>(R.id.etDate)
        etDate.setText(Format.dateLongue(date))
        etDate.setOnClickListener { choisirDate(etDate) }

        // Préremplissage intelligent : dernière huilerie utilisée et olives pas encore pressées
        etHuilerie.setText(db.pressages().firstOrNull()?.huilerie ?: "")
        val enAttente = db.bilan().kgEnAttente
        if (enAttente > 0) etKg.setText(Format.champ(Math.round(enAttente).toDouble()))
        etPrix.setText(Format.champ(Reglages(this).prixMaasra.toDouble()))

        etKg.doAfterTextChanged { majApercu() }
        etLitres.doAfterTextChanged { majApercu() }
        etPrix.doAfterTextChanged { majApercu() }
        jauge.definir(0.0, animer = false)
        majApercu()

        findViewById<View>(R.id.btnEnregistrer).setOnClickListener { enregistrer() }
    }

    private fun rendement(): Double {
        val kg = Format.lire(etKg.text)
        val litres = Format.lire(etLitres.text)
        return if (kg > 0 && litres > 0) litres / kg * 100 else 0.0
    }

    private fun majApercu() {
        val kg = Format.lire(etKg.text)
        val litres = Format.lire(etLitres.text)
        val r = rendement()
        jauge.definir(r)

        val verdict = Rendement.de(r)
        val tvVerdict = findViewById<TextView>(R.id.tvVerdictLive)
        tvVerdict.text = if (r > 0) "${verdict.libelle} · ${Format.pct(r)}" else "En attente des chiffres"
        tvVerdict.setBackgroundResource(verdict.fond)
        tvVerdict.setTextColor(ContextCompat.getColor(this, verdict.couleur))

        val cout = kg * Format.lire(etPrix.text)
        findViewById<TextView>(R.id.tvRatioLive).text =
            if (litres > 0 && kg > 0) String.format(Locale.FRANCE, "≈ %.1f kg d'olives pour 1 litre · coût du moulin %s", kg / litres, Format.dt(cout))
            else "Saisissez les kilos pesés et les litres récupérés."
        tilLitres.error = if (r > RENDEMENT_MAX) "Rendement improbable : vérifiez les litres" else null
    }

    private fun enregistrer() {
        val kg = Format.lire(etKg.text)
        val litres = Format.lire(etLitres.text)
        val r = rendement()
        if (kg <= 0) {
            findViewById<TextInputLayout>(R.id.tilKgOlives).error = "Combien de kilos ?"
            return
        }
        if (litres <= 0 || r > RENDEMENT_MAX) {
            tilLitres.error = if (litres <= 0) "Combien de litres ?" else "Rendement improbable : vérifiez les litres"
            return
        }
        val huilerie = etHuilerie.text?.toString()?.trim().orEmpty().ifEmpty { "Huilerie" }
        db.ajouterPressage(Pressage(date = date, huilerie = huilerie, kgOlives = kg, litres = litres, prixKg = Format.lire(etPrix.text)))
        Toast.makeText(this, "Rendement ${Format.pct(r)} : ${Rendement.de(r).libelle.lowercase()}", Toast.LENGTH_LONG).show()
        finish()
    }

    private fun choisirDate(champ: TextInputEditText) {
        val c = Calendar.getInstance()
        c.timeInMillis = date
        val dialogue = DatePickerDialog(this, { _, annee, mois, jour ->
            val choisi = Calendar.getInstance()
            choisi.set(annee, mois, jour)
            date = Dates.debutJour(choisi.timeInMillis)
            champ.setText(Format.dateLongue(date))
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH))
        dialogue.datePicker.maxDate = System.currentTimeMillis()
        dialogue.show()
    }
}
