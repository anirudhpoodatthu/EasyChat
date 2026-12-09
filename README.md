# EasyChat & Admin Console Clone

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat&logo=android&logoColor=white)](https://developer.android.com)
[![Java](https://img.shields.io/badge/Language-Java-ED8B00?style=flat&logo=openjdk&logoColor=white)](https://www.openjdk.org)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-FFCA28?style=flat&logo=firebase&logoColor=black)](https://firebase.google.com)
[![Material Design 3](https://img.shields.io/badge/UI-Material%203-757575?style=flat&logo=materialdesign&logoColor=white)](https://m3.material.io)

**EasyChat Admin Clone** is a feature-rich, secure real-time messaging Android application equipped with a powerful **Administrator Console** for platform moderation, user management, and content safety.

---

## 🌟 Key Features

### 1. Authentication & Onboarding Flow
- **Email & Phone Authentication**: Secure user sign-in and registration workflows.
- **Password Creation & Verification**: Multi-step account creation wizard with password strength and confirmation checks.
- **Profile Setup**: Customizable user profiles with full name, unique username, and avatar placeholders.

### 2. Messaging & Communication
- **Individual Chats**: Direct peer-to-peer real-time messaging.
- **Group Chats**: Create groups, select members from user directories, and collaborate in group conversations.
- **Media Sharing**: Send text messages and share images seamlessly.
- **Message Search**: Instantly search through chat message histories.
- **User Presence**: Real-time status tracking via `PresenceManager`.

### 3. User Discovery
- **Find People**: Search directory of registered users by name or username to initiate new conversations.

### 4. 🛡️ Administrator Console
A dedicated management and moderation suite (`AdminActivity`) empowering administrators to maintain community safety:
- **User Directory Management**: View all active platform users.
- **Reported Users Review**: Inspect accounts flagged for inappropriate behavior.
- **Content Moderation**: Review chat message streams and delete inappropriate or abusive content.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Java
- **UI Toolkit**: XML Layouts (`ConstraintLayout`, `LinearLayout`, `ScrollView`), Material Components (`MaterialButton`, `RecyclerView`)
- **Backend & Services**: Firebase (Authentication, Firestore/Realtime Database, Cloud Messaging via `EasyChatMessagingService`)
- **Architecture**: Modular Activity-based navigation with reusable adapters (`UserAdapter`, `MessageAdapter`, `ConversationAdapter`, `GroupMemberAdapter`).

---

## 📁 Project Structure

```text
app/src/main/
├── java/com/anirudh/myapplication/
│   ├── AdminActivity.java            # Administrator moderation console
│   ├── ChatActivity.java             # One-on-one chat interface
│   ├── ChatMessage.java              # Message data model
│   ├── ConversationAdapter.java      # Adapter for active chats
│   ├── CreateGroupActivity.java      # Group creation flow
│   ├── CreatePasswordActivity.java   # Password setup step
│   ├── CreateProfileActivity.java    # Profile setup step
│   ├── EasyChatApplication.java      # Application context init
│   ├── EasyChatMessagingService.java # Firebase Cloud Messaging handler
│   ├── EditProfileActivity.java      # User profile modification & logout
│   ├── FindUsersActivity.java        # User search directory
│   ├── GroupMemberAdapter.java       # Group member selector adapter
│   ├── LoginActivity.java            # Email login screen
│   ├── LoginPhoneNumberActivity.java # Phone/Email login entry
│   ├── MainActivity.java             # Main dashboard (Chats & Groups tabs)
│   ├── MessageAdapter.java           # Chat message bubble adapter
│   ├── PresenceManager.java          # User online/offline presence tracker
│   ├── SelectGroupMembersActivity.java# Member selection for groups
│   ├── SplashActivity.java           # App launch splash screen
│   ├── UserAdapter.java              # User list adapter
│   └── WelcomeActivity.java          # Welcome / Landing screen
└── res/
    ├── layout/                       # XML layouts for all activities & list items
    ├── values/                       # Colors, strings, themes (Material 3 styling)
    └── drawable/                     # Custom backgrounds, icons, and shapes
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio** (Hedgehog or newer recommended)
- **Android SDK** (API level 24 or higher; target SDK 34+)
- **Gradle** 8.x+

### Installation & Setup
1. **Clone the repository**:
   ```bash
   git clone https://github.com/your-username/easychat-admin-clone.git
   ```
2. **Open in Android Studio**:
   - Open Android Studio and select **Open an Existing Project**.
   - Navigate to the project root directory (`MyApplication4`).
3. **Configure Firebase**:
   - Add your `google-services.json` file into the `app/` directory.
4. **Build and Run**:
   - Sync project with Gradle files (`File > Sync Project with Gradle Files`).
   - Connect an Android device or start an Emulator and click **Run** (`Shift + F10`).

---

## 📱 User Flows

1. **Splash & Welcome**: App opens with `SplashActivity`, transitioning to `WelcomeActivity` for new users to sign up or log in.
2. **Main Dashboard**: Once authenticated, `MainActivity` displays active conversations (`Chats` tab) and group chats (`Groups` tab).
3. **Starting a Chat**: Tap **＋ New Chat** (`FindUsersActivity`) to search for users, or **＋ Create Group** to form a group chat.
4. **Admin Moderation**: Authorized admin accounts can access the **Administrator Console** to monitor reports and moderate messages.

---

## 📄 License

This project is developed for educational and administrative demonstration purposes.
