<<<<<<< HEAD
# EVChargingfinder
=======
# EV Charging Station Finder - Android App

A production-ready Android application built with Kotlin that helps users find nearby EV charging stations using the RapidAPI EV Charge Finder API.

## Features

- 🗺️ **Google Maps Integration** - View charging stations on an interactive map
- 📍 **Auto Location Detection** - Automatically detect user's current location
- 🔍 **Manual Search** - Search for charging stations in any location
- 📱 **List & Map Views** - Toggle between map and list views
- ℹ️ **Detailed Information** - View station name, address, distance, charger types, and availability
- 🧭 **Navigation** - Direct navigation to stations via Google Maps
- 🌙 **Dark Mode Support** - Full dark mode implementation
- 💰 **AdMob Ready** - Integrated banner and interstitial ads
- 🔐 **Premium Ready** - Architecture ready for premium features

## Architecture

- **Pattern**: MVVM (Model-View-ViewModel)
- **Language**: Kotlin
- **UI**: XML + Material Design Components
- **Dependency Injection**: Manual DI (can be upgraded to Hilt)
- **Networking**: Retrofit + OkHttp
- **Async**: Coroutines + Flow/LiveData
- **Location**: Google Play Services - FusedLocationProviderClient

## Project Structure

```
app/
├── data/
│   ├── api/
│   │   ├── EVChargerApiService.kt
│   │   └── RetrofitInstance.kt
│   ├── model/
│   │   ├── ChargingStation.kt
│   │   └── ApiResponse.kt
│   └── repository/
│       └── ChargingStationRepository.kt
├── domain/
│   └── usecase/
│       └── GetChargingStationsUseCase.kt
├── ui/
│   ├── main/
│   │   ├── MainActivity.kt
│   │   ├── MainViewModel.kt
│   │   └── StationAdapter.kt
│   ├── details/
│   │   └── StationDetailsBottomSheet.kt
│   └── utils/
│       ├── LocationHelper.kt
│       └── PermissionHelper.kt
└── utils/
    ├── Constants.kt
    ├── Resource.kt
    └── Extensions.kt
```

## Setup Instructions

### 1. Prerequisites
- Android Studio Hedgehog or later
- Android SDK 24+ (Minimum)
- Target SDK 34
- Google Maps API Key
- RapidAPI Key for EV Charge Finder

### 2. API Keys Setup

#### Google Maps API Key
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing
3. Enable **Maps SDK for Android**
4. Create credentials → API Key
5. Restrict the key to Android apps
6. Add your package name and SHA-1 certificate fingerprint

#### RapidAPI Key
1. Sign up at [RapidAPI](https://rapidapi.com/)
2. Subscribe to [EV Charge Finder API](https://rapidapi.com/ev-charge-finder1/api/ev-charge-finder1)
3. Copy your API key

#### AdMob App ID (Optional)
1. Create an account at [AdMob](https://admob.google.com/)
2. Create a new app
3. Get your App ID

### 3. Configuration

#### Add API Keys to local.properties
```properties
MAPS_API_KEY=your_google_maps_api_key_here
RAPID_API_KEY=your_rapidapi_key_here
ADMOB_APP_ID=ca-app-pub-3940256099942544~3347511713
```

### 4. Build & Run
```bash
# Clone the repository
git clone <repository-url>
cd EVChargingFinder

# Open in Android Studio
# File → Open → Select project directory

# Sync Gradle
# Build → Make Project

# Run on device/emulator
# Run → Run 'app'
```

## Permissions Required

- `ACCESS_FINE_LOCATION` - For precise user location
- `ACCESS_COARSE_LOCATION` - For approximate location
- `INTERNET` - For API calls and map loading

## Dependencies

```gradle
// Kotlin
implementation "org.jetbrains.kotlin:kotlin-stdlib:1.9.20"

// AndroidX
implementation "androidx.core:core-ktx:1.12.0"
implementation "androidx.appcompat:appcompat:1.6.1"
implementation "androidx.constraintlayout:constraintlayout:2.1.4"

// Material Design
implementation "com.google.android.material:material:1.11.0"

// Lifecycle & ViewModel
implementation "androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0"
implementation "androidx.lifecycle:lifecycle-livedata-ktx:2.7.0"

// Coroutines
implementation "org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3"

// Retrofit
implementation "com.squareup.retrofit2:retrofit:2.9.0"
implementation "com.squareup.retrofit2:converter-gson:2.9.0"
implementation "com.squareup.okhttp3:logging-interceptor:4.12.0"

// Google Maps
implementation "com.google.android.gms:play-services-maps:18.2.0"
implementation "com.google.android.gms:play-services-location:21.1.0"

// AdMob
implementation "com.google.android.gms:play-services-ads:22.6.0"
```

## API Usage

### Endpoint
```
GET https://ev-charge-finder1.p.rapidapi.com/search-by-location
```

### Query Parameters
- `latitude` - Latitude coordinate
- `longitude` - Longitude coordinate  
- `radius` - Search radius in miles (default: 10)
- `count` - Number of results (default: 10, max: 50)

### Headers
- `x-rapidapi-host: ev-charge-finder1.p.rapidapi.com`
- `x-rapidapi-key: YOUR_API_KEY`

## Features Implementation

### 1. Location Detection
- Uses FusedLocationProviderClient for accurate location
- Runtime permission handling
- Fallback to manual search if permission denied

### 2. Map Integration
- Google Maps with custom markers
- Marker clustering for better UX
- Info window with station details
- Click listener for bottom sheet

### 3. List View
- RecyclerView with efficient ViewHolder pattern
- DiffUtil for smooth updates
- Distance calculation from user location
- Click listener for navigation

### 4. Bottom Sheet Details
- Material Design bottom sheet
- Full station information
- Navigate button with Maps intent
- Share functionality

### 5. Error Handling
- Network error handling
- Location permission denied
- GPS disabled
- No results found
- API rate limiting

## Monetization

### AdMob Integration
- **Banner Ads**: Bottom of main screen
- **Interstitial Ads**: After every 3 station detail views
- **Test Ads**: Enabled by default (use test IDs)

### Premium Features (Future)
- Ad-free experience
- Offline station data
- Favorite stations
- Route planning
- Real-time availability

## Testing

### Unit Tests
```bash
./gradlew test
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## ProGuard Rules

Already configured for:
- Retrofit
- Gson
- Google Play Services
- AdMob

## Known Limitations

- Requires active internet connection
- RapidAPI rate limits apply (check your plan)
- Location accuracy depends on device GPS
- Station data freshness depends on API updates

## Future Enhancements

- [ ] Filter by charger type (CCS, CHAdeMO, Type 2)
- [ ] Filter by availability
- [ ] Favorites/Bookmarks
- [ ] Route planning
- [ ] User reviews and ratings
- [ ] Offline mode with cached data
- [ ] Push notifications for station availability
- [ ] AR navigation
- [ ] Multi-language support

## Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open Pull Request

## License

This project is licensed under the MIT License.

## Support

For issues and questions:
- Open an issue on GitHub
- Email: support@evchargingfinder.com

## Acknowledgments

- RapidAPI for EV Charge Finder API
- Google Maps Platform
- Material Design Components
- Android Developer Community

---
Built with ❤️ using Kotlin & Android
>>>>>>> 5d2ff0b (Initial working Android build - EV Charging Finder)
# EVChargingfinderNew
