# KarFlex

KarFlex is an Android app for renting cars and motorcycles. Users register, log in with an SMS one-time code, browse vehicles, rent one for a number of days, manage their active rentals, see their rental history and find the store on a map.

Final project for **COSC6103 Mobile Technology Solution** (BINUS University).

## Features
- **Register** with username, password and phone number (validated; passwords are stored hashed)
- **Login + OTP**: a random 4-digit code is sent by SMS to the registered phone number
- **Browse** vehicles fetched from a JSON source with Volley and stored in SQLite; vehicles that are currently rented are shown in red
- **Vehicle detail + rent** for 1–365 days, with a live total price
- **My Rental**: active rentals of the logged-in user, with *Update duration* and *Cancel*; rentals turn *Completed* automatically after their last day
- **Rental history** with search by vehicle name (Active in green, Completed in gray)
- **Store location** on OpenStreetMap with the Jabodetabek service area
- **Profile**: account info, theme (System / Light / Dark) and log out
- Login session is remembered for up to 7 days (ends after 3 days without opening the app)

## Tech stack
| Area | Choice |
|---|---|
| Language / UI | Kotlin, XML layouts, Material Components 3, ViewBinding |
| Database | SQLite (`SQLiteOpenHelper`) — tables `Users`, `Vehicle`, `Rentals` |
| Network | Volley (vehicle JSON + images) |
| Map | MapLibre Android + OpenStreetMap tiles |
| Min / target SDK | 26 / 37 |
| Quality | ktlint, Android Lint, JUnit 4 unit tests |

## Requirements
- Android Studio **Quail 1 (2026.1.1)**
- Android SDK Platform **API 37**
- An emulator or device with internet access. To receive the OTP on an emulator, register with the emulator's own number (for example `15555215554`) and open the Messages app.

## Run
1. Open this folder in Android Studio and let Gradle sync.
2. Select the `app` run configuration and an emulator or device.
3. Press **Run**.

No API keys are needed.

Unit tests: `./gradlew testDebugUnitTest`

## Notes
- The store map uses **OpenStreetMap via MapLibre** instead of Google Maps, as allowed by the lab assistant. Map data © OpenStreetMap contributors.
- Some vehicle image URLs in the provided JSON are no longer available; the app shows a car/motorcycle placeholder instead.

## Credits
| Asset | Source | License |
|---|---|---|
| Vehicle data | [karflex.json](https://gist.githubusercontent.com/axelkrnwn/01c506ac60735f553af951e550634b59/raw/08489b2ff76e1356a6df38d09948716628024195/karflex.json) (provided with the project case) | — |
| Vehicle images | URLs inside the vehicle JSON (rights belong to their owners) | — |
| Font: Plus Jakarta Sans | [Google Fonts](https://fonts.google.com/specimen/Plus+Jakarta+Sans) | SIL Open Font License 1.1 (`licenses/`) |
| Icons: Material Symbols Rounded | [Google Fonts Icons](https://fonts.google.com/icons) | Apache License 2.0 |
| Map tiles | [OpenStreetMap](https://www.openstreetmap.org/copyright) | ODbL, © OpenStreetMap contributors |
| Map library | [MapLibre Native](https://github.com/maplibre/maplibre-native) | BSD 2-Clause |
| Logo | Made for this project | — |
