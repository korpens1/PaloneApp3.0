# Palone 3.0

### Elektryk Lesson Plan. Everything you need in one place.

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://www.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2D2D2D?style=for-the-badge&logo=kotlin&logoColor=7F52FF)](https://kotlinlang.org/)
[![Jetpack
Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)

**Project version: 3.0 · Android**

[Polska wersja](README.md)

------------------------------------------------------------------------

## About

**Palone 3.0** is an Android application designed to make managing your
school day easier. It brings your timetable and substitution information
together, so you can quickly check what lesson you have, where it takes
place and when it starts.

The app retrieves data from publicly available school pages powered by
**EduPage**. No account or sign-in is required.

> **Palone 3.0** is a rebuilt and evolving continuation of [Palone 2.0](https://github.com/PaloneAppEnjoyer/PaloneApp2.0) (and the earlier PaloneApp). The name and scope of features may change during the development of version 3.0.

## Features

### 📅 Timetable

-   View your timetable by day.
-   Select your class and groups to display the relevant lessons.
-   View subjects, teachers and classrooms.
-   Highlight timetable changes, including substitutions, cancelled or
    moved lessons, and room changes.
-   Search timetable information by teacher or classroom.
-   Hide selected groups.

### 🔁 Substitutions

-   View substitutions retrieved from school data.
-   Filter substitution information by class.
-   See lesson changes in a clear, organised view.

### 🔔 Notifications

-   Notifications about new substitutions.
-   Notifications about timetable changes.
-   A notification showing the current or next lesson.
-   Individual controls for notification categories.

### 🎨 Customisation

-   Choose the app language (Polish or English).
-   Change the accent colour and customise the app's appearance.
-   Configure your class and groups during first launch.
-   Access app settings and information.

### 🧩 Widget

The project includes an Android home-screen timetable widget component.
Widget availability and the information displayed may depend on the app
version and device configuration.

## Screenshots

<p align="center">
  <img src="https://kezhost.com.pl/palone/img/en_1.png" width="240" alt="Onboard">
  <img src="https://kezhost.com.pl/palone/img/pl_2.png" width="240" alt="Plan lekcji">
  <img src="https://kezhost.com.pl/palone/img/en_3.png" width="240" alt="Settings">
</p>

## Requirements

-   Android **6.0 (API 23)** or newer.
-   Internet access to retrieve the latest timetable and substitutions.

## Privacy and data

-   The app does not require an account or sign-in.
-   Timetable and substitution data are retrieved from publicly
    available school pages (EduPage).
-   Your selected class, groups, language and appearance settings are
    stored locally on your device.
-   Push notifications use Firebase Cloud Messaging and a technical app
    installation identifier.
-   The project uses Firebase Analytics and Firebase In-App Messaging.

Details about data processing should be provided in the project's
current [privacy policy](https://kezhost.com.pl/palone/privacy).

## Disclaimer

Palone 3.0 is an independent project. **It is not an official EduPage or
school application and is not affiliated with either.**

The information displayed by the app comes from data made available by
the school. It may be incomplete, outdated or delayed. Always check
official school announcements when information is important.

## Support and bug reports

Found a bug or have an idea for an improvement? Open an *Issue* in the
GitHub repository and include: - a short description of the problem, -
steps to reproduce it, - your device model and Android version, - the
app version.

Do not include personal information or private login details in issue
reports.

## License

The project is distributed under the **MIT** license. The full text of the license can be found in the [`LICENSE`](LICENSE) file.

When using the code or developing a project based on [Palone 2.0](https://github.com/PaloneAppEnjoyer/PaloneApp2.0), be sure to retain the copyright notice and the MIT License in accordance with its terms.