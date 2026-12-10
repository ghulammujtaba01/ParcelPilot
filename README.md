# 📦 ParcelPilot

### Smart Delivery & Fleet Management System

**Every Parcel. Every Mile.**

![Kotlin](https://img.shields.io/badge/Kotlin-Android-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?logo=jetpackcompose&logoColor=white)
![Python](https://img.shields.io/badge/Python-Backend-3776AB?logo=python&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-Database-003B57?logo=sqlite&logoColor=white)
![Bluetooth](https://img.shields.io/badge/Bluetooth-BLE%20%2F%20GATT-0082FC?logo=bluetooth&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-MVVM-FF681D)
![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)

---

## 🚀 Overview

ParcelPilot is a native Android application designed to simplify last-mile delivery operations, driver management, and vehicle monitoring.

The application combines mobile development, backend authentication, persistent database storage, Bluetooth communication, GPS navigation, and performance analytics into one integrated platform.

Built using Kotlin and Jetpack Compose, ParcelPilot provides a modern and intuitive interface for managing daily delivery operations.

---

## ✨ Key Features

| Feature | Description |
|---|---|
| 🔐 Authentication | Server-side username and password validation |
| 🏠 Smart Dashboard | Centralized delivery and operational overview |
| 📦 Package Management | Register and manage packages using QR codes |
| 📷 Proof of Delivery | Capture and store delivery photographs |
| 🗃️ Persistent Storage | Retain delivery records after application restarts |
| 📋 Delivery History | Access completed deliveries, timestamps, and photographs |
| 🚚 Fleet Management | View assigned vehicles and vehicle specifications |
| 🔋 Bluetooth Integration | Monitor and update simulated vehicle battery and power status |
| 🔄 Automatic Synchronization | GATT notifications when supported and periodic vehicle data polling |
| 📍 GPS Navigation | Location-based delivery routes and Google Maps integration |
| ⏱️ Shift Management | Clock in, clock out, and track breaks |
| 📊 Performance Analytics | Delivery statistics, productivity, and weekly charts |
| 📄 PDF Reporting | Export delivery receipts and shift reports |
| 🪪 Digital Driver ID | Personalized driver profiles and assigned vehicles |
| 🎨 Animated Interface | Modern animations and smooth screen transitions |

---

## 🛠️ Technology Stack

### Mobile Development

- Kotlin
- Jetpack Compose
- Material Design 3
- Android SDK
- Android Studio
- Kotlin Coroutines
- StateFlow

### Backend

- Python
- HTTP REST-style API
- JSON communication
- Server-side credential validation

### Database and Storage

- Room Database
- SQLite
- SharedPreferences
- Base64 image encoding

### Hardware and Device Integration

- Bluetooth Low Energy (BLE)
- Generic Attribute Profile (GATT)
- QR code scanning with ZXing
- Android Camera
- GPS and location services
- Google Maps navigation

### Architecture

- Model-View-ViewModel (MVVM)
- Repository pattern
- Reactive state management

---

## 🏗️ Application Architecture

```mermaid
flowchart TD
    A[Jetpack Compose UI] --> B[ViewModels]
    B --> C[Repositories]
    C --> D[Room Database]
    B --> E[Authentication Service]
    E --> F[Python Authentication Server]
    B --> G[Bluetooth Manager]
    G --> H[BLE GATT Vehicle Simulator]
    B --> I[Location Services]
    I --> J[Google Maps]
```

The application separates user interface components, business logic, data access, and external device communication to support maintainability and a clear application structure.

---

## 📂 Project Structure

```text
ParcelPilot/
├── app/
│   └── src/main/
│       ├── java/com/parcelpilot/driver/
│       │   ├── bluetooth/
│       │   ├── data/
│       │   │   ├── local/
│       │   │   └── remote/
│       │   ├── model/
│       │   ├── ui/
│       │   │   ├── components/
│       │   │   ├── screens/
│       │   │   └── theme/
│       │   ├── utils/
│       │   ├── viewmodel/
│       │   └── MainActivity.kt
│       ├── res/
│       └── AndroidManifest.xml
├── server/
│   └── server.py
├── gradle/
├── .gitignore
└── README.md
```

---

## 📦 Delivery Workflow

1. Sign in using a registered demonstration driver account.
2. Scan a package QR code containing recipient information.
3. Register the package in the local database.
4. View pending packages from the dashboard.
5. Scan the package again to verify its identity.
6. Navigate to the delivery address.
7. Capture a photograph as proof of delivery.
8. Mark the package as delivered.
9. Review the completed delivery in Delivery History.
10. Export a PDF delivery receipt.

The application also supports unsuccessful delivery attempts, delivery notes, and retrying failed deliveries.

---

## 🔐 Authentication

ParcelPilot uses a lightweight Python authentication server.

The Android application sends a username and password to the server, which validates the credentials and returns a Boolean response.

| Endpoint | Method | Description |
|---|---|---|
| `/health` | GET | Check server availability |
| `/login` | POST | Validate driver credentials |

Example request:

```json
{
    "username": "alex",
    "password": "Pilot@003"
}
```

Successful authentication:

```json
true
```

Unsuccessful authentication:

```json
false
```

---

## 🗃️ Database and Persistence

ParcelPilot uses Room Database with SQLite to store package and delivery information locally.

Stored information includes:

- Package and tracking identifiers
- Driver identifiers
- Recipient names
- Delivery addresses
- Package status
- Delivery timestamps
- Proof-of-delivery photographs
- Delivery locations and notes
- Failed delivery reasons

Delivery records remain available after the application is closed and restarted.

Shift information is stored locally using SharedPreferences.

---

## 🔋 Bluetooth BLE & GATT Integration

ParcelPilot communicates with a simulated delivery vehicle using Bluetooth Low Energy.

### Supported Vehicle Controls

- Discover compatible BLE devices.
- Connect to a GATT server.
- Discover vehicle services and characteristics.
- Read battery percentage.
- Update simulated battery percentage.
- Read vehicle power status.
- Switch simulated vehicle power on or off.
- Automatically synchronize vehicle information.

### GATT Configuration

| Component | UUID |
|---|---|
| Truck Service | `00000211-b2d1-43f0-9b88-960cebf8b91e` |
| Battery Level | `00000212-b2d1-43f0-9b88-960cebf8b91e` |
| Vehicle Power | `00000214-b2d1-43f0-9b88-960cebf8b91e` |

Battery values range from 0 to 100.

Power values:

- `0` — OFF
- `1` — ON

Automatic synchronization is implemented using GATT notifications or indications when supported, alongside periodic polling approximately every second.

This feature is intended for compatible vehicle simulators, not actual commercial vehicle control systems.

---

## 📊 Performance Analytics

The analytics dashboard provides insights into delivery operations, including:

- Completed deliveries
- Pending packages
- Failed deliveries
- Delivery success rate
- Driver working hours
- Deliveries per hour
- Weekly delivery performance
- Historical performance filtering

Available reporting periods include Today, Last 7 Days, and All Time.

---

## 📄 PDF Reports

ParcelPilot includes built-in PDF generation for:

### Delivery Receipts

- Tracking information
- Recipient information
- Delivery address
- Delivery timestamp
- Proof-of-delivery photograph
- Delivery notes

### Shift Reports

- Driver information
- Shift start and end times
- Total working hours
- Break duration
- Completed deliveries
- Failed deliveries

Reports can be exported and shared directly from the application.

---

## ⚙️ Installation and Setup

### Prerequisites

- Android Studio
- Android SDK compatible with the project configuration
- Python 3
- Android SDK Platform Tools (ADB)
- Android emulator or compatible physical Android device

A BLE-capable physical device and compatible GATT simulator are recommended for Bluetooth testing.

### 1. Clone the Repository

```bash
git clone https://github.com/ghulammujtaba01/ParcelPilot.git
cd ParcelPilot
```

### 2. Open the Android Project

Open the ParcelPilot directory in Android Studio and allow Gradle synchronization to complete.

### 3. Start the Authentication Server

From the project root, run:

```bash
python server/server.py
```

The server runs at:

```text
http://127.0.0.1:8080
```

Check server availability:

```text
http://127.0.0.1:8080/health
```

### 4. Configure ADB Port Forwarding

For an Android emulator:

```bash
adb -e reverse tcp:8080 tcp:8080
```

For a USB-connected physical Android device:

```bash
adb -d reverse tcp:8080 tcp:8080
```

If multiple devices are connected, use the device serial number:

```bash
adb devices
adb -s DEVICE_SERIAL reverse tcp:8080 tcp:8080
```

Keep the Python server running while using the application.

### 5. Run the Application

Select your emulator or physical Android device in Android Studio and click Run.

---

## 👤 Demonstration Accounts

The following accounts are provided exclusively for local demonstration and testing.

| Username | Password |
|---|---|
| mujtaba | Pilot@001 |
| sam | Pilot@002 |
| alex | Pilot@003 |
| daniel | Pilot@004 |

These are publicly available demonstration credentials and must not be reused for real accounts.

---

## 🧪 Example QR Code Data

ParcelPilot accepts QR codes containing JSON-formatted recipient and address information.

```json
{
    "Name": "Demo Customer",
    "Address": "123 Example Street, Ottawa, Ontario"
}
```

Use fictional recipient information when demonstrating the application publicly.

---

## 🎨 Design System

ParcelPilot features a modern orange, charcoal, and white visual identity.

| Colour | Hex Code |
|---|---|
| Primary Orange | `#FF681D` |
| Dark Orange | `#C44700` |
| Charcoal | `#18181B` |
| White | `#FFFFFF` |
| Background | `#F8F7F4` |
| Success Green | `#168B58` |
| Error Red | `#DC2626` |

The interface includes animated dashboards, responsive feedback, modern cards, and consistent navigation.

---

## 🔒 Security and Limitations

ParcelPilot was developed as an academic and software portfolio project.

- Authentication credentials are hardcoded for demonstration purposes.
- Local HTTP communication is enabled for development.
- Delivery records are stored locally on the Android device.
- Bluetooth vehicle controls require a compatible simulator.
- Automatic Bluetooth synchronization should be verified against the target simulator.
- Production deployment would require HTTPS, secure credential storage, session management, access controls, and additional security testing.

The application is not intended for production logistics or actual vehicle control without further development and validation.

---

## 🔮 Future Improvements

- Cloud-based authentication
- Secure user registration
- Centralized delivery database
- Real-time cloud synchronization
- Advanced route optimization
- Push notifications
- Customer delivery tracking
- Administrative web dashboard
- Multi-device fleet monitoring

---

## 👨‍💻 Developer

**Ghulam Mujtaba**

Computer Programming & Analysis

Android Development | Software Development | Backend Integration | Database Systems | IoT

GitHub: [ghulammujtaba01](https://github.com/ghulammujtaba01)

---

## ⭐ Project

ParcelPilot demonstrates the integration of native Android development, backend communication, database persistence, Bluetooth technology, and modern user interface design.

**Designed & Developed by Ghulam Mujtaba**

**ParcelPilot © 2026**
