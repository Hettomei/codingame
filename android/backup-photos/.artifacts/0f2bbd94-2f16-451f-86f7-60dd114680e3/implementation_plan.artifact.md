# Implementation Plan - Test Connection in Config Page

Add a "Test Connection" button to the Config (`SettingsActivity`) screen that parses the base URL from the URL input, performs an asynchronous HTTP GET request to `[base_url]/verifie-que-la-connexion-fonctionne`, and displays success (200 OK) or failure via a Toast message.

## User Review Required

> [!IMPORTANT]
> - A new **"Test Connection"** button will be added to `activity_settings.xml` (below the URL field or above Save & Back).
> - `SettingsActivity.java` will handle the test click:
>   - Extracts protocol and authority (host & port) from the current `urlField` content (e.g., `http://192.168.1.21:8000/upload` -> `http://192.168.1.21:8000`).
>   - Appends `/verifie-que-la-connexion-fonctionne`.
>   - Executes an HTTP GET request in a background thread with a 5-second timeout.
>   - Displays a Toast indicating whether connection was successful (HTTP 200) or failed.

## Open Questions

- None. The specification is clear.

## Proposed Changes

### Config / Settings Test Connection Feature

#### [MODIFY] [activity_settings.xml](file:///C:/Users/tgauthier/programmes/codingame/android/backup-photos/app/src/main/res/layout/activity_settings.xml)
- Add a `Button` with id `@+id/btnTestConnection` and text `"Test Connection"`.

#### [MODIFY] [SettingsActivity.java](file:///C:/Users/tgauthier/programmes/codingame/android/backup-photos/app/src/main/java/com/equipothee/helloworld/SettingsActivity.java)
- Implement click listener for `btnTestConnection`.
- Run background network task to perform HTTP GET to `<base_url>/verifie-que-la-connexion-fonctionne`.
- Check for HTTP 200 response code and display feedback on the UI thread via Toast.

## Verification Plan

### Automated Tests
- Build test: Run `./gradlew assembleDebug` to verify compilation.

### Manual Verification
- Deploy to Pixel 7.
- Open Config screen.
- Tap "Test Connection" and verify feedback Toast.
