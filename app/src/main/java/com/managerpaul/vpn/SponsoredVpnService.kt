package com.managerpaul.vpn

import android.net.VpnService

/**
 * VPN service entry point.
 * A real tunnel must be implemented with a vetted tunnel engine and an authorized gateway.
 * This starter intentionally does not create a dummy interface or claim to connect.
 */
class SponsoredVpnService : VpnService()
