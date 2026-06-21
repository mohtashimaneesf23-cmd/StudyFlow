package com.example.studyflow

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class SplashActivity : AppCompatActivity() {

    private val splashDelayMillis = 2200L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Play the entrance animation on the logo
        val logo = findViewById<ImageView>(R.id.ivLogo)
        val anim = AnimationUtils.loadAnimation(this, R.anim.fade_scale_in)
        logo.startAnimation(anim)

        // After the delay, decide where to send the user
        Handler(Looper.getMainLooper()).postDelayed({
            val currentUser = FirebaseAuth.getInstance().currentUser
            val destination = if (currentUser != null) {
                MainActivity::class.java   // already signed in -> straight into the app
            } else {
                LoginActivity::class.java  // not signed in -> Login screen
            }
            startActivity(Intent(this, destination))
            finish() // remove splash from the back stack
        }, splashDelayMillis)
    }
}
