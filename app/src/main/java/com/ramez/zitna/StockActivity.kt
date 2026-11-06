package com.ramez.zitna

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.ramez.zitna.adapters.SortieAdapter
import com.ramez.zitna.data.Reglages
import com.ramez.zitna.data.Sortie
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Ui
import com.ramez.zitna.vues.JarresView
import kotlin.math.ceil

/** Onglet « Jarres » : le stock d'huile dessiné en khabia + ventes, 3oula et dons. */
class StockActivity : AppCompatActivity() {

    private lateinit var db: ZitnaDb
    private lateinit var adapter: SortieAdapter
    private lateinit var entete: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_stock)
        db = ZitnaDb(this)
        Ui.entete(this, "Mes jarres", "Le stock d'huile de la maison", retour = false)
        Ui.navigation(this, Ui.STOCK)

        val liste = findViewById<ListView>(R.id.listeSorties)
        entete = layoutInflater.inflate(R.layout.entete_stock, liste, false)
        liste.addHeaderView(entete, null, false)
        adapter = SortieAdapter(this)
        liste.adapter = adapter
        liste.setOnItemLongClickListener { _, _, position, _ ->
            val index = position - liste.headerViewsCount
            if (index >= 0) confirmerSuppression(adapter.getItem(index))
            true
        }
        findViewById<View>(R.id.fabAjouter).setOnClickListener {
            startActivity(Intent(this, SortieFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        rafraichir()
    }

    private fun rafraichir() {
        val sorties = db.sorties()
        adapter.mettreAJour(sorties)
        val b = db.bilan()
        val capacite = Reglages(this).capaciteJarre

        entete.findViewById<TextView>(R.id.tvStock).text = Format.litres(b.stock)
        val nbJarres = ceil(b.stock / capacite).toInt()
        entete.findViewById<TextView>(R.id.tvJarres).text =
            "${resources.getQuantityString(R.plurals.nb_jarres, nbJarres, nbJarres)} de $capacite L"
        entete.findViewById<JarresView>(R.id.jarres).definir(b.stock, capacite)
        entete.findViewById<TextView>(R.id.tvProduit).text = Format.litres(b.litresProduits)
        entete.findViewById<TextView>(R.id.tvSorti).text = Format.litres(b.litresSortis)
        entete.findViewById<TextView>(R.id.tvRecettes).text = Format.dt(b.recettes)
        entete.findViewById<TextView>(R.id.tvNbSorties).text = sorties.size.toString()
        entete.findViewById<View>(R.id.tvAucuneSortie).visibility = if (sorties.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun confirmerSuppression(s: Sortie) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Annuler cette sortie ?")
            .setMessage("Les ${Format.litres(s.litres)} retourneront dans les jarres.")
            .setNegativeButton("Garder", null)
            .setPositiveButton("Annuler la sortie") { _, _ ->
                db.supprimerSortie(s.id)
                rafraichir()
            }
            .show()
    }
}
