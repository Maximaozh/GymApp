package com.maximaozh.gymapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.maximaozh.gymapp.ui.nav.AppNav
import com.maximaozh.gymapp.ui.theme.GymAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val deps = (application as GymApp).deps

        setContent {
            GymAppTheme {
                AppNav(deps = deps)
            }
        }
    }
}
