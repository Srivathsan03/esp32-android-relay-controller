# ESP32 Android Relay Controller & Wi-Fi Provisioner

An Android application built with **Jetpack Compose** and **Material 3** for wireless relay control over a local network and softAP Wi-Fi provisioning of an ESP32 microcontroller.

---

## 🌟 Key Features

- **Jetpack Compose UI**: Declarative Android UI utilizing Material 3 components.
- **Relay Control**: Toggle relay state (ON/OFF) over local network via mDNS (`sri-esp32.local`).
- **Wi-Fi Provisioning**:
  - Automatically connects to the ESP32 SoftAP (`Sri-ESP32-Setup`).
  - Scans nearby Wi-Fi networks and allows picking target SSIDs from a dropdown list.
  - Provisions home/office Wi-Fi credentials to ESP32 non-volatile storage (NVS via `Preferences`).
- **Smart Network Binding**: Employs `ConnectivityManager.bindProcessToNetwork` and `WifiNetworkSpecifier` to guarantee HTTP request routing over local Wi-Fi APs without internet access.

---

## 🏗️ Architecture & Tech Stack

### Android App
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose + Material 3
- **Architecture**: MVVM (ViewModel + `StateFlow` + `collectAsStateWithLifecycle`)
- **Networking**: Retrofit 2, OkHttp 5, Gson Converter, Scalars Converter
- **System APIs**: `WifiManager`, `ConnectivityManager`, `WifiNetworkSpecifier`

### ESP32 Firmware (`sketch_dec13a/sketch_dec13a.ino`)
- **Framework**: Arduino ESP32 core
- **Web Server**: `WebServer` on Port 80
- **Storage**: `Preferences` (NVS) for persistent Wi-Fi credentials
- **Discovery**: `ESPmDNS` (`http://sri-esp32.local`)
- **JSON Parsing**: `ArduinoJson` v7

---

## 🔌 Hardware Setup

| Component | ESP32 Pin | Note |
|---|---|---|
| **Relay Signal Pin (IN)** | **GPIO 4** | High = ON, Low = OFF |
| **VCC** | **5V / 3.3V** | Power supply according to relay module spec |
| **GND** | **GND** | Common ground |

---

## 📡 ESP32 REST API Specification

### 1. Provision Wi-Fi Credentials
- **Endpoint**: `POST /wifi/config`
- **Base URL**: `http://192.168.4.1/` (When in Provisioning Mode)
- **Request Body**:
  ```json
  {
    "ssid": "Your_WiFi_SSID",
    "password": "Your_WiFi_Password"
  }
  ```
- **Validation Rules**:
  - `ssid`: 1 to 32 characters.
  - `password`: 8 to 63 characters (WPA2 requirement).
- **Response**: `200 OK`
  ```json
  {
    "success": true,
    "message": "Credentials received"
  }
  ```

### 2. Update Relay State
- **Endpoint**: `GET /relay?state=on` or `GET /relay?state=off`
- **Base URL**: `http://sri-esp32.local/`
- **Response**: `200 OK` (Body: `"on"` or `"off"`)

### 3. Get Relay Status
- **Endpoint**: `GET /relay/status`
- **Base URL**: `http://sri-esp32.local/`
- **Response**: `200 OK` (Body: `"on"` or `"off"`)

---

## 📱 Getting Started

### Prerequisites
- Android Studio Ladybug (2024.2.1+) or newer
- JDK 11+
- Android Device running Android 7.0+ (API level 24+)

### Building & Running the App
1. Clone the repository:
   ```bash
   git clone https://github.com/your-repo/esp32-android-relay-controller.git
   cd esp32-android-relay-controller
   ```
2. Open the project in Android Studio.
3. Build and run on a physical device:
   ```bash
   ./gradlew assembleDebug
   ```

---

## ⚙️ How Wi-Fi Provisioning Works

1. On first boot (or if saved Wi-Fi fails to connect), the ESP32 starts a SoftAP named **`Sri-ESP32-Setup`** at `192.168.4.1`.
2. Open the Android app and navigate to **Wi-Fi Settings**.
3. Select your local Wi-Fi SSID from the scanned list, type the password, and tap **Configure Wi-Fi**.
4. The Android app requests process network binding to route HTTP requests directly to `192.168.4.1` over Wi-Fi.
5. The ESP32 receives the credentials, saves them to NVS memory, and connects to your local Wi-Fi network.
6. Once connected, control the relay from the main switch screen!
