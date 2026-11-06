package com.ramez.zitna

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.ramez.zitna.adapters.ParcelleAdapter
import com.ramez.zitna.data.ZitnaDb
import com.ramez.zitna.util.Ui

/** Onglet « Parcelles » : la liste des champs d'oliviers et leur avancement. */
class ParcellesActivity : AppCompatActivity() {

    private lateinit var db: ZitnaDb
    private lateinit var adapter: ParcelleAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parcelles)
        db = ZitnaDb(this)
        Ui.navigation(this, Ui.PARCELLES)

        adapter = ParcelleAdapter(this)
        val liste = findViewById<ListView>(R.id.listeParcelles)
        liste.adapter = adapter
        liste.setOnItemClickListener { _, _, position, _ ->
            val intent = Intent(this, ParcelleDetailActivity::class.java)
            intent.putExtra(ParcelleDetailActivity.EXTRA_ID, adapter.getItem(position).id)
            startActivity(intent)
        }
        findViewById<View>(R.id.fabAjouter).setOnClickListener {
            startActivity(Intent(this, ParcelleFormActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val parcelles = db.parcelles()
        adapter.mettreAJour(parcelles, db.kgParParcelle())
        val n = parcelles.size
        Ui.entete(this, "Mes parcelles",
            "${resources.getQuantityString(R.plurals.nb_parcelles, n, n)} · ${parcelles.sumOf { it.arbres }} oliviers", retour = false)
        findViewById<View>(R.id.layoutVide).visibility = if (parcelles.isEmpty()) View.VISIBLE else View.GONE
    }
}
