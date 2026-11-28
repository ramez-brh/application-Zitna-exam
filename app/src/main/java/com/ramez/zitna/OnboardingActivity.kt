package com.ramez.zitna

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.ramez.zitna.data.Reglages
import com.ramez.zitna.data.ZitnaDb

/** Présentation en 3 pages puis création du profil (prénom, domaine, objectif). */
class OnboardingActivity : AppCompatActivity() {

    private data class Page(val image: Int, val titre: String, val texte: String)

    private val pages = listOf(
        Page(R.drawable.amb_recolte, "Chaque olivier compte",
            "Notez vos parcelles et chaque journée de cueillette : kilos, caisses et cueilleurs. Le coût de la main-d'œuvre se calcule tout seul."),
        Page(R.drawable.amb_moulin, "Le moulin sous contrôle",
            "À chaque passage à la maâsra, Zitna calcule votre rendement et vous dit s'il est bon, correct ou faible."),
        Page(R.drawable.amb_jarres, "Votre huile, jarre par jarre",
            "Suivez le stock, la 3oula de la famille et vos ventes. Puis laissez le simulateur décider : olives ou huile ?")
    )

    private var index = 0
    private lateinit var reglages: Reglages
    private lateinit var blocPage: View
    private lateinit var blocFormulaire: View
    private lateinit var ivIllustration: ImageView
    private lateinit var tvTitre: TextView
    private lateinit var tvTexte: TextView
    private lateinit var btnSuivant: MaterialButton
    private lateinit var btnPasser: TextView
    private lateinit var points: List<View>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)
        reglages = Reglages(this)

        blocPage = findViewById(R.id.blocPage)
        blocFormulaire = findViewById(R.id.blocFormulaire)
        ivIllustration = findViewById(R.id.ivIllustration)
        ivIllustration.clipToOutline = true   // coins arrondis de la photo
        tvTitre = findViewById(R.id.tvTitre)
        tvTexte = findViewById(R.id.tvTexte)
        btnSuivant = findViewById(R.id.btnSuivant)
        btnPasser = findViewById(R.id.btnPasser)
        points = listOf<View>(findViewById(R.id.point1), findViewById(R.id.point2), findViewById(R.id.point3), findViewById(R.id.point4))

        afficherPage(0, false)

        btnSuivant.setOnClickListener {
            when {
                index < pages.size - 1 -> afficherPage(index + 1, true)
                index == pages.size - 1 -> montrerFormulaire()
                else -> terminer()
            }
        }
        btnPasser.setOnClickListener { montrerFormulaire() }
    }

    private fun afficherPage(i: Int, animer: Boolean) {
        index = i
        val page = pages[i]
        ivIllustration.setImageResource(page.image)
        tvTitre.text = page.titre
        tvTexte.text = page.texte
        if (animer) {
            blocPage.alpha = 0f
            blocPage.translationX = 80f
            blocPage.animate().alpha(1f).translationX(0f).setDuration(350).start()
        }
        majPoints(i)
    }

    private fun majPoints(actif: Int) {
        val dp = resources.displayMetrics.density
        points.forEachIndexed { i, point ->
            val params = point.layoutParams
            params.width = ((if (i == actif) 24 else 8) * dp).toInt()
            point.layoutParams = params
            point.setBackgroundResource(if (i == actif) R.drawable.bg_point_actif else R.drawable.bg_point)
        }
    }

    private fun montrerFormulaire() {
        index = pages.size
        blocPage.visibility = View.GONE
        blocFormulaire.visibility = View.VISIBLE
        blocFormulaire.alpha = 0f
        blocFormulaire.animate().alpha(1f).setDuration(350).start()
        btnPasser.visibility = View.INVISIBLE
        btnSuivant.text = "Commencer ma saison"
        majPoints(3)
        findViewById<TextInputEditText>(R.id.etPrenom).setText(reglages.prenom)
        findViewById<TextInputEditText>(R.id.etObjectif).setText(reglages.objectifKg.toString())
    }

    private fun terminer() {
        val tilPrenom = findViewById<TextInputLayout>(R.id.tilPrenom)
        val tilObjectif = findViewById<TextInputLayout>(R.id.tilObjectif)
        val prenom = findViewById<TextInputEditText>(R.id.etPrenom).text?.toString()?.trim() ?: ""
        val domaine = findViewById<TextInputEditText>(R.id.etDomaine).text?.toString()?.trim() ?: ""
        val objectif = findViewById<TextInputEditText>(R.id.etObjectif).text?.toString()?.toIntOrNull() ?: 0
        tilPrenom.error = null
        tilObjectif.error = null

        if (prenom.isEmpty()) {
            tilPrenom.error = "Comment vous appelez-vous ?"
            return
        }
        if (objectif <= 0) {
            tilObjectif.error = "Indiquez un objectif en kilos"
            return
        }

        reglages.prenom = prenom
        reglages.domaine = domaine.ifEmpty { "Domaine de $prenom" }
        reglages.objectifKg = objectif
        if (findViewById<CheckBox>(R.id.cbExemple).isChecked) {
            ZitnaDb(this).chargerExemple(reglages.salaire.toDouble(), reglages.prixMaasra.toDouble(), reglages.prixHuile.toDouble())
        }
        reglages.onboardingFait = true

        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
