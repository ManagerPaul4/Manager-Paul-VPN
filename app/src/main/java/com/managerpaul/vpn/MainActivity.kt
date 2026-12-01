package com.managerpaul.vpn

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.net.Uri
import com.wireguard.android.backend.GoBackend
import com.wireguard.android.backend.Tunnel
import com.wireguard.config.Config
import java.io.BufferedReader
import java.io.StringReader
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private var backend: GoBackend? = null
    private var importedConfig: Config? = null
    private var connected = false
    private var connectionStartedAt = 0L
    private val mainHandler = Handler(Looper.getMainLooper())
    private var statusTitle: TextView? = null
    private var statusSubtitle: TextView? = null
    private var serverTitle: TextView? = null
    private var serverSubtitle: TextView? = null
    private var connectButton: TextView? = null

    private val durationTicker = object : Runnable {
        override fun run() {
            if (connected) {
                refreshStatus()
                mainHandler.postDelayed(this, 1000)
            }
        }
    }

    private val vpnTunnel = object : Tunnel {
        override fun getName(): String = "ManagerPaul"
        override fun onStateChange(newState: Tunnel.State) {
            connected = newState == Tunnel.State.UP
            if (connected && connectionStartedAt == 0L) {
                connectionStartedAt = SystemClock.elapsedRealtime()
            } else if (!connected) {
                connectionStartedAt = 0L
            }
            runOnUiThread {
                mainHandler.removeCallbacks(durationTicker)
                refreshStatus()
                if (connected) mainHandler.post(durationTicker)
            }
        }
    }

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
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(navy)
            addView(page)
        }

        page.addView(label("MANAGER PAUL", 13f, pale, true, Gravity.CENTER))
        page.addView(label("VPN", 29f, Color.WHITE, true, Gravity.CENTER).apply {
            setPadding(0, dp(3), 0, dp(2))
        })
        page.addView(label("PRIVATE CONNECTION  •  SIMPLE & SECURE", 10f, muted, true, Gravity.CENTER))
        page.addView(space(30))

        val statusCard = card()
        statusCard.addView(label("CONNECTION STATUS", 11f, muted, true, Gravity.CENTER))
        statusTitle = label("NOT CONNECTED", 20f, Color.WHITE, true, Gravity.CENTER).apply {
            setPadding(0, dp(12), 0, dp(5))
        }
        statusSubtitle = label("Import a WireGuard profile to begin", 12f, pale, false, Gravity.CENTER)
        statusCard.addView(statusTitle)
        statusCard.addView(statusSubtitle)
        page.addView(statusCard)

        page.addView(space(22))
        val connect = TextView(this).apply {
            connectButton = this
            text = getString(R.string.connect)
            textSize = 16f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = rounded(blue, 100)
            setPadding(dp(30), dp(19), dp(30), dp(19))
            elevation = dp(5).toFloat()
            setOnClickListener { toggleVpn() }
        }
        page.addView(connect, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))

        val importConfig = TextView(this).apply {
            text = "IMPORT WIREGUARD CONFIGURATION"
            textSize = 13f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = rounded(panel, 100)
            setPadding(dp(20), dp(16), dp(20), dp(16))
            setOnClickListener {
                val picker = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                    addCategory(Intent.CATEGORY_OPENABLE)
                    type = "*/*"
                }
                startActivityForResult(picker, 410)
            }
        }
        page.addView(space(12))
        page.addView(importConfig, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        page.addView(space(25))

        val serverCard = card()
        serverCard.addView(label("SERVER LOCATION", 11f, muted, true, Gravity.START))
        serverTitle = label("No server selected", 16f, Color.WHITE, true, Gravity.START).apply {
            setPadding(0, dp(10), 0, dp(3))
        }
        serverSubtitle = label("Import an authorised WireGuard .conf file.", 12f, pale, false, Gravity.START)
        serverCard.addView(serverTitle)
        serverCard.addView(serverSubtitle)
        page.addView(serverCard)

        page.addView(space(18))
        val infoCard = card()
        infoCard.addView(label("YOUR PRIVACY MATTERS", 12f, Color.WHITE, true, Gravity.START))
        infoCard.addView(label(
            "When connected, WireGuard routes traffic through the VPN server in your imported profile. " +
                "Choose a VPN provider you trust and verify your public IP after connecting.",
            12f, pale, false, Gravity.START
        ).apply { setPadding(0, dp(9), 0, 0) })
        page.addView(infoCard)

        page.addView(space(18))
        page.addView(label(
            "MANAGER PAUL VPN  •  VERSION 2.2\nUse an authorised VPN service and profile.",
            10f, muted, false, Gravity.CENTER
        ))
        setContentView(scroll)
        restoreSavedProfile()
    }

    private fun restoreSavedProfile() {
        try {
            val saved = ProfileVault.load(this) ?: return
            importedConfig = Config.parse(BufferedReader(StringReader(saved)))
            refreshStatus()
        } catch (_: Exception) {
            ProfileVault.delete(this)
            AlertDialog.Builder(this)
                .setTitle("Saved profile unavailable")
                .setMessage("The saved profile could not be decrypted or read. Please import your WireGuard configuration again.")
                .setPositiveButton("OK", null).show()
        }
    }

    @Deprecated("Uses the platform activity result API for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 411) {
            if (resultCode == RESULT_OK) importedConfig?.let { startTunnel(it) }
            return
        }
        if (requestCode != 410 || resultCode != RESULT_OK) return
        val uri: Uri = data?.data ?: return
        try {
            val profile = contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: throw IllegalArgumentException("Could not read the selected file.")
            val parsed = Config.parse(BufferedReader(StringReader(profile)))
            ProfileVault.save(this, profile)
            importedConfig = parsed
            refreshStatus()
            AlertDialog.Builder(this)
                .setTitle("Configuration imported")
                .setMessage("Your WireGuard profile was imported and saved encrypted on this phone.")
                .setPositiveButton("OK", null).show()
        } catch (e: Exception) {
            AlertDialog.Builder(this).setTitle("Import failed")
                .setMessage("The selected profile could not be imported and securely saved. Please choose a valid WireGuard .conf file and try again.")
                .setPositiveButton("OK", null).show()
        }
    }

    private fun toggleVpn() {
        val config = importedConfig
        if (config == null) {
            AlertDialog.Builder(this).setTitle("Import a profile first")
                .setMessage("Import your authorised WireGuard .conf file before connecting.")
                .setPositiveButton("OK", null).show()
            return
        }
        val permissionIntent = VpnService.prepare(this)
        if (permissionIntent != null) {
            startActivityForResult(permissionIntent, 411)
            return
        }
        startTunnel(config)
    }

    private fun startTunnel(config: Config) {
        Thread {
            try {
                val activeBackend = backend ?: GoBackend(applicationContext).also { backend = it }
                val targetState = if (connected) Tunnel.State.DOWN else Tunnel.State.UP
                activeBackend.setState(vpnTunnel, targetState, config)
                runOnUiThread {
                    refreshStatus()
                    AlertDialog.Builder(this)
                        .setTitle(if (targetState == Tunnel.State.UP) "VPN connected" else "VPN disconnected")
                        .setMessage(if (targetState == Tunnel.State.UP) "WireGuard reports that the tunnel is up. Verify internet access before relying on it." else "The WireGuard tunnel is disconnected.")
                        .setPositiveButton("OK", null).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    AlertDialog.Builder(this).setTitle("VPN connection failed")
                        .setMessage("The tunnel could not start. Check that your profile is valid and its server is reachable.")
                        .setPositiveButton("OK", null).show()
                }
            }
        }.start()
    }

    private fun refreshStatus() {
        val hasProfile = importedConfig != null
        statusTitle?.text = if (connected) "CONNECTED" else "NOT CONNECTED"
        statusSubtitle?.text = when {
            connected -> "Connected for ${formatDuration()}"
            hasProfile -> "Configuration saved securely — ready to connect"
            else -> "Import a WireGuard profile to begin"
        }
        serverTitle?.text = if (hasProfile) "WireGuard server selected" else "No server selected"
        serverSubtitle?.text = if (hasProfile) "Encrypted profile stored on this device" else "Import an authorised WireGuard .conf file."
        connectButton?.text = if (connected) "DISCONNECT" else "CONNECT"
    }

    private fun formatDuration(): String {
        val seconds = ((SystemClock.elapsedRealtime() - connectionStartedAt).coerceAtLeast(0L) / 1000L)
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        val remainingSeconds = seconds % 60
        return if (hours > 0) String.format("%d:%02d:%02d", hours, minutes, remainingSeconds)
        else String.format("%02d:%02d", minutes, remainingSeconds)
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(durationTicker)
        super.onDestroy()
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
}
