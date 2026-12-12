package com.debuginstruments.app

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // Fullscreen immersive
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        animateTitle()

        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, MainActivity::class.java))
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 3500)
    }

    private fun animateTitle() {
        val title = findViewById<TextView>(R.id.splash_title)
        val subtitle = findViewById<TextView>(R.id.splash_subtitle)

        title.alpha = 0f
        title.scaleX = 0.3f
        title.scaleY = 0.3f
        subtitle.alpha = 0f
        subtitle.translationY = 40f

        // Title animation: scale up + fade in
        val titleAnimator = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(title, View.ALPHA, 0f, 1f),
                ObjectAnimator.ofFloat(title, View.SCALE_X, 0.3f, 1f),
                ObjectAnimator.ofFloat(title, View.SCALE_Y, 0.3f, 1f)
            )
            duration = 800
            startDelay = 400
            interpolator = OvershootInterpolator(1.5f)
        }

        // Subtitle animation: slide up + fade in
        val subtitleAnimator = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(subtitle, View.ALPHA, 0f, 0.7f),
                ObjectAnimator.ofFloat(subtitle, View.TRANSLATION_Y, 40f, 0f)
            )
            duration = 600
            startDelay = 900
            interpolator = AccelerateDecelerateInterpolator()
        }

        AnimatorSet().apply {
            playTogether(titleAnimator, subtitleAnimator)
            start()
        }
    }
}
