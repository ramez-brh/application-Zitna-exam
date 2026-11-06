package com.ramez.zitna.adapters

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.ramez.zitna.R
import com.ramez.zitna.data.Sortie
import com.ramez.zitna.util.Format

/** Sorties d'huile : vente (vert), 3oula de la famille (or), don (terre cuite). */
class SortieAdapter(private val context: Context) : BaseAdapter() {

    private var sorties: List<Sortie> = emptyList()

    fun mettreAJour(liste: List<Sortie>) {
        sorties = liste
        notifyDataSetChanged()
    }

    override fun getCount(): Int = sorties.size
    override fun getItem(position: Int): Sortie = sorties[position]
    override fun getItemId(position: Int): Long = sorties[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val vue = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_sortie, parent, false)
        val h = vue.tag as? Holder ?: Holder(vue).also { vue.tag = it }
        val s = sorties[position]

        val (titre, icone, fond, couleur) = when (s.type) {
            Sortie.VENTE -> Apparence("Vente", R.drawable.ic_piece, R.drawable.bg_puce_succes, R.color.succes)
            Sortie.AOULA -> Apparence("3oula de la famille", R.drawable.ic_home, R.drawable.bg_puce_or, R.color.or_fonce)
            else -> Apparence("Don", R.drawable.ic_coeur, R.drawable.bg_puce_terre, R.color.terre)
        }
        h.fond.setBackgroundResource(fond)
        h.icone.setImageResource(icone)
        h.icone.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(context, couleur))
        h.titre.text = titre
        h.detail.text = if (s.note.isBlank()) Format.date(s.date) else "${Format.date(s.date)} · ${s.note}"
        h.litres.text = "− ${Format.litres(s.litres)}"
        h.montant.text = when (s.type) {
            Sortie.VENTE -> "+ ${Format.dt(s.montant)}"
            Sortie.AOULA -> "pour la maison"
            else -> "offert"
        }
        return vue
    }

    private data class Apparence(val titre: String, val icone: Int, val fond: Int, val couleur: Int)

    private class Holder(v: View) {
        val fond: View = v.findViewById(R.id.vFondType)
        val icone: ImageView = v.findViewById(R.id.ivType)
        val titre: TextView = v.findViewById(R.id.tvSortieTitre)
        val detail: TextView = v.findViewById(R.id.tvSortieDetail)
        val litres: TextView = v.findViewById(R.id.tvSortieLitres)
        val montant: TextView = v.findViewById(R.id.tvSortieMontant)
    }
}
