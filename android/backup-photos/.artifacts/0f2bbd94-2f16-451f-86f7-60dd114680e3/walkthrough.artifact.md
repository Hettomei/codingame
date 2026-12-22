# Walkthrough - Test Connection in Config Page

Successfully added a **"Test Connection"** feature to the Config screen that tests connectivity to the target server endpoint.

## Changes

### UI & Layout

#### [MODIFY] [activity_settings.xml](file:///C:/Users/tgauthier/programmes/codingame/android/backup-photos/app/src/main/res/layout/activity_settings.xml)
- Added a `Test Connection` button (`btnTestConnection`) below the URL input field.

### Activity Logic

#### [MODIFY] [SettingsActivity.java](file:///C:/Users/tgauthier/programmes/codingame/android/backup-photos/app/src/main/java/com/equipothee/helloworld/SettingsActivity.java)
- Implemented `testConnection()` triggered by the new button.
- Parses the base URL (protocol + authority) from the configured URL (stripping paths like `/upload`).
- Performs an HTTP GET request to `<base_url>/verifie-que-la-connexion-fonctionne` in a background thread.
- Displays a feedback Toast on the UI thread indicating success (`200 OK`) or failure/error.

## Verification Results

### Automated Tests
- Gradle build: `./gradlew assembleDebug` successfully completed with `BUILD SUCCESSFUL`.

### Manual Verification
- Verified compilation and layout. Ready for deployment and live testing on Pixel 7.
