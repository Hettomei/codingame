# Implementation Plan - File Selection List & States (Compact Mode) with Detail View

Display the list of selected files on the main page under the top buttons using a compact `RecyclerView`, tracking file states (`selected` [blue], `currently sending` [cyan], `sent` [green], `problem` [orange]), opening a detailed info dialog when a file is tapped, omitting toasts on individual problems, and showing an "Everything is sent" toast upon completion.

## User Review Required

> [!IMPORTANT]
> - A `RecyclerView` will be added directly on the main screen (`activity_main.xml`) under the buttons to display selected files in compact mode.
> - A file status / state tracker (`SendFileInfo`) will manage file states:
>   - **Selected** (Blue `#2196F3`)
>   - **Currently Sending** (Cyan `#00BCD4`)
>   - **Sent** (Green `#4CAF50`)
>   - **Problem / KO** (Orange `#FF9800`)
> - Tapping any file in the list will open a detail dialog showing mimetype, name, date, size, uri, and send status/date.
> - **Toasts update**: No more Toast on individual problem/error; instead, show a Toast `"Everything is sent"` when the batch send completes.

## Open Questions

- None. The design directly implements all user specifications.

## Proposed Changes

### File Selection & State Management Feature

#### [MODIFY] [SendFileInfo.java](file:///C:/Users/tgauthier/programmes/codingame/android/backup-photos/app/src/main/java/com/equipothee/helloworld/SendFileInfo.java)
- Update states to include: `SELECTED`, `SENDING`, `SENT`, `PROBLEM`.
- Add fields for file metadata, timestamp, send status, and send time.

#### [MODIFY] [SendFileAdapter.java](file:///C:/Users/tgauthier/programmes/codingame/android/backup-photos/app/src/main/java/com/equipothee/helloworld/SendFileAdapter.java)
- Update color mapping for states:
  - `SELECTED` -> Blue (`#2196F3`)
  - `SENDING` -> Cyan (`#00BCD4`)
  - `SENT` -> Green (`#4CAF50`)
  - `PROBLEM` -> Orange (`#FF9800`)

#### [MODIFY] [activity_main.xml](file:///C:/Users/tgauthier/programmes/codingame/android/backup-photos/app/src/main/res/layout/activity_main.xml)
- Add file count / status header (`tvFileCount`) and `RecyclerView` (`recyclerViewFiles`) under the action buttons.

#### [MODIFY] [MainActivity.java](file:///C:/Users/tgauthier/programmes/codingame/android/backup-photos/app/src/main/java/com/equipothee/helloworld/MainActivity.java)
- Maintain list/adapter of selected files (`SendFileInfo`).
- Update file states dynamically during background send (`SENDING` -> `SENT` or `PROBLEM`).
- Implement file tap listener to show the detail dialog (mimetype, name, date, size, uri, date sent).
- Remove Toast on individual problems, and trigger a Toast `"Everything is sent"` when batch send finishes.
- Handle "0 files" state clearly when no files are selected.

## Verification Plan

### Automated Tests
- Build test: Run `./gradlew assembleDebug` to verify compilation.

### Manual Verification
- Deploy to Pixel 7.
- Select files (Manual or Auto). Verify files appear in compact mode in blue ("selected").
- Trigger "Send". Verify files update color to cyan ("currently sending") and then green ("sent") or orange ("problem").
- Verify no Toast pops up on error, and "Everything is sent" Toast appears when sending finishes.
- Tap on a file to verify the detail dialog pops up with correct metadata (mimetype, name, date, size, uri, date sent).
