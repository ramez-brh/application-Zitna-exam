package com.ramez.zitna

import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.chip.ChipGroup
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ramez.zitna.data.Reglages
import com.ramez.zitna.data.Sortie
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Dates
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Ui

/** Sortie d'huile : vente (avec prix), 3oula de la famille ou don. Impossible de sortir plus que le stock. */
class SortieFormActivity : AppCompatActivity() {

    private lateinit var db: ZitnaDb
    private var stock = 0.0

    private lateinit var cgType: ChipGroup
    private lateinit var etLitres: TextInputEditText
    private lateinit var etPrix: TextInputEditText
    private lateinit var etNote: TextInputEditText
    private lateinit var tilLitres: TextInputLayout
    private lateinit var tilPrix: TextInputLayout
    private lateinit var tilNote: TextInputLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sortie_form)
        db = ZitnaDb(this)
        Ui.entete(this, "Sortie d'huile", "Vente, 3oula ou don")

        cgType = findViewById(R.id.cgType)
        etLitres = findViewById(R.id.etLitres)
        etPrix = findViewById(R.id.etPrix)
        etNote = findViewById(R.id.etNote)
        tilLitres = findViewById(R.id.tilLitres)
        tilPrix = findViewById(R.id.tilPrix)
        tilNote = findViewById(R.id.tilNote)

        stock = db.bilan().stock
        findViewById<TextView>(R.id.tvStockDispo).text = "Stock disponible : ${Format.litres(stock)}"
        etPrix.setText(Format.champ(Reglages(this).prixHuile.toDouble()))

        cgType.setOnCheckedStateChangeListener { _, _ -> majType() }
        etLitres.doAfterTextChanged { majTotal() }
        etPrix.doAfterTextChanged { majTotal() }
        majType()

        findViewById<View>(R.id.btnEnregistrer).setOnClickListener { enregistrer() }
    }

    private fun estVente() = cgType.checkedChipId == R.id.chipVente

    private fun typeChoisi(): String = when (cgType.checkedChipId) {
        R.id.chipAoula -> Sortie.AOULA
        R.id.chipDon -> Sortie.DON
        else -> Sortie.VENTE
    }

    private fun majType() {
        tilPrix.visibility = if (estVente()) View.VISIBLE else View.GONE
        tilNote.hint = if (estVente()) "Client (facultatif)" else "Pour qui ? (facultatif)"
        majTotal()
    }

    private fun majTotal() {
        val litres = Format.lire(etLitres.text)
        val prix = Format.lire(etPrix.text)
        val titre = findViewById<TextView>(R.id.tvTotalSortie)
        val detail = findViewById<TextView>(R.id.tvTotalDetail)
        if (estVente()) {
            titre.text = "Recette : ${Format.dt(litres * prix)}"
            detail.text = "${Format.litres(litres)} × ${Format.prixUnitaire(prix, "L")}"
        } else {
            titre.text = "Sortie de ${Format.litres(litres)}"
            detail.text = "Cette huile ne rapporte rien, mais elle compte dans votre stock."
        }
        detail.append("\nIl restera ${Format.litres((stock - litres).coerceAtLeast(0.0))} dans les jarres.")
        tilLitres.error = if (litres > stock + 0.001) "Il ne reste que ${Format.litres(stock)}" else null
    }

    private fun enregistrer() {
        val litres = Format.lire(etLitres.text)
        val prix = if (estVente()) Format.lire(etPrix.text) else 0.0
        when {
            litres <= 0 -> { tilLitres.error = "Combien de litres ?"; return }
            litres > stock + 0.001 -> { tilLitres.error = "Il ne reste que ${Format.litres(stock)}"; return }
            estVente() && prix <= 0 -> { tilPrix.error = "Quel prix par litre ?"; return }
        }
        db.ajouterSortie(
            Sortie(date = Dates.aujourdhui(), type = typeChoisi(), litres = litres, prixLitre = prix,
                note = etNote.text?.toString()?.trim().orEmpty())
        )
        Toast.makeText(this, "${Format.litres(litres)} sortis des jarres", Toast.LENGTH_SHORT).show()
        finish()
    }
}
