EASYCHAT ADMIN CLONE - CHANGE NOTES

This is a separate working copy. The uploaded ZIP was not modified.

CHANGES INCLUDED
- Added Administrator Console screen.
- Admin can list Firestore user profiles, block/unblock profiles, review reports, and delete messages from direct chats and groups.
- Added Report user action in one-to-one chat. Reports are written to the Firestore `reports` collection.
- Admin button is shown only when `users/{currentUid}.role` is `admin`.
- Added an account-status check in MainActivity for `blocked == true` or `adminRemoved == true`.
- Reworked home screen to use separate Chats and Groups tabs; only the selected list is displayed.
- Kept the blue theme.
- Updated message rows so sent messages align right and received messages align left instead of alternating like steps.
- Set targetSdk to 35 in this copy to avoid Android 15/16 target-36 edge-to-edge layout behavior causing status/navigation bar overlap. Added system-window fitting to home, chat, and admin layouts.
- Push-notification code was not intentionally changed.

REQUIRED FIRESTORE SETUP
1. In Firebase Console > Firestore Database > users > the document for the administrator account, add a string field: role = "admin".
2. Do not let ordinary users write their own `role` field. Enforce admin permissions in Firestore Security Rules. The role check in the Android UI is not a substitute for server-side rules.
3. Ensure rules permit authorized admins to read user profiles, read/delete chat and group messages, and manage the `reports` collection. Existing project rules were not included in the ZIP, so they were not overwritten.

IMPORTANT LIMITATIONS
- The “Disable account” action marks a user profile as blocked/adminRemoved. A normal Android client cannot securely delete a Firebase Authentication user account; actual Auth account deletion requires a trusted Firebase Admin SDK environment.
- Admin operations may be rejected by your current Firestore rules until the rules are updated securely.
- The project retains applicationId `com.anirudh.myapplication` so it continues to match the included google-services.json. It is a separate folder, but installing it will replace an installed app with the same application ID. To install side-by-side as a truly separate Android app, register a second Android app in Firebase with a new package/application ID and download its matching google-services.json before changing the applicationId.
- A Gradle build could not be completed in this environment because the Gradle distribution could not be downloaded (network/DNS unavailable). XML files were parsed and Java layout IDs were checked, but please open the clone in Android Studio and run Build > Make Project to complete the actual Android/Gradle validation.
