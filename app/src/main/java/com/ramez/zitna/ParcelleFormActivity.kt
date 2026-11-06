package com.ramez.zitna

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ramez.zitna.data.Parcelle
import com.ramez.zitna.data.Variete
import com.ramez.zitna.data.Varietes
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Ui

/** Ajout ou modification d'une parcelle (même écran, selon l'extra EXTRA_ID). */
class ParcelleFormActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "parcelle_id"
    }

    private lateinit var db: ZitnaDb
    private lateinit var varietes: List<Variete>
    private var parcelleId = 0L

    private lateinit var etNom: TextInputEditText
    private lateinit var etArbres: TextInputEditText
    private lateinit var etLieu: TextInputEditText
    private lateinit var spVariete: Spinner
    private lateinit var swIrriguee: SwitchMaterial

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parcelle_form)
        db = ZitnaDb(this)
        varietes = Varietes.toutes(this)
        parcelleId = intent.getLongExtra(EXTRA_ID, 0L)
        val existante = if (parcelleId > 0) db.parcelle(parcelleId) else null

        Ui.entete(this, if (existante == null) "Nouvelle parcelle" else "Modifier la parcelle", "Un champ, une variété, des oliviers")

        etNom = findViewById(R.id.etNom)
        etArbres = findViewById(R.id.etArbres)
        etLieu = findViewById(R.id.etLieu)
        spVariete = findViewById(R.id.spVariete)
        swIrriguee = findViewById(R.id.swIrriguee)

        // Spinner des variétés (données JSON)
        val adapter = ArrayAdapter(this, R.layout.item_spinner, varietes.map { it.nom })
        adapter.setDropDownViewResource(R.layout.item_spinner)
        spVariete.adapter = adapter
        spVariete.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = majVariete(position)
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        if (existante != null) {
            etNom.setText(existante.nom)
            etArbres.setText(existante.arbres.toString())
            etLieu.setText(existante.lieu)
            swIrriguee.isChecked = existante.irriguee
            val i = varietes.indexOfFirst { it.nom == existante.variete }
            if (i >= 0) spVariete.setSelection(i)
        }

        etArbres.doAfterTextChanged { majEstimation() }
        swIrriguee.setOnCheckedChangeListener { _, _ -> majEstimation() }
        majEstimation()

        findViewById<View>(R.id.btnEnregistrer).setOnClickListener { enregistrer() }
    }

    private fun majVariete(position: Int) {
        val v = varietes[position]
        findViewById<TextView>(R.id.tvVarieteTitre).text = "${v.nom} · ${v.rendement} d'huile"
        findViewById<TextView>(R.id.tvVarieteInfo).text = "${v.region}. Récolte : ${v.maturite}. Usage : ${v.usage.lowercase()}."
    }

    private fun majEstimation() {
        val arbres = etArbres.text?.toString()?.toIntOrNull() ?: 0
        val kg = arbres * (if (swIrriguee.isChecked) 30.0 else 20.0)
        findViewById<TextView>(R.id.tvEstimation).text = "Production estimée : ${Format.kg(kg)}"
    }

    private fun enregistrer() {
        val tilNom = findViewById<TextInputLayout>(R.id.tilNom)
        val tilArbres = findViewById<TextInputLayout>(R.id.tilArbres)
        val nom = etNom.text?.toString()?.trim() ?: ""
        val arbres = etArbres.text?.toString()?.toIntOrNull() ?: 0
        tilNom.error = if (nom.isEmpty()) "Donnez un nom à la parcelle" else null
        tilArbres.error = if (arbres <= 0) "Combien d'oliviers ?" else null
        if (nom.isEmpty() || arbres <= 0) return

        val parcelle = Parcelle(
            id = parcelleId,
            nom = nom,
            variete = varietes[spVariete.selectedItemPosition].nom,
            arbres = arbres,
            lieu = etLieu.text?.toString()?.trim() ?: "",
            irriguee = swIrriguee.isChecked
        )
        if (parcelleId > 0) db.modifierParcelle(parcelle) else db.ajouterParcelle(parcelle)
        Toast.makeText(this, "Parcelle « $nom » enregistrée", Toast.LENGTH_SHORT).show()
        finish()
    }
}
