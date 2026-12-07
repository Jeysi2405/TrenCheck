# TrenSit

**TrenSit** *(repository: `Jeysi2405/TrenCheck`)* is an offline-first Metro Manila rail transit companion built for daily commuters riding **LRT-1** (including Cavite Extension Phase 1), **LRT-2**, and **MRT-3**. Styled on a pure AMOLED `#000000` canvas with line-reactive dark glassmorphism and Urbanist typography, TrenSit delivers instant offline fare calculations, cross-line transfer guides, street-side gate directions, local Beep card balance tracking, and vibration-only proximity stop alerts.

---

## Key Features

- **Line-Reactive Glassmorphic Ride Dashboard:** Dynamically adapts its dark tinted frosted glass surfaces to the active train line (`LRT-1` Deep Navy & Cobalt, `LRT-2` Deep Burnt Amber, `MRT-3` Deep DOTr Crimson-Ruby) with synchronized horizontal screen slide transitions and floating smoked-glass navigation.
- **Cross-Line Transfer & Split-Fare Guide:** Automatically resolves 2-leg transfers across Metro Manila interchanges (`Doroteo Jose ↔ Recto`, `Araneta Center–Cubao`, `EDSA ↔ Taft Avenue`), breaking down per-leg fares and walkway landmarks.
- **Offline Fare Matrices & Schematic Line Maps:** Browse all 51 stations across LRT-1 (25), LRT-2 (13), and MRT-3 (13) in List or continuous schematic Map view with live **Stored Value / Single Journey** and **Regular / 50% Discounted** (Student, Senior Citizen, PWD) fare calculations.
- **Street-Side Gate & Landmark Guide:** Search stations, exits, or nearby landmarks to view exact northbound/southbound or eastbound/westbound street-side entrances, concourse crossover notes, and step-by-step interchange walks.
- **Local Beep Card Balance Tracker:** Manage multiple Beep cards offline, log trips with one-tap Undo and automatic fare deduction, sync exact turnstile balances, and receive low-balance alerts—no NFC required.
- **Quiet Vibration Stop Alerts:** Arm an on-device proximity reminder that vibrates quietly 1 station before your destination exit.
- **Interactive Button Walkthrough:** Built-in 6-step glassmorphic walkthrough with a 3-second reading timer per step (automatically shown after onboarding and replayable anytime from `Cards & Settings`).
- **Rate-Limit-Free In-App GitHub Updater:** Check for and install signed releases directly from GitHub Releases without API rate limits.

---

## Tech Stack & Requirements

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Urbanist Google Font
- **Persistence:** Room (SQLite offline station directory, 963 directed fare pairs, gate guides, Beep cards, trip logs) & Jetpack DataStore Preferences
- **Location & Alerts:** Android Fused Location Provider & Geofencing API (`play-services-location`)
- **Networking:** OkHttp (used solely for manual GitHub Releases update checks & APK downloads)
- **Minimum OS:** Android 8.0 Oreo (API 26+) · Target SDK 36

---

## Terms & Conditions

- **Commuter Reference Tool:** TrenSit provides offline fare calculations, gate entrances, and transfer guides for LRT-1, LRT-2, and MRT-3 in Metro Manila.
- **Fare & Gate Accuracy:** Fare matrices and station entrance details are compiled from official public transit schedules and fare tables. Rates and gate access may change following official rail operator advisories; always verify final fares at official station ticket booths or turnstiles.
- **Commuter Responsibility:** Users remain responsible for carrying valid fare media and IDs (for 50% Student, Senior Citizen, or PWD discounts) and observing platform safety rules.

---

## Privacy & Offline Data Policy

- **100% Local Data Storage:** Beep card labels, balances, trip logs, and home station preferences are stored strictly on-device via Room and Jetpack DataStore. TrenSit operates no backend user accounts and uploads zero personal or trip data.
- **On-Device Location Usage:** Location permission (`ACCESS_FINE_LOCATION`) is used exclusively on-device to trigger vibration stop alerts one station before your destination and is never shared or transmitted.
- **Manual Update Checks:** Network access (`INTERNET`) is used only when you check GitHub Releases for app updates.

---

## Copyright & Trademark Disclaimer

**© 2026 TrenSit · Jeysi2405. All rights reserved.**

TrenSit is an independent commuter utility and is **not** affiliated with, endorsed by, or officially connected to **Light Rail Manila Corporation (LRMC)**, **Light Rail Transit Authority (LRTA)**, **Department of Transportation (DOTr)**, **Metro Rail Transit Corporation (MRTC)**, or **AF Payments Inc. (beep™)**. All transit agency logos, marks, and names belong to their respective owners and are used solely for commuter identification.
