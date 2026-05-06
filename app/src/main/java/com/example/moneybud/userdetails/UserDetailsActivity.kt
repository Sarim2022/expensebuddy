package com.example.moneybud.userdetails

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge

/**
 * Declared for edge-to-edge parity with [com.example.moneybud.MainActivity].
 * The main flow hosts [UserDetailsForm] inside [MainActivity]; register this activity in the manifest if you need a standalone entry.
 */
class UserDetailsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
    }
}

