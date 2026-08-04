# Safe Relief 

Safe Relief is a native Android app that helps people in flood/disaster-affected areas of Bangladesh find the safest route to a shelter or hospital, avoid marked danger zones, and send an emergency SOS or supply request via SMS — all without needing an internet connection.

## Features

- **District selection** — choose a district to load its local relief map (currently only *Bagerhat* is active; other districts are placeholders for future expansion).
- **Interactive relief map** — a custom-drawn graph of towns/unions, shelters, and a hospital, connected by roads with real distances.
- **Safest-path routing** — mark your current location and a destination, and the app computes the shortest route using Dijkstra's algorithm while automatically routing around any marked danger zones.
- **Danger zone marking** — flag flooded or unsafe areas on the map; the routing engine will avoid them (unless they are the start or destination).
- **Nearest shelter lookup** — automatically finds and displays the closest shelter and the distance to it from your location.
- **Emergency SOS via SMS** — send a pre-filled emergency message (with your location and nearest shelter) directly by SMS, no internet or data plan required.
- **Supply requests** — select from a checklist of needed items (food, water, medicine, blankets, etc.) and send a supply request by SMS.
- **Volunteer connection requests** — send an SMS asking for volunteer assistance near your location.

## How it works

1. **Home screen** → tap the button to go to district selection.
2. **District selection** → pick a district (Bagerhat is the working demo district) to open its map.
3. **Map screen**:
   - Mark your current location.
   - Set a destination (e.g., a shelter or hospital).
   - Optionally mark danger zones to avoid.
   - Tap **Find Safe Path** to calculate the safest route and see the nearest shelter and total distance.
   - Tap **Need Help?** to send an SOS, request supplies, or contact volunteers via SMS.
4. **SMS screen** → review/edit the auto-generated message, enter a recipient number, and send.

The route-finding engine (`GraphView`) models the district as a weighted graph of nodes (towns, shelters, hospital) and edges (roads with distances), and runs Dijkstra's shortest-path algorithm to find the safest route while skipping any nodes marked as danger zones.

## Tech stack

- **Language:** Java
- **Platform:** Android (native, no external map/SDK dependencies)
- **Min SDK:** 23 (Android 6.0)
- **Target/Compile SDK:** 36
- **Build system:** Gradle (AGP 8.13.1)
- **Key libraries:** AndroidX AppCompat, Material Components, ConstraintLayout

## Project structure

```
Safe-Relief/
├── app/
│   ├── src/main/java/com/example/saferelief/
│   │   ├── MainActivity.java              # Home screen
│   │   ├── DistrictSelectionActivity.java # District picker
│   │   ├── MapActivity.java               # Map screen, routing UI, SOS/supply dialogs
│   │   ├── GraphView.java                 # Custom View: graph model, drawing, Dijkstra routing
│   │   └── SMSMessageActivity.java        # Compose & send SMS (SOS / supply / volunteer)
│   ├── src/main/res/                      # Layouts, strings, icons, themes
│   └── src/main/AndroidManifest.xml
├── gradle/                                # Gradle wrapper & version catalog
├── build.gradle
└── settings.gradle
```

## Permissions

- `SEND_SMS` — required to send SOS, supply request, and volunteer messages.
- `android.hardware.telephony` (optional) — the app still runs on devices without telephony hardware; SMS-dependent features simply won't work.

## Getting started

### Prerequisites

- Android Studio (recent version) or the command-line Gradle wrapper
- JDK 11
- An Android device or emulator running API 23+

### Build & run

```bash
git clone https://github.com/anikazaman370-glitch/Safe-Relief.git
cd Safe-Relief
./gradlew assembleDebug
```

Or open the project in Android Studio and run it on an emulator/device.

> Note: SMS sending requires a real device (or an emulator configured for SMS) with an active SIM/SMS capability, and the user must grant the SMS permission when prompted.

## Current limitations

- Only the Bagerhat district map is implemented; other districts are not yet available.
- SMS sending depends on the device having SMS capability and balance — there is no internet-based fallback (by design, for offline-friendly use in disaster scenarios).
- Map data (locations, shelters, distances) is hard-coded for demonstration purposes rather than pulled from a live data source.

## Contributing

Contributions are welcome. Feel free to open an issue or submit a pull request with improvements — additional districts, live data integration, UI enhancements, or bug fixes.

