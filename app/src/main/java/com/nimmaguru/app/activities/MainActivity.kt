package com.nimmaguru.app.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Cold start: shows [Theme.NimmaGuru.Splash] (Android 12+) then routes to login or dashboard.
 */
class MainActivity : AppCompatActivity() {

    private var splashDismissReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        splashScreen.setKeepOnScreenCondition { !splashDismissReady }
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            delay(SPLASH_MIN_MS)
            splashDismissReady = true
            if (FirebaseAuth.getInstance().currentUser == null) {
                startActivity(Intent(this@MainActivity, LoginActivity::class.java))
            } else {
                startActivity(Intent(this@MainActivity, DashboardActivity::class.java))
            }
            finish()
        }
    }

    companion object {
        private const val SPLASH_MIN_MS = 700L
    }
}
