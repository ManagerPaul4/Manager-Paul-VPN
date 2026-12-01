package com.managerpaul.vpn

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(7, 26, 53)
        window.navigationBarColor = Color.rgb(7, 26, 53)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 32, 28, 32)
            setBackgroundColor(Color.rgb(7, 26, 53))
        }
        val title = TextView(this).apply {
            text = "◆  MANAGER PAUL VPN"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "SECURE • SIMPLE • TRANSPARENT"
            textSize = 12f
            setTextColor(Color.rgb(174, 197, 226))
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "PREVIEW — NOT CONNECTED"
            textSize = 17f
            setTextColor(Color.rgb(191, 219, 254))
            gravity = Gravity.CENTER
            setPadding(0, 44, 0, 24)
        }
        val setup = Button(this).apply {
            text = "CHECK CONNECTION SETUP"
            textSize = 15f
            setOnClickListener { showSetupNotice() }
        }
        val note = TextView(this).apply {
            text = "This build is a preview only. No VPN tunnel is configured, and Airtel-sponsored access is not active."
            textSize = 13f
            setTextColor(Color.rgb(174, 197, 226))
            gravity = Gravity.CENTER
            setPadding(0, 28, 0, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(setup)
        root.addView(note)
        setContentView(root)
    }

    private fun showSetupNotice() {
        AlertDialog.Builder(this)
            .setTitle("Connection not configured")
            .setMessage(
                "Manager Paul VPN is currently a preview build. It does not create a VPN tunnel or provide free data. " +
                    "A real connection requires a vetted VPN tunnel implementation and an authorized VPN gateway. " +
                    "Airtel-sponsored access additionally requires an offer or technical configuration approved by Airtel. " +
                    "No VPN permission is requested until a working, authorized connection is configured."
            )
            .setPositiveButton("OK", null)
            .show()
    }
}
