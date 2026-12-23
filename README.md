# FAST — Faculty Appointment System

FAST is an Android app that lets **students book meetings with lecturers** and **chat with them in the app**. Lecturers post open time slots and approve or reject requests. Students book an open slot or ask for a different time. Both can message each other in real time.

> Built as a university assignment in the **third year (Semester 1, 2023/2024)** of my degree.

---

## Table of contents

- [Features](#features)
- [How it works](#how-it-works)
  - [Roles](#roles)
  - [Appointment lifecycle](#appointment-lifecycle)
  - [Screen flow](#screen-flow)
- [Tech stack](#tech-stack)
- [Firestore data model](#firestore-data-model)
- [Project structure](#project-structure)
- [Getting started](#getting-started)
- [Known limitations](#known-limitations)
- [Possible improvements](#possible-improvements)

---

## Features

### Common (students and lecturers)
- **Sign up / sign in** with email, password and a profile picture.
- **Automatic role detection** from the email domain:
  - `@siswa.ukm.edu.my` → **student**
  - `@ukm.edu.my` → **lecturer**
  - any other domain → student (default)
- **Stay signed in**: the session is kept locally, so the app opens straight to the right menu.
- **Profile**: view and edit your name, email and profile picture.
- **Real-time chat**:
  - Recent conversations list showing the last message.
  - Start a new chat with any registered user.
  - Messages update live through Firestore snapshot listeners.
- **Push notification token** (Firebase Cloud Messaging) is saved on sign-in and removed on sign-out.

### Student
| Menu item | What it does |
|---|---|
| **Booking** | Browse all open lecturer slots and book one with a confirmation dialog. |
| **Request** | Pick a lecturer and your own date/time to request a meeting outside the posted slots. |
| **Upcoming** | See your confirmed appointments. |
| **Status** | Track your requests: **Pending** (yellow) or **Rejected** (red). |

### Lecturer
| Menu item | What it does |
|---|---|
| **Schedule Slot** | Post a new open time slot (date and time picker). |
| **Request List** | See students' custom requests and **Accept** or **Reject** them. |
| **Upcoming** | See your confirmed appointments with students. |
| **Manage Slots** | See your open and booked slots. Long-press one to **reschedule** it. |

---

## How it works

### Roles
On sign-up the role is worked out from the email address and saved in the `users` document. On sign-in the app reads that role and sends the user to either the **Student Main Menu** or the **Lecturer Main Menu**.

### Appointment lifecycle
All appointments are stored in one Firestore collection, `Request_appointments`. The integer field `available` holds the appointment's state:

| `available` | Meaning | Created / changed by |
|:-:|---|---|
| `1` | **Open slot**: posted by a lecturer, not booked yet | Lecturer → *Schedule Slot* |
| `2` | **Pending request**: a student asked for a custom time | Student → *Request* |
| `0` | **Confirmed appointment** | Student books an open slot, **or** lecturer accepts a request |
| `3` | **Rejected request** | Lecturer → *Request List* → Reject |

```
 Lecturer posts slot            Student requests custom time
        │                                   │
        ▼                                   ▼
  available = 1                       available = 2
  (open slot)                         (pending)
        │                              │          │
 Student books it               Lecturer      Lecturer
        │                        accepts       rejects
        ▼                              │          │
  available = 0  ◄────────────────────┘          ▼
  (confirmed / upcoming)                   available = 3
                                           (rejected)
```

Lists use Firestore **snapshot listeners**, so they refresh in real time when the other side changes something. For example, a student's *Status* screen updates as soon as the lecturer accepts or rejects.

### Screen flow
```
SignInActivity ──► SignUpActivity
     │
     ├── student ──► MainMenuActivity
     │                 ├── Profile ──► EditProfile
     │                 ├── Chat ──► RecentChat ──► Users ──► Chat
     │                 ├── Appointment ──► StudentAppointmentMenu
     │                 │                     ├── Booking  (SearchLecturerActivity)
     │                 │                     ├── Request  (requestAppointment)
     │                 │                     ├── Upcoming (AppointmentsActivity)
     │                 │                     └── Status   (studentStatus)
     │                 └── Logout
     │
     └── lecturer ─► LecturerMenuActivity
                       ├── Profile ──► EditProfile
                       ├── Chat ──► RecentChat ──► Users ──► Chat
                       ├── Appointment ──► LecturerAppointmentMenu
                       │                     ├── Schedule Slot (Test_post_appointment)
                       │                     ├── Request List  (LecturerRequestAppointmentActivity)
                       │                     ├── Upcoming      (AppointmentsActivity)
                       │                     └── Manage Slots  (LectureManageSlot)
                       └── Logout
```

---

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 8 |
| Platform | Android (minSdk **28** / Android 9, target and compile SDK **34**) |
| UI | XML layouts, ViewBinding, Material Components, CardView, RecyclerView, ConstraintLayout |
| Backend | **Firebase Cloud Firestore** (database), **Firebase Cloud Messaging** (push token) |
| Libraries | `sdp-android` / `ssp-android` (scalable sizes), `roundedimageview`, AndroidX Multidex |
| Build | Gradle 7.5, Android Gradle Plugin, Google Services plugin |

---

## Firestore data model

### `users`
| Field | Type | Notes |
|---|---|---|
| `name` | string | |
| `email` | string | |
| `password` | string | ⚠️ stored as plain text (see [limitations](#known-limitations)) |
| `image` | string | Base64 JPEG profile picture (resized to 150 px wide) |
| `role` | string | `student` or `lecturer` |
| `fcmToken` | string | Set on sign-in, deleted on sign-out |

### `Request_appointments`
| Field | Type | Notes |
|---|---|---|
| `documentId` | string | Copy of the Firestore document ID |
| `lecturerId` / `lecturerName` | string | |
| `studentId` / `studentName` | string | Empty for open slots until booked |
| `time` | string | Format `yyyy-MM-dd HH:mm` |
| `available` | int | State: see [Appointment lifecycle](#appointment-lifecycle) |

### `chat`
| Field | Type |
|---|---|
| `senderId`, `receiverId`, `message` | string |
| `timestamp` | timestamp |

### `conversations`
One document for each pair of users, used for the recent-chats list.

| Field | Type |
|---|---|
| `senderId`, `senderName`, `senderImage` | string |
| `receiverId`, `receiverName`, `receiverImage` | string |
| `lastMessage` | string |
| `timestamp` | timestamp |

> Some queries combine `whereEqualTo`/`whereIn` with `orderBy("time")`. Firestore needs **composite indexes** for these. The first time one runs, Logcat shows a link that creates the index.

---

## Project structure

```
app/src/main/
├── AndroidManifest.xml
├── java/com/example/enhancementmodule/
│   ├── activities/      # All screens (sign-in, menus, chat, appointments, profile)
│   ├── adapters/        # RecyclerView adapters for chat, users and appointment lists
│   ├── firebase/        # AppointmentData model + FCM MessagingService
│   ├── listeners/       # Click callbacks (UserListener, ConversionListener)
│   ├── models/          # User, ChatMessage
│   ├── utilities/       # Constants (Firestore keys), PreferenceManager (SharedPreferences)
│   └── Useless/         # Old/unused screens kept for reference
└── res/
    ├── layout/          # Activity and list-item XML layouts
    ├── drawable*/       # Icons, backgrounds, logo
    └── values*/         # Colors, strings, themes (light and night)
```

### Key classes
| Class | Role |
|---|---|
| `SignInActivity` | Launcher screen. Checks the saved session, signs in against Firestore, routes by role. |
| `SignUpActivity` | Registration, profile picture picker, role detection from email. |
| `MainMenuActivity` / `LecturerMenuActivity` | Role dashboards. Register the FCM token, handle logout. |
| `SearchLecturerActivity` + `makeAppointmentAdapter` | Student browses and books open slots (`1 → 0`). |
| `requestAppointment` | Student sends a custom-time request (`available = 2`). |
| `Test_post_appointment` | Lecturer posts an open slot (`available = 1`). |
| `LecturerRequestAppointmentActivity` + adapter | Lecturer accepts (`2 → 0`) or rejects (`2 → 3`). |
| `LectureManageSlot` + adapter | Lecturer views and reschedules their slots. |
| `AppointmentsActivity` | Confirmed appointments for the signed-in student or lecturer. |
| `studentStatus` + adapter | Student's pending and rejected requests. |
| `RecentChatActivity`, `UsersActivity`, `ChatActivity` | Messaging. |
| `PreferenceManager` | Wrapper around `SharedPreferences` (`fastPreference`). |

---

## Getting started

### Prerequisites
- Android Studio (Flamingo / Giraffe or newer recommended)
- JDK 11 or newer for the Gradle build (sources compile to Java 8)
- An Android device or emulator on **Android 9 (API 28)** or higher
- A Firebase project

### Setup
1. **Clone the repo**
   ```bash
   git clone https://github.com/nrazfr/assignment-FAST-appointment-app.git
   ```
2. **Gradle files.** This repository has the `app` module and the Gradle wrapper only. If Android Studio doesn't recognise the project, add a root `settings.gradle` and `build.gradle`, for example:
   ```groovy
   // settings.gradle
   pluginManagement { repositories { google(); mavenCentral(); gradlePluginPortal() } }
   dependencyResolutionManagement { repositories { google(); mavenCentral() } }
   rootProject.name = "FAST"
   include ':app'
   ```
   ```groovy
   // build.gradle (root)
   plugins {
       id 'com.android.application' version '7.4.2' apply false
       id 'com.google.gms.google-services' version '4.4.0' apply false
   }
   ```
3. **Firebase.**
   - Create a Firebase project and add an Android app with package name `com.example.enhancementmodule`.
   - Download `google-services.json` and put it in `app/` (replacing the existing one if you use your own project).
   - Enable **Cloud Firestore** (test mode is fine for development).
   - Cloud Messaging works without extra setup for token registration.
4. **Run.** Open the project in Android Studio, let Gradle sync, then run the `app` configuration.

### Trying it out
1. Register a **lecturer** account with an `@ukm.edu.my` email and post some slots under *Appointment → Schedule Slot*.
2. Register a **student** account with an `@siswa.ukm.edu.my` email.
3. As the student, book a slot under *Booking*, or send a custom request under *Request*.
4. As the lecturer, accept or reject requests under *Request List*.
5. Use *Chat* on either account to message the other user.

---

## Known limitations

This was a university assignment, so some parts are simplified or unfinished:

- **Authentication is custom.** Passwords are stored and checked **in plain text** in Firestore instead of using Firebase Authentication (the dependency is included but not used).
- **No Firestore security rules** are provided. Any client can read or write any document.
- **"My Calendar" and "Notification"** menu cards are placeholders. `UserCalendarActivity` exists but is not linked from the menus.
- **Push notifications are not sent.** FCM tokens are saved, and incoming messages are only logged by `MessagingService`.
- Role detection by email domain defaults to *student* for any unknown domain.
- Some leftover or experimental classes (`Useless/`, `Test_post_appointment` naming, a manifest entry for a non-existent `StudentUpcomingAppointmentActivity` path) could be cleaned up.
- No automated tests beyond the default Android Studio templates.

## Possible improvements
- Move to **Firebase Authentication** and add proper **Firestore security rules**.
- Send real **push notifications** when a request is accepted or rejected, or a new chat message arrives.
- Stop slots being double-booked (use a Firestore transaction when booking).
- Let students **cancel** or lecturers **delete** appointments from the UI, with a reason.
- Calendar view of appointments, and reminders before a meeting.
- Store profile images in **Firebase Storage** instead of Base64 in Firestore.
- Rename classes to standard Java conventions (`RequestAppointmentActivity`, `StudentStatusActivity`, …).

---

## License
Academic project, for educational use.
