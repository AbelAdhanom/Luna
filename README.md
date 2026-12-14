# Luna 💧 — Offline-First Native Android Hydration Tracker

**Luna** is a modern, 100% offline-first native Android water intake tracking application built with **Kotlin**, **Jetpack Compose**, **Room Database**, **DataStore**, **WorkManager**, and **Jetpack Glance**. 

Designed with a cute, cozy UI (soft pastel palettes, rounded Material 3 cards, animated sloshing water bottle, and an expressive mascot companion named *Dropito* whose mood evolves with your hydration progress).

---

## ✨ Features

- **100% Offline-First Architecture**: Zero internet usage, zero cloud servers, zero analytics SDKs, and no `INTERNET` permission in `AndroidManifest.xml` for complete privacy.
- **Animated Liquid Wave Visualizer**: Custom Compose `Canvas` water bottle with sloshing wave physics, rising bubbles, and percentage progress indicators.
- **Expressive Water Mascot (*Dropito*)**: Mood-shifting droplet companion (*Thirsty*, *Neutral*, *Happy*, *Celebrating*).
- **Repetitive Cycle Planner**: Plan intake in glass cycles (e.g., 250ml × 8 = 2,000ml) with sleek stepper controls.
- **Smart Intake Goal Calculator**: Calculate daily recommended intake based on body weight (kg) and workout activity (minutes).
- **100% Offline Excel Backup & Restore**: Export and restore your complete hydration history directly to/from `.csv` spreadsheet files formatted for Microsoft Excel & Google Sheets.
- **Smart Offline Notifications & Status Bar Tile**: Periodic reminders with quiet hours (08:00 AM – 10:00 PM) and interactive notification shade action buttons (`+250ml`, `+400ml`), plus a Quick Settings status bar tile.
- **Interactive Monthly Calendar History**: View daily intake intensity rings, track streak records, and edit or delete individual drink logs with confirmation dialogs.
- **Theme Palettes**: Support for 4 cozy themes (*Ocean Pastel*, *Matcha Mint*, *Strawberry Milk*, and high-contrast *Cozy Dark*).
- **Celebratory Audio Fanfare**: Plays celebratory victory tones upon completing 100% of your daily goal.

---

## 🛠️ Architecture & Tech Stack

- **Language**: Kotlin 2.0+
- **UI Framework**: Jetpack Compose (Material 3)
- **Database**: Room Database (SQLite)
- **Preferences**: Jetpack DataStore Preferences
- **Background Scheduling**: WorkManager & AlarmManager
- **App Widget**: Jetpack Glance
- **Build System**: Gradle Version Catalogs (KSP plugin)

---

## 👨‍💻 Developer & Author

- **Developer**: Abel Adhanom Hailu
- **GitHub**: [AbelAdhanom](https://github.com/AbelAdhanom)
- **Version**: 12.0

---

## 📜 License

This project is open source and available under the [MIT License](LICENSE).
