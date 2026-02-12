# 🚀 EV Charging Finder - Quick Start

## Fastest Way to Run (5 Minutes!)

### 1. Copy API Keys
Create `local.properties` in project root:

```properties
MAPS_API_KEY=YOUR_GOOGLE_MAPS_KEY
RAPID_API_KEY=2c482e59eemsh84b3ee988562f35p1da2bfjsn9d541cf8e4f8
```

**Note:** The RapidAPI key above is pre-configured for testing!

### 2. Open in Android Studio
```
File → Open → Select EVChargingFinder folder
```

### 3. Sync & Run
```
File → Sync Project with Gradle Files
Run → Run 'app'
```

## Get Google Maps Key (2 Minutes)

1. Go to: https://console.cloud.google.com/
2. Enable "Maps SDK for Android"
3. Create API Key → Copy it
4. Paste into `local.properties`

## Test Without Google Maps

The app works without Maps (list view only):
- Just use the pre-configured RapidAPI key
- Toggle to list view using the FAB button

## Default Behavior

- **Auto-location detection** (requires GPS permission)
- **Search radius:** 10 miles
- **Results:** 20 stations
- **Test ads** pre-configured

## Key Files

| File | Purpose |
|------|---------|
| `MainActivity.kt` | Main screen logic |
| `MainViewModel.kt` | Business logic & state |
| `ChargingStation.kt` | Data model |
| `RetrofitInstance.kt` | API configuration |
| `activity_main.xml` | UI layout |

## Common Issues

**Maps not showing?**
→ Add valid MAPS_API_KEY to local.properties

**No stations found?**
→ Check internet connection, try larger radius

**Permission denied?**
→ Grant location permission or use manual search

## Features

✅ Auto GPS location
✅ Google Maps with markers
✅ List view with distance
✅ Station details bottom sheet
✅ Navigate to station
✅ AdMob integration
✅ Dark mode support

---

**Need help?** Check `SETUP_GUIDE.md` for detailed instructions!
