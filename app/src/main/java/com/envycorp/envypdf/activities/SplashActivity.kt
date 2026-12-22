package com.envycorp.envypdf.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity

// EnvyPDF splash is intentionally minimal for fast cold start:
// it only forwards to MainActivity. (Commons' BaseSplashActivity also ran
// a global-config sync + sideload check on every launch; EnvyPDF does not
// need either — theme defaults are applied once in MainActivity.)
class SplashActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
