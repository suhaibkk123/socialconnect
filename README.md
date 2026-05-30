<<<<<<< HEAD
# SocialConnect

SocialConnect is a modern social media application built with Kotlin and Jetpack Compose, featuring real-time interactions powered by Firebase.

## 🚀 Features

### 1. User Authentication
*   **Secure Login & Registration**: Users can create accounts and sign in.
*   **Forgot Password**: Integrated email reset functionality.
*   **Persistent Login**: Users stay logged in across sessions.

### 2. Social Feed (Instagram Style)
*   **Interactive Posts**: View posts with high-quality images and captions.
*   **Engagement**: Like posts with heart animations and comment in real-time.
*   **Post Management**: Authors can create, edit, or delete their own posts.
*   **Pull-to-Refresh**: Easily refresh the feed for the latest content.

### 3. Real-Time Messaging
*   **Direct Chat**: Peer-to-peer text messaging between any registered users.
*   **Real-Time Delivery**: Messages appear instantly using Firestore listeners.
*   **Status Indicators**: See who is online/offline.
*   **Seen Ticks**: Visual confirmation when your messages are read.

### 4. User Profiles
*   **Customization**: Users can update their display name, bio, and location.
*   **Avatar Upload**: Change profile pictures with live previews (stored in Firebase Storage).
*   **Follow System**: Follow/Unfollow other users to see their updates.
*   **Statistics**: Track post counts, followers, and following lists.

### 5. Explore & Notifications
*   **User Search**: Find and connect with other people in the community.
*   **Alerts**: Get notified instantly when someone likes or comments on your post.

---

## 🛠️ Technical Stack
*   **UI**: Jetpack Compose (Modern Declarative UI).
*   **Architecture**: MVVM (Model-View-ViewModel).
*   **Database**: Firebase Firestore (Real-time data).
*   **Storage**: Firebase Storage (Image uploads).
*   **Image Loading**: Coil & Landscapist Glide.
*   **Local Cache**: Room Database.

---

## ⚙️ Setup Instructions

### 1. Firebase Configuration
Ensure the `google-services.json` file is placed in the `app/` directory.

### 2. Firestore Security Rules
Add the following rules in your Firebase Console to enable Chat and Posts:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /chats/{chatId}/messages/{messageId} {
      allow read, write: if request.auth != null;
    }
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 3. Storage Security Rules
Add these rules to allow profile picture and post image uploads:
```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### 4. Firestore Indexing
The chat feature sorts messages by time. The first time you use the chat, Firebase will generate a link in the Android Studio **Logcat**. Click that link to automatically create the required index for `createdAt`.

---

## 📦 How to Build
1. Open the project in **Android Studio Hedgehog** or newer.
2. Let the **Gradle Sync** complete.
3. Build the APK using `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
4. Run on an emulator or physical device.
=======
 SocialConnect

SocialConnect is a dynamic, full-stack social media web application designed to bring people together in a seamless and interactive digital space. Built with a focus on modern user experience and real-time connectivity, the app encapsulates the core functionalities of contemporary social platforms.


🚀 Key Features

Interactive Posting: Users can easily create, share, and update posts to express their thoughts, updates, or media with their network.
Real-Time Messaging: Features an integrated, responsive chat system that enables users to connect and communicate instantly via private direct messages.
Dynamic Engagement: Fosters community interaction by allowing users to like posts and engage in vibrant discussions through threaded comment sections.
User Profiles & Connections: Personalized user spaces where individuals can showcase their activity, manage their account details, and connect with other users on the platform.

 🛠️ Tech Stack & Goals

The goal of this project was to build a clean, scalable, and highly responsive social network from scratch, focusing on efficient database management and smooth state handling for real-time updates. It serves as a comprehensive demonstration of full-stack development principles, secure user authentication, and intuitive UI/UX design.
>>>>>>> 8a7c582e9c1e2e55e594130ecc7bea6c37d91034
