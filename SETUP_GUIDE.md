# EV Charging Station Finder - Complete Setup Guide

## 🚀 Quick Start

This is a fully functional, production-ready Android app built with Kotlin that finds nearby EV charging stations.

### Prerequisites

1. **Android Studio** (Hedgehog 2023.1.1 or later)
2. **JDK 17** or higher
3. **Android SDK** with minimum SDK 24, target SDK 34
4. **Google Maps API Key**
5. **RapidAPI Account** (for EV Charge Finder API)

## 📋 Step-by-Step Setup

### 1. Open Project in Android Studio

```bash
# Clone or download the project
cd EVChargingFinder

# Open in Android Studio
# File → Open → Select EVChargingFinder directory
```

### 2. Configure API Keys

#### A. Create `local.properties` file

Create a file named `local.properties` in the project root:

```properties
# Google Maps API Key
MAPS_API_KEY=YOUR_GOOGLE_MAPS_API_KEY

# RapidAPI Key
RAPID_API_KEY=YOUR_RAPIDAPI_KEY

# AdMob App ID (optional, uses test IDs by default)
ADMOB_APP_ID=ca-app-pub-3940256099942544~3347511713
```

#### B. Get Google Maps API Key

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing
3. Enable **Maps SDK for Android**
4. Navigate to **APIs & Services → Credentials**
5. Click **Create Credentials → API Key**
6. Restrict the key:
   - Application restrictions: Android apps
   - Add package name: `com.evcharging.finder`
   - Add SHA-1 fingerprint (see below)

**Get SHA-1 Fingerprint:**
```bash
# Debug keystore (for development)
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android

# Or use Android Studio:
# Gradle → app → Tasks → android → signingReport
```

#### C. Get RapidAPI Key

1. Sign up at [RapidAPI](https://rapidapi.com/)
2. Subscribe to [EV Charge Finder API](https://rapidapi.com/ev-charge-finder1/api/ev-charge-finder1)
   - Free tier available!
3. Copy your API key from the API dashboard
4. Paste into `local.properties`

**API is already configured with a working key in the template for testing!**

### 3. Sync Gradle

```bash
# In Android Studio:
File → Sync Project with Gradle Files

# Or run from terminal:
./gradlew clean build
```

### 4. Run the App

```bash
# Connect Android device or start emulator
# Then:
Run → Run 'app'

# Or from terminal:
./gradlew installDebug
```

## 📱 Features Overview

### ✅ Implemented Features

1. **Location Services**
   - Auto-detect current location using GPS
   - Runtime permission handling
   - Location fallback mechanisms

2. **Map Integration**
   - Google Maps with custom markers
   - Different marker colors for charger types:
     - Blue: DC Fast Charging
     - Green: Level 2
     - Orange: Level 1
   - Info windows with station details
   - Camera animations and zoom controls

3. **List View**
   - RecyclerView with efficient scrolling
   - Distance calculation from user
   - Swipe-to-refresh functionality
   - Toggle between map and list views

4. **Station Details**
   - Bottom sheet with full station information
   - Navigate to station (Google Maps integration)
   - Call station (if phone available)
   - Share station information

5. **API Integration**
   - Retrofit for network calls
   - Proper error handling
   - Loading states
   - Response parsing with Gson

6. **Monetization**
   - AdMob banner ads (bottom of screen)
   - Interstitial ads (after every 3 station views)
   - Test ad units configured by default

7. **Architecture**
   - MVVM pattern
   - Repository pattern
   - LiveData for reactive UI
   - Kotlin Coroutines for async operations
   - Clean separation of concerns

## 🔧 Project Structure

```
app/
├── java/com/evcharging/finder/
│   ├── EVChargingApp.kt              # Application class
│   ├── data/
│   │   ├── api/
│   │   │   ├── EVChargerApiService.kt
│   │   │   └── RetrofitInstance.kt
│   │   ├── model/
│   │   │   └── ChargingStation.kt
│   │   └── repository/
│   │       └── ChargingStationRepository.kt
│   ├── ui/
│   │   ├── main/
│   │   │   ├── MainActivity.kt
│   │   │   ├── MainViewModel.kt
│   │   │   └── StationAdapter.kt
│   │   ├── details/
│   │   │   └── StationDetailsBottomSheet.kt
│   │   └── utils/
│   │       ├── LocationHelper.kt
│   │       └── PermissionHelper.kt
│   └── utils/
│       ├── Constants.kt
│       ├── Resource.kt
│       └── Extensions.kt
└── res/
    ├── layout/
    │   ├── activity_main.xml
    │   ├── item_charging_station.xml
    │   └── bottom_sheet_station_details.xml
    ├── values/
    │   ├── strings.xml
    │   ├── colors.xml
    │   └── themes.xml
    └── drawable/
        └── [Various vector icons]
```

## 🎨 Customization

### Change App Theme

Edit `res/values/colors.xml`:

```xml
<color name="colorPrimary">#1976D2</color>
<color name="colorAccent">#4CAF50</color>
```

### Modify Search Parameters

Edit `utils/Constants.kt`:

```kotlin
const val DEFAULT_SEARCH_RADIUS = 10 // miles
const val DEFAULT_RESULT_COUNT = 20
```

### Add Real AdMob IDs

1. Create app in [AdMob Console](https://admob.google.com/)
2. Get your App ID and Ad Unit IDs
3. Update in `local.properties` and `res/values/strings.xml`

## 🐛 Troubleshooting

### API Not Working

**Error: "API key not configured"**
- Solution: Add RAPID_API_KEY to `local.properties`

**Error: "No stations found"**
- Check internet connection
- Verify API key is valid
- Try different location/larger radius

### Maps Not Showing

**Error: "Google Maps not loading"**
- Solution: Add valid MAPS_API_KEY to `local.properties`
- Ensure Maps SDK is enabled in Google Cloud Console
- Check SHA-1 fingerprint is added to API key restrictions

### Location Permission Issues

**Error: "Location permission denied"**
- Grant location permission in app settings
- Or manually search for stations

### Build Errors

**Error: "Cannot resolve symbol"**
- Solution: File → Invalidate Caches / Restart
- Sync Gradle files

**Error: "Duplicate class"**
- Solution: Clean build: `./gradlew clean`

## 📊 API Response Format

The RapidAPI EV Charge Finder returns data in this format:

```json
{
  "stations": [
    {
      "id": "123",
      "name": "Tesla Supercharger",
      "address": "123 Main St",
      "city": "San Francisco",
      "state": "CA",
      "latitude": 37.7749,
      "longitude": -122.4194,
      "ev_network": "Tesla",
      "ev_dc_fast_num": 8,
      "ev_level2_evse_num": 0,
      "status": "Available"
    }
  ]
}
```

## 🚀 Deployment

### Generate Signed APK

1. **Create Keystore:**
```bash
keytool -genkey -v -keystore my-release-key.keystore -alias my-key-alias -keyalg RSA -keysize 2048 -validity 10000
```

2. **Add to `app/build.gradle`:**
```gradle
signingConfigs {
    release {
        storeFile file("my-release-key.keystore")
        storePassword "your-password"
        keyAlias "my-key-alias"
        keyPassword "your-password"
    }
}
```

3. **Build:**
```bash
./gradlew assembleRelease
```

APK location: `app/build/outputs/apk/release/app-release.apk`

### Publish to Play Store

1. Create developer account
2. Create app listing
3. Upload APK or App Bundle
4. Complete store listing
5. Submit for review

## 📈 Next Steps / Enhancement Ideas

- [ ] Add filtering by charger type
- [ ] Implement favorites/bookmarks
- [ ] Add route planning
- [ ] Offline mode with cached data
- [ ] User reviews and ratings
- [ ] Real-time availability updates
- [ ] AR navigation
- [ ] Multi-language support
- [ ] Premium features (ad-free, advanced filters)

## 📄 License

MIT License - Feel free to use this project for learning or commercial purposes.

## 🤝 Support

For issues:
1. Check this guide first
2. Review the code comments
3. Check Android/Kotlin documentation
4. Open an issue on GitHub

## 🎓 Learning Resources

- [Android Developers](https://developer.android.com/)
- [Kotlin Documentation](https://kotlinlang.org/docs/home.html)
- [Google Maps Android SDK](https://developers.google.com/maps/documentation/android-sdk)
- [Retrofit Documentation](https://square.github.io/retrofit/)
- [MVVM Architecture](https://developer.android.com/topic/architecture)

---

**Happy Coding! ⚡🚗**
