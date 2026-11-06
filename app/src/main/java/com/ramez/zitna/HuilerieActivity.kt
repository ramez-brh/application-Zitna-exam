package com.ramez.zitna

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ramez.zitna.adapters.PressageAdapter
import com.ramez.zitna.data.Pressage
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Rendement
import com.ramez.zitna.util.Ui
import com.ramez.zitna.vues.JaugeView

/** Onglet « Huilerie » : jauge du rendement moyen + liste des passages au moulin. */
class HuilerieActivity : AppCompatActivity() {

    private lateinit var db: ZitnaDb
    private lateinit var adapter: PressageAdapter
    private lateinit var entete: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_huilerie)
        db = ZitnaDb(this)
        Ui.entete(this, "Huilerie", "Vos passages à la maâsra", retour = false)
        Ui.navigation(this, Ui.HUILERIE)

        val liste = findViewById<ListView>(R.id.listePressages)
        entete = layoutInflater.inflate(R.layout.entete_huilerie, liste, false)
        liste.addHeaderView(entete, null, false)
        adapter = PressageAdapter(this)
        liste.adapter = adapter
        liste.setOnItemLongClickListener { _, _, position, _ ->
            val index = position - liste.headerViewsCount
            if (index >= 0) confirmerSuppression(adapter.getItem(index))
            true
        }
        findViewById<View>(R.id.fabAjouter).setOnClickListener {
            startActivity(Intent(this, PressageFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        rafraichir()
    }

    private fun rafraichir() {
        val pressages = db.pressages()
        adapter.mettreAJour(pressages)
        val b = db.bilan()

        entete.findViewById<JaugeView>(R.id.jauge).definir(b.rendementMoyen)
        val verdict = Rendement.de(b.rendementMoyen)
        val tvVerdict = entete.findViewById<TextView>(R.id.tvVerdict)
        tvVerdict.text = verdict.libelle
        tvVerdict.setBackgroundResource(verdict.fond)
        tvVerdict.setTextColor(ContextCompat.getColor(this, verdict.couleur))
        entete.findViewById<TextView>(R.id.tvConseil).text = verdict.conseil

        entete.findViewById<TextView>(R.id.tvKgPresses).text = Format.kg(b.kgPresses)
        entete.findViewById<TextView>(R.id.tvLitres).text = Format.litres(b.litresProduits)
        entete.findViewById<TextView>(R.id.tvCoutMoulin).text = Format.dt(b.coutHuilerie)
        entete.findViewById<TextView>(R.id.tvAttente).text =
            if (b.kgEnAttente > 0) "${Format.kg(b.kgEnAttente)} d'olives attendent le moulin" else "Toutes vos olives ont été pressées."

        val n = pressages.size
        entete.findViewById<TextView>(R.id.tvNbPassages).text = resources.getQuantityString(R.plurals.nb_passages, n, n)
        entete.findViewById<View>(R.id.tvAucunPassage).visibility = if (n == 0) View.VISIBLE else View.GONE
    }

    private fun confirmerSuppression(p: Pressage) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Supprimer ce passage ?")
            .setMessage("${p.huilerie} · ${Format.date(p.date)} · ${Format.litres(p.litres)}")
            .setNegativeButton("Annuler", null)
            .setPositiveButton("Supprimer") { _, _ ->
                db.supprimerPressage(p.id)
                rafraichir()
            }
            .show()
    }
}
