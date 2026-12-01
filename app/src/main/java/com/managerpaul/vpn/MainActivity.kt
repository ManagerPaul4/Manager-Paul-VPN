package com.managerpaul.vpn

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val requestCode = 4101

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
            text = "SECURE • SIMPLE • ONE-TAP"
            textSize = 12f
            setTextColor(Color.rgb(174, 197, 226))
            gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            text = "NOT CONNECTED"
            textSize = 17f
            setTextColor(Color.rgb(191, 219, 254))
            gravity = Gravity.CENTER
            setPadding(0, 52, 0, 28)
        }
        val connect = Button(this).apply {
            text = "EASY CONNECT"
            textSize = 17f
            setOnClickListener { requestVpnPermission() }
        }
        val note = TextView(this).apply {
            text = "Airtel-sponsored access is not active yet. An approved Airtel offer or sponsored gateway and its configuration are required before this app can provide sponsored data."
            textSize = 13f
            setTextColor(Color.rgb(174, 197, 226))
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(status)
        root.addView(connect)
        root.addView(note)
        setContentView(root)
    }

    private fun requestVpnPermission() {
        val prepare = VpnService.prepare(this)
        if (prepare != null) startActivityForResult(prepare, requestCode)
        else onActivityResult(requestCode, RESULT_OK, null)
    }

    @Deprecated("Deprecated by Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == this.requestCode && resultCode == RESULT_OK) {
            status.text = "VPN PERMISSION GRANTED — SERVER NOT CONFIGURED"
            // Deliberately do not start a fake tunnel. Configure an authorized gateway first.
        }
    }
}
