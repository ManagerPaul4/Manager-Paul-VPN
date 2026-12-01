# Manager Paul VPN — Android preview

Manager Paul VPN is an Android project with a dark-blue branded preview screen.

## Honest feature status

| Feature | Status |
| --- | --- |
| Android app shell and branding | Included |
| Automated debug APK build | Included in GitHub Actions |
| WireGuard tunnel engine | Integrated; requires a valid authorised profile and reachable VPN server |
| VPN gateway/server | Not supplied; user must obtain an authorised server/profile |
| Airtel-sponsored access | Not enabled or authorized |
| Google Play production release | Not ready |

**Important:** Installing this preview does not connect to a VPN, provide free internet, bypass Airtel billing, or activate sponsored data. The app uses the WireGuard tunnel library and requests Android VPN permission when the user connects. A successful connection still requires a valid profile and a reachable, authorised VPN server.

## Build a test APK from an Android phone

1. Open the repository: https://github.com/ManagerPaul4/Manager-Paul-VPN
2. Tap **Actions**.
3. Open **Build Manager Paul VPN APK**.
4. Tap **Run workflow** and confirm.
5. Wait for the workflow to finish successfully.
6. Open the completed run, find **Artifacts**, and download **Manager-Paul-VPN-debug**.
7. Extract the ZIP and install the file named app-debug.apk. Android may ask you to allow installs from the app used to download the file.

The workflow runs Android unit tests, Android lint, and a debug build. A debug APK is for testing only; it is not a Play Store release.

## What is needed for a real VPN

1. Choose and integrate a maintained, security-reviewed VPN tunnel engine/protocol.
2. Obtain a lawful VPN gateway/server and configure authenticated credentials, certificates, and key rotation.
3. Implement tunnel lifecycle, foreground-service notification, reconnect handling, DNS/routing, and fail-closed behavior.
4. Complete security, privacy, and network-leak testing.
5. Publish an accurate privacy policy and complete Google Play Data safety and VPN declarations.
6. Build and sign a production Android App Bundle (AAB) using protected release keys.

## Airtel-sponsored connectivity

Sponsored access is not created by an app setting or a generic VPN configuration. It requires an Airtel-approved sponsored-data offer and the network/gateway configuration supplied by Airtel or its authorized partner. Do not use unofficial tricks to evade data charges or represent this preview as Airtel-approved.

## Google Play account requirements

Google Play says developers offering apps approved to use Android VpnService must use an Organization developer account. Google requires a valid organization identity and D-U-N-S number for that account type. Do not enter invented organization details. See:
- https://support.google.com/googleplay/android-developer/answer/10840893
- https://support.google.com/googleplay/android-developer/answer/12564964

## Repository

https://github.com/ManagerPaul4/Manager-Paul-VPN
