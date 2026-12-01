# Manager Paul VPN — Android starter

Dark-blue Android project with a one-tap entry screen and Android VPN permission flow.

## Important: sponsored Airtel access
This starter does **not** provide free Airtel data and does not bypass Airtel billing.
Airtel-sponsored access requires an authorized Airtel arrangement/offer and a gateway or
sponsored-access configuration supplied by Airtel or its approved partner.

## Current status
- Android app shell and dark-blue UI: included
- One-tap VPN permission request: included
- Real encrypted tunnel: not yet implemented
- Airtel sponsored gateway/configuration: not supplied
- APK: build through the included GitHub Actions workflow

## Build an APK from an Android phone using GitHub
1. Open the repository and select the **Actions** tab.
2. Open **Build Manager Paul VPN APK** and tap **Run workflow** (or push to `main`).
3. When the workflow completes, open its run, scroll to **Artifacts**, and download `Manager-Paul-VPN-debug`.
4. Extract the ZIP and install `app-debug.apk`. Android may ask you to allow installs from that browser/file manager.

This debug APK is for testing, not public release. A production release needs signing and security review.
A real tunnel requires a vetted VPN engine, an authorized gateway, certificate/key validation,
foreground-service handling, a privacy policy, and testing.
