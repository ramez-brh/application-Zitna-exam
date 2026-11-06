package com.ramez.zitna

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ramez.zitna.data.Parcelle
import com.ramez.zitna.data.Recolte
import com.ramez.zitna.data.Reglages
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Dates
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Ui
import java.util.Calendar
import kotlin.math.roundToInt

/** Saisie d'une journée de cueillette : le coût et le rendement par cueilleur se calculent en direct. */
class RecolteFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PARCELLE = "parcelle_id"
        const val KG_PAR_CAISSE = 25.0
    }

    private lateinit var db: ZitnaDb
    private lateinit var parcelles: List<Parcelle>
    private var date = Dates.aujourdhui()
    private var cueilleurs = 4

    private lateinit var etKg: TextInputEditText
    private lateinit var etCaisses: TextInputEditText
    private lateinit var etSalaire: TextInputEditText
    private lateinit var tilKg: TextInputLayout
    private lateinit var tvCueilleurs: TextView
    private lateinit var spParcelle: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recolte_form)
        db = ZitnaDb(this)

        parcelles = db.parcelles()
        if (parcelles.isEmpty()) {
            Toast.makeText(this, "Ajoutez d'abord une parcelle", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, ParcelleFormActivity::class.java))
            finish()
            return
        }
        Ui.entete(this, "Journée de cueillette", "Kilos, caisses et cueilleurs")

        etKg = findViewById(R.id.etKg)
        etCaisses = findViewById(R.id.etCaisses)
        etSalaire = findViewById(R.id.etSalaire)
        tilKg = findViewById(R.id.tilKg)
        tvCueilleurs = findViewById(R.id.tvCueilleurs)
        spParcelle = findViewById(R.id.spParcelle)

        val adapter = ArrayAdapter(this, R.layout.item_spinner, parcelles.map { "${it.nom} · ${it.variete}" })
        adapter.setDropDownViewResource(R.layout.item_spinner)
        spParcelle.adapter = adapter
        val demandee = parcelles.indexOfFirst { it.id == intent.getLongExtra(EXTRA_PARCELLE, 0L) }
        if (demandee >= 0) spParcelle.setSelection(demandee)

        val etDate = findViewById<TextInputEditText>(R.id.etDate)
        etDate.setText(Format.dateLongue(date))
        etDate.setOnClickListener { choisirDate(etDate) }

        etSalaire.setText(Format.champ(Reglages(this).salaire.toDouble()))
        tvCueilleurs.text = cueilleurs.toString()
        findViewById<View>(R.id.btnMoins).setOnClickListener { changerCueilleurs(-1) }
        findViewById<View>(R.id.btnPlus).setOnClickListener { changerCueilleurs(+1) }

        etKg.doAfterTextChanged { tilKg.error = null; majResume() }
        etCaisses.doAfterTextChanged { majResume() }
        etSalaire.doAfterTextChanged { majResume() }
        majResume()

        findViewById<View>(R.id.btnEnregistrer).setOnClickListener { enregistrer() }
    }

    private fun changerCueilleurs(delta: Int) {
        cueilleurs = (cueilleurs + delta).coerceIn(1, 50)
        tvCueilleurs.text = cueilleurs.toString()
        majResume()
    }

    /** Kilos saisis, ou estimés à partir des caisses (1 caisse ≈ 25 kg). */
    private fun kilos(): Double {
        val kg = Format.lire(etKg.text)
        if (kg > 0) return kg
        val caisses = etCaisses.text?.toString()?.toIntOrNull() ?: 0
        return caisses * KG_PAR_CAISSE
    }

    private fun majResume() {
        val kg = kilos()
        val salaire = Format.lire(etSalaire.text)
        val cout = cueilleurs * salaire
        findViewById<TextView>(R.id.tvResumeCout).text = "Coût de la journée : ${Format.dt(cout)}"
        findViewById<TextView>(R.id.tvResumeDetail).text =
            if (kg > 0) "$cueilleurs × ${Format.dt(salaire)} · ${Format.kg(kg / cueilleurs)} par cueilleur · main-d'œuvre ${Format.prixUnitaire(cout / kg, "kg")}"
            else "$cueilleurs cueilleurs × ${Format.dt(salaire)}"
        tilKg.helperText = if (Format.lire(etKg.text) == 0.0 && kg > 0) "≈ ${Format.kg(kg)} estimés d'après les caisses" else null
    }

    private fun enregistrer() {
        val kg = kilos()
        if (kg <= 0) {
            tilKg.error = "Indiquez les kilos ou le nombre de caisses"
            return
        }
        val caisses = etCaisses.text?.toString()?.toIntOrNull() ?: (kg / KG_PAR_CAISSE).roundToInt()
        val parcelle = parcelles[spParcelle.selectedItemPosition]
        db.ajouterRecolte(
            Recolte(parcelleId = parcelle.id, date = date, kg = kg, caisses = caisses,
                cueilleurs = cueilleurs, salaire = Format.lire(etSalaire.text))
        )
        Toast.makeText(this, "${Format.kg(kg)} ajoutés à ${parcelle.nom}", Toast.LENGTH_SHORT).show()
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
