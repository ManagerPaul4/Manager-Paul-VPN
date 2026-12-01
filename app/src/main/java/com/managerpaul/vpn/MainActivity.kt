package com.managerpaul.vpn

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val navy = Color.rgb(5, 18, 43)
    private val panel = Color.rgb(13, 34, 69)
    private val blue = Color.rgb(35, 112, 238)
    private val pale = Color.rgb(190, 211, 241)
    private val muted = Color.rgb(128, 157, 195)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(24), dp(22), dp(24))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(navy, Color.rgb(7, 31, 72), navy)
            )
        }
        val scroll = ScrollView(this).apply { addView(page) }

        page.addView(label("MANAGER PAUL", 13f, pale, true, Gravity.CENTER))
        page.addView(label("VPN", 29f, Color.WHITE, true, Gravity.CENTER).apply {
            setPadding(0, dp(3), 0, dp(2))
        })
        page.addView(label("PRIVATE CONNECTION  •  SIMPLE & SECURE", 10f, muted, true, Gravity.CENTER))
        page.addView(space(30))

        val statusCard = card()
        statusCard.addView(label("CONNECTION STATUS", 11f, muted, true, Gravity.CENTER))
        statusCard.addView(label("NOT CONNECTED", 20f, Color.WHITE, true, Gravity.CENTER).apply {
            setPadding(0, dp(12), 0, dp(5))
        })
        statusCard.addView(label("VPN server not configured", 12f, pale, false, Gravity.CENTER))
        page.addView(statusCard)

        page.addView(space(22))
        val connect = TextView(this).apply {
            text = "CONNECT"
            textSize = 16f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = rounded(blue, 100)
            setPadding(dp(30), dp(19), dp(30), dp(19))
            elevation = dp(5).toFloat()
            setOnClickListener { showSetupNotice() }
        }
        page.addView(connect, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        page.addView(space(25))

        val serverCard = card()
        serverCard.addView(label("SERVER LOCATION", 11f, muted, true, Gravity.START))
        serverCard.addView(label("No server selected", 16f, Color.WHITE, true, Gravity.START).apply {
            setPadding(0, dp(10), 0, dp(3))
        })
        serverCard.addView(label("Add an authorised VPN server to continue.", 12f, pale, false, Gravity.START))
        page.addView(serverCard)

        page.addView(space(18))
        val infoCard = card()
        infoCard.addView(label("YOUR PRIVACY MATTERS", 12f, Color.WHITE, true, Gravity.START))
        infoCard.addView(label(
            "A VPN connection can protect traffic between this phone and a trusted VPN server. " +
                "This preview does not yet create an encrypted tunnel.",
            12f, pale, false, Gravity.START
        ).apply { setPadding(0, dp(9), 0, 0) })
        page.addView(infoCard)

        page.addView(space(18))
        page.addView(label(
            "MANAGER PAUL VPN  •  PREVIEW BUILD\nAirtel-sponsored access is not enabled.",
            10f, muted, false, Gravity.CENTER
        ))
        setContentView(scroll)
    }

    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18), dp(18), dp(18), dp(18))
        background = rounded(panel, 18)
        elevation = dp(2).toFloat()
    }

    private fun label(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean,
        gravityValue: Int
    ) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        gravity = gravityValue
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun showSetupNotice() {
        AlertDialog.Builder(this)
            .setTitle("VPN server required")
            .setMessage(
                "The app interface is ready, but a real VPN connection cannot start until an authorised " +
                    "VPN server and valid connection profile are configured. This preview does not provide " +
                    "free internet or bypass Airtel billing. Airtel-sponsored access requires Airtel's " +
                    "approval and network configuration."
            )
            .setPositiveButton("OK", null)
            .show()
    }
}
