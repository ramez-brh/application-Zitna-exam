package com.ramez.zitna.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.ramez.zitna.R
import com.ramez.zitna.data.Variete
import com.ramez.zitna.util.Ui

/** Grille du guide des variétés (GridView à 2 colonnes). */
class VarieteAdapter(private val context: Context, private val varietes: List<Variete>) : BaseAdapter() {

    override fun getCount(): Int = varietes.size
    override fun getItem(position: Int): Variete = varietes[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val vue = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_variete, parent, false)
        val v = varietes[position]
        Ui.teinte(vue.findViewById(R.id.vPastille), Ui.couleurVariete(context, v.couleur)) // trait à la couleur de la variété
        val photo = vue.findViewById<ImageView>(R.id.ivVariete)
        photo.setImageResource(Ui.photoVariete(context, v.couleur))
        photo.clipToOutline = true
        vue.findViewById<TextView>(R.id.tvVarieteNom).text = v.nom
        vue.findViewById<TextView>(R.id.tvVarieteRegion).text = v.region
        vue.findViewById<TextView>(R.id.tvVarieteRendement).text = v.rendement
        vue.findViewById<TextView>(R.id.tvVarieteUsage).text = v.usage
        return vue
    }
}
