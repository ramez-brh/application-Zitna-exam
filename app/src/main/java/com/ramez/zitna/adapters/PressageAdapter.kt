package com.ramez.zitna.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.ramez.zitna.R
import com.ramez.zitna.data.Pressage
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Rendement

/** Passages au moulin : le badge de rendement change de couleur selon le verdict. */
class PressageAdapter(private val context: Context) : BaseAdapter() {

    private var pressages: List<Pressage> = emptyList()

    fun mettreAJour(liste: List<Pressage>) {
        pressages = liste
        notifyDataSetChanged()
    }

    override fun getCount(): Int = pressages.size
    override fun getItem(position: Int): Pressage = pressages[position]
    override fun getItemId(position: Int): Long = pressages[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val vue = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_pressage, parent, false)
        val h = vue.tag as? Holder ?: Holder(vue).also { vue.tag = it }
        val p = pressages[position]
        val verdict = Rendement.de(p.rendement)

        h.huilerie.text = p.huilerie
        h.date.text = Format.date(p.date)
        h.badge.text = Format.pct(p.rendement)
        h.badge.setBackgroundResource(verdict.fond)
        h.badge.setTextColor(ContextCompat.getColor(context, verdict.couleur))
        h.conversion.text = "${Format.kg(p.kgOlives)} → ${Format.litres(p.litres)}"
        h.cout.text = Format.dt(p.cout)
        return vue
    }

    private class Holder(v: View) {
        val huilerie: TextView = v.findViewById(R.id.tvHuilerie)
        val date: TextView = v.findViewById(R.id.tvPressageDate)
        val badge: TextView = v.findViewById(R.id.tvBadge)
        val conversion: TextView = v.findViewById(R.id.tvConversion)
        val cout: TextView = v.findViewById(R.id.tvPressageCout)
    }
}
