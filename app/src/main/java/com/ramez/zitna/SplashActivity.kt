package com.ramez.zitna

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.ramez.zitna.data.Reglages
import com.ramez.zitna.util.Dates

/** Écran de démarrage : logo animé, puis accueil (ou présentation au premier lancement). */
class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())
    private val suite = Runnable {
        val cible = if (Reglages(this).onboardingFait) MainActivity::class.java else OnboardingActivity::class.java
        startActivity(Intent(this, cible))
        @Suppress("DEPRECATION")
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        findViewById<TextView>(R.id.tvSaison).text = "Saison ${Dates.saison()}"

        val logo = findViewById<View>(R.id.ivLogo)
        logo.scaleX = 0.3f
        logo.scaleY = 0.3f
        logo.alpha = 0f
        logo.animate().scaleX(1f).scaleY(1f).alpha(1f)
            .setDuration(800).setInterpolator(OvershootInterpolator(1.8f)).start()

        val bloc = findViewById<View>(R.id.blocLogo)
        bloc.translationY = 60f
        bloc.animate().translationY(0f).setDuration(800).start()

        handler.postDelayed(suite, 1900)
    }

    override fun onDestroy() {
        handler.removeCallbacks(suite)
        super.onDestroy()
    }
}
