# Stove Heating Module for Android

Same module as the desktop app. CapacitorHttp is on, so the phone talks to your plant gateway
without browser CORS limits, and plain http:// gateways on the plant LAN are allowed.

## Build the APK (pick one)

A. No local tools: put this folder in a GitHub repo, open Actions, run "Build Android APK",
   download `stove-heating-module-apk` (contains app-debug.apk).

B. On a PC with Android Studio or JDK 17 + Android SDK:
   npm install
   npx cap add android
   npm run apk
   APK: android/app/build/outputs/apk/debug/app-debug.apk

Install: copy the APK to the phone, allow "install unknown apps", open it.

## Connect to SCADA
Phones cannot read Modbus or OPC UA directly. Run the Windows app (or `bridge.js`) on a plant PC,
set `"host": "0.0.0.0"` in its config.json, then in the phone app open SCADA, choose REST/JSON
gateway and enter http://<PC-IP>:8787/tags. Keep `allowWrites` false on a network-reachable bridge.

## Windows installer
The same workflow also builds, on a Windows runner:
- `StoveHeatingModule-Setup.exe`: installer (current user, desktop and Start-menu shortcut)
- `StoveHeatingModule-Portable.exe`: runs without installing
Both are attached to the GitHub Release with the APK. Local build: copy `www` into `desktop/www`, then in `desktop` run `npm install` and `npm run dist`.
