# A211588_Aisyah_DrNorizal_Project2 – SmartBill

**Course:** TM2213 Mobile Programming (UKM)
**Student:** Aisyah Binti Ambo (A211588)
**Instructor:** Dr Mohamad Norizal Bin Abdullah

## Project Description
SmartBill is an Android app, inspired by myTNB, that helps households understand and reduce their electricity bill. Users enter their monthly meter usage (kWh), see a step-by-step bill estimate based on the TNB domestic tariff, keep a bill history, check live weather and solar data for their location, and share their bills with the community.

Project 2 upgrades Project 1 with local storage (Room), cloud storage (Firebase Firestore), live internet data (Open-Meteo API) and a hardware sensor (GPS/Location).

## SDG Theme
**SDG 7: Affordable and Clean Energy**

Tracking bills alone is not enough if users lose their data or do not know how to reduce their usage. SmartBill saves bill history offline, shows how kWh turns into Ringgit, gives weather-based energy-saving tips and lets users share their bills with the community, helping households keep electricity affordable and use energy more efficiently.

## Features
**7 screens**
1. **Home** – total amount due, latest bill, usage chart, quick actions
2. **Meter Reading** – form to enter the billing period and kWh
3. **Bill Calculation** – step-by-step charges, usage meter, comparison with last month
4. **Bill History** – list of all saved bills
5. **Bill Details** – bill statement, Mark as Paid, Share to Community, Delete
6. **Energy Weather** – live weather and solar data for the user's location
7. **Community Board** – bills shared by all users, updated in real time

**Technical pillars**
| Pillar | Implementation |
|---|---|
| Local persistence | **Room** – `bills` table (Entity, DAO, Database, Repository) |
| Cloud | **Firebase Firestore** – `community_savings` collection with a real-time snapshot listener |
| Web API | **Open-Meteo API** via **Retrofit + Gson** (`GET v1/forecast`) |
| Sensor | **GPS/Location** via `FusedLocationProviderClient`, with runtime permission |
| Architecture | MVVM – one ViewModel, Navigation Compose, StateFlow |

## Tech Stack
Kotlin · Jetpack Compose · Material 3 · Navigation Compose · ViewModel · Room (KSP) · Retrofit · Gson · Google Play Services Location · Firebase Firestore

## Setup Instructions
1. Clone this repository and open it in **Android Studio**.
2. **Firebase:** create a Firebase project, register an Android app with the package name `com.example.a211588_aisyah_drnorizal_project2`, download `google-services.json` and put it in the `app/` folder. Create a **Firestore Database** (test mode).
3. Click **Sync Now** to download the Gradle dependencies.
4. Run the app on an emulator or device with **internet access** (API 24+).
5. On an emulator, set a location in **Extended Controls → Location** before tapping **Use my location**.

## Permissions
- `INTERNET` – Open-Meteo API and Firebase
- `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` – GPS sensor (requested at runtime)

## Video
Project 2 VSR (YouTube): https://youtu.be/YMK1NWz7LsY

## Acknowledgement
Weather data by [Open-Meteo](https://open-meteo.com/). Tariff rates are simplified from the TNB domestic tariff (July 2025) for estimation only. AI assistance (Claude) was used to help generate and explain code, fix errors and plan features. The code was studied, tested and modified by the student.
