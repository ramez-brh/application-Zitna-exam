package com.ramez.zitna

import android.os.Bundle
import android.widget.GridView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ramez.zitna.adapters.VarieteAdapter
import com.ramez.zitna.data.Varietes
import com.ramez.zitna.util.Ui

/** Guide des variétés tunisiennes (assets/varietes.json) dans une grille. */
class VarietesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_varietes)
        val varietes = Varietes.toutes(this)
        Ui.entete(this, "Variétés tunisiennes", "${varietes.size} variétés, du nord au sud")

        val grille = findViewById<GridView>(R.id.grilleVarietes)
        grille.adapter = VarieteAdapter(this, varietes)
        grille.setOnItemClickListener { _, _, position, _ ->
            val v = varietes[position]
            MaterialAlertDialogBuilder(this)
                .setTitle(v.nom)
                .setMessage(
                    "${v.region}\n\n" +
                        "Rendement en huile : ${v.rendement}\n" +
                        "Récolte : ${v.maturite}\n" +
                        "Usage : ${v.usage}\n\n" +
                        v.description
                )
                .setPositiveButton("Fermer", null)
                .show()
        }
    }
}
