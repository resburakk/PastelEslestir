package com.pasteleslestir.oyun

import android.app.Activity
import android.content.SharedPreferences
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.window.OnBackInvokedCallback
import android.window.OnBackInvokedDispatcher

class MainActivity : Activity() {

    private lateinit var game: Game
    private lateinit var profile: Profile
    private lateinit var sounds: Sounds
    private lateinit var view: GameView
    private val prefs: SharedPreferences by lazy { getSharedPreferences("pastel_eslestir", MODE_PRIVATE) }

    /** Panel açıkken ya da alt ekrandayken geri tuşu oyunun içinde geri gider. */
    private val backCallback = OnBackInvokedCallback { view.closePanel() }
    private var backRegistered = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        game = Game()
        game.load(prefs)
        profile = Profile(prefs)
        sounds = Sounds(this)

        window.setDecorFitsSystemWindows(false)
        view = GameView(this, game, profile, sounds) { saveAll() }
        setContentView(view)

        view.setOnApplyWindowInsetsListener { v, insets ->
            val bars = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        view.onThemeChanged = { applyTheme() }
        view.onBackStateChanged = { enabled -> setBackHandling(enabled) }
        applyTheme()
    }

    private fun saveAll() {
        game.save(prefs)
        profile.save()
    }

    private fun applyTheme() {
        window.setBackgroundDrawable(ColorDrawable(Palette.background))
        val light = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
            WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
        window.insetsController?.setSystemBarsAppearance(if (Palette.dark) 0 else light, light)
    }

    private fun setBackHandling(enabled: Boolean) {
        if (enabled && !backRegistered) {
            onBackInvokedDispatcher.registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, backCallback)
            backRegistered = true
        } else if (!enabled && backRegistered) {
            onBackInvokedDispatcher.unregisterOnBackInvokedCallback(backCallback)
            backRegistered = false
        }
    }

    override fun onResume() {
        super.onResume()
        view.onHostResume()
    }

    override fun onPause() {
        super.onPause()
        view.onHostPause()
        saveAll()
    }

    override fun onDestroy() {
        super.onDestroy()
        sounds.release()
    }
}
