package com.ramez.zitna.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.ramez.zitna.R
import com.ramez.zitna.data.Parcelle
import com.ramez.zitna.data.Varietes
import com.ramez.zitna.util.Format
import com.ramez.zitna.util.Ui
import kotlin.math.roundToInt

/** Liste des parcelles avec leur avancement de récolte (ViewHolder pour recycler les cartes). */
class ParcelleAdapter(private val context: Context) : BaseAdapter() {

    private var parcelles: List<Parcelle> = emptyList()
    private var kgParParcelle: Map<Long, Double> = emptyMap()

    fun mettreAJour(liste: List<Parcelle>, kg: Map<Long, Double>) {
        parcelles = liste
        kgParParcelle = kg
        notifyDataSetChanged()
    }

    override fun getCount(): Int = parcelles.size
    override fun getItem(position: Int): Parcelle = parcelles[position]
    override fun getItemId(position: Int): Long = parcelles[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val vue = convertView ?: LayoutInflater.from(context).inflate(R.layout.item_parcelle, parent, false)
        val h = vue.tag as? Holder ?: Holder(vue).also { vue.tag = it }
        val p = parcelles[position]
        val recolte = kgParParcelle[p.id] ?: 0.0
        val pct = if (p.estimationKg > 0) (recolte / p.estimationKg * 100).roundToInt() else 0

        h.nom.text = p.nom
        h.info.text = "${p.variete} · ${p.arbres} oliviers · ${if (p.irriguee) "irriguée" else "en sec"}"
        val couleur = Varietes.parNom(context, p.variete)?.couleur
        Ui.teinte(h.pastille, Ui.couleurVariete(context, couleur))
        h.photo.setImageResource(Ui.photoVariete(context, couleur))
        h.pastille.clipToOutline = true   // la photo devient ronde
        h.progres.setProgressCompat(pct.coerceIn(0, 100), true)
        h.kg.text = "${Format.kg(recolte)} récoltés"
        h.pct.text = "$pct % de l'estimation"
        return vue
    }

    private class Holder(v: View) {
        val pastille: View = v.findViewById(R.id.vPastille)
        val photo: ImageView = v.findViewById(R.id.ivPhoto)
        val nom: TextView = v.findViewById(R.id.tvParcelleNom)
        val info: TextView = v.findViewById(R.id.tvParcelleInfo)
        val progres: LinearProgressIndicator = v.findViewById(R.id.progres)
        val kg: TextView = v.findViewById(R.id.tvParcelleKg)
        val pct: TextView = v.findViewById(R.id.tvParcellePct)
    }
}
