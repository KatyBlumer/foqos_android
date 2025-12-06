# Foqos for Android

This is an Android port of the Foqos iOS app - a focus and digital wellbeing application that helps users block distracting apps using physical triggers (NFC tags and QR codes).

## Features Implemented

### Core Functionality
- ✅ **App Blocking**: Uses AccessibilityService to block apps during focus sessions
- ✅ **Multiple Profiles**: Create and manage different blocking profiles (Work, Study, etc.)
- ✅ **5 Blocking Strategies**:
  - Manual: Start/stop from the app
  - NFC: Start and stop by scanning the same NFC tag
  - QR Code: Start and stop by scanning the same QR code
  - NFC + Manual: Start manually, stop with NFC tag
  - QR + Manual: Start manually, stop with QR code

### Data & Session Management
- ✅ **Session Tracking**: Track all focus sessions with start/end times
- ✅ **Break Support**: Pause sessions temporarily
- ✅ **Room Database**: Local persistence using Room (equivalent to SwiftData)
- ✅ **Statistics**: View session duration and focus time

### UI
- ✅ **Modern Jetpack Compose UI**: Native Android Material Design 3
- ✅ **Home Screen**: View all profiles and active sessions
- ✅ **Profile Management**: Create, edit, and delete profiles
- ✅ **Settings**: Manage permissions and app settings
- ✅ **QR Scanner**: Built-in QR code scanner using ML Kit
- ✅ **Foreground Service**: Ongoing notification during active sessions

### Advanced Features
- ✅ **NFC Support**: Read and write NFC tags with profile deep links
- ✅ **QR Code Generation**: Generate QR codes for profiles (using ZXing)
- ✅ **Deep Links**: Support for foqos://profile/{id} URLs
- ✅ **App Selection**: Choose which apps to block from installed apps

## Building and Installing

### Prerequisites
- Android Studio (Arctic Fox or later)
- Android SDK API 26+ (Android 8.0 Oreo or later)
- Physical Android device for testing (emulator won't have NFC)

### Build Instructions

1. Open the project in Android Studio
2. Sync Gradle files
3. Build the project: `Build > Make Project`
4. Run on device: `Run > Run 'app'`

Or using command line:
```bash
./gradlew assembleDebug
```

The APK will be in `app/build/outputs/apk/debug/app-debug.apk`

## Setting Up the App

### Required Permissions

After installing, you need to grant these permissions:

1. **Accessibility Service** (REQUIRED for app blocking):
   - Go to Settings > Accessibility
   - Find "Foqos" in the list
   - Enable the service
   - Note: This is the core feature - without it, apps won't be blocked

2. **Camera** (for QR code scanning):
   - Granted at runtime when you try to scan a QR code

3. **NFC** (if using NFC tags):
   - Enable NFC in phone settings
   - Most Android phones support NFC by default

### How to Use

1. **Create a Profile**:
   - Tap the + button on the home screen
   - Enter a profile name (e.g., "Work Focus")
   - Select a blocking strategy
   - Choose apps to block
   - Tap "Save"

2. **Start a Focus Session**:
   - Tap the play button on a profile
   - For NFC/QR strategies, scan the tag/code
   - Apps will be blocked immediately

3. **Stop a Session**:
   - Tap the stop button in the active session card
   - For NFC/QR strategies, scan the same tag/code

4. **Write NFC Tags** (Advanced):
   - Coming soon - currently you can read tags with profile deep links

## Architecture Overview

### Key Differences from iOS Version

| Feature | iOS | Android |
|---------|-----|---------|
| **App Blocking** | Family Controls framework | AccessibilityService |
| **Data Persistence** | SwiftData | Room Database |
| **UI Framework** | SwiftUI | Jetpack Compose |
| **NFC** | Core NFC | Android NFC APIs |
| **QR Scanning** | CodeScanner library | ML Kit + CameraX |
| **Background Tasks** | DeviceActivity | WorkManager (not yet implemented) |
| **Live Activities** | ActivityKit | Foreground Service with notification |
| **Widgets** | WidgetKit | Not yet implemented |

### Technical Stack

- **Language**: Kotlin
- **UI**: Jetpack Compose + Material Design 3
- **Database**: Room (SQLite wrapper)
- **Async**: Kotlin Coroutines + Flow
- **DI**: Manual (could add Hilt later)
- **Camera**: CameraX
- **Barcode Scanning**: ML Kit
- **QR Generation**: ZXing
- **Navigation**: Jetpack Navigation Compose

## Known Limitations

Since this is for personal use, some features are simplified:

1. **App Blocking Method**: AccessibilityService is less robust than iOS Family Controls
   - Apps can potentially be force-stopped to bypass blocking
   - System apps and launcher can't be blocked
   - User can disable the accessibility service

2. **No Scheduling**: Automatic profile activation at specific times not yet implemented

3. **No Widgets**: Home screen widgets not yet implemented

4. **No Statistics Screen**: Detailed insights and habit tracking not yet implemented

5. **Limited NFC Writing**: NFC tag writing functionality is basic

## Future Enhancements (Optional)

If you want to improve the app later:

- Add WorkManager for scheduling
- Implement widgets
- Add more detailed statistics and insights
- Improve app blocking (maybe root access for stronger blocking)
- Add export/import of profiles
- Add cloud backup
- Add motivational quotes/messages
- Add Pomodoro timer integration

## Troubleshooting

### Apps aren't being blocked
1. Make sure Accessibility Service is enabled in Settings
2. The service might have been killed - restart the app
3. Check that apps are properly selected in the profile

### NFC not working
1. Enable NFC in phone settings
2. Make sure phone supports NFC
3. Try holding the tag closer to the NFC antenna (usually on the back)

### QR Scanner not working
1. Grant camera permission
2. Ensure good lighting
3. QR code must be in foqos://profile/{id} format

## Security & Privacy

- All data is stored locally on device
- No internet connection required (except for potential future features)
- No analytics or tracking
- Open source - you can verify the code

## Contributing

This is a personal project, but feel free to fork and modify as needed!

## License

See LICENSE file in the root directory.
