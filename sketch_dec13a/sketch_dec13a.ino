#include <WiFi.h>
#include <WebServer.h>
#include <ESPmDNS.h>
#include <WiFi.h>
#include <Preferences.h>
#include <ArduinoJson.h>

const char* AP_SSID = "Sri-ESP32-Setup";

const int LED_PIN = 4;

WebServer server(80);
Preferences preferences;

String wifiSSID;
String wifiPassword;

void startSetupAP() {
  WiFi.mode(WIFI_AP);
  WiFi.softAP(AP_SSID);

  Serial.println("Provisioning mode started");
  Serial.print("AP IP: ");
  Serial.println(WiFi.softAPIP());
}

bool connectToWiFi() {
  WiFi.mode(WIFI_STA);
  WiFi.setSleep(false);
  WiFi.setAutoReconnect(true);
  WiFi.begin(wifiSSID.c_str(), wifiPassword.c_str());

  Serial.print("Connecting to: ");
  Serial.println(wifiSSID);

  unsigned long startTime = millis();

  while (WiFi.status() != WL_CONNECTED &&
         millis() - startTime < 15000) {
    delay(500);
    Serial.print(".");
  }

  if (WiFi.status() == WL_CONNECTED) {
    Serial.println("\nWi-Fi connected");
    Serial.println(WiFi.localIP());

    if (MDNS.begin("sri-esp32")) {
      MDNS.addService("http", "tcp", 80);
      Serial.println("mDNS started");
    }

    return true;
  }

  Serial.println("\nWi-Fi connection failed");
  return false;
}

void setupRoutes() {

  // Configure Wi-Fi credentials
  server.on("/wifi/config", HTTP_POST, []() {

    String body = server.arg("plain");

    JsonDocument doc;

    DeserializationError error = deserializeJson(doc, body);

    if (error) {
      server.send(400, "text/plain", "Invalid JSON");
      return;
    }

    String newSSID = doc["ssid"] | "";
    String newPassword = doc["password"] | "";

    if (newSSID.length() == 0 || newSSID.length() > 32 ||
        newPassword.length() < 8 || newPassword.length() > 63) {
      server.send(400, "text/plain", "Invalid Wi-Fi credentials");
      return;
    }

    // Save credentials
    preferences.begin("wifi", false);
    preferences.clear();
    preferences.putString("ssid", newSSID);
    preferences.putString("password", newPassword);
    preferences.end();

    // Send response before changing network
    server.send(200, "application/json",
                "{\"success\":true,\"message\":\"Credentials received\"}");

    delay(500);

    wifiSSID = newSSID;
    wifiPassword = newPassword;

    // Try connecting to the new network
    if (!connectToWiFi()) {
      // Remove invalid credentials
      preferences.begin("wifi", false);
      preferences.clear();
      preferences.end();

      // Return to provisioning mode
      startSetupAP();
    }
  });

  updateState();
  getStatus();
}

void updateState() {
  server.on("/relay", HTTP_GET, []() {
    if(!server.hasArg("state")) {
      server.send(400, "text/plain", "Missing Parameters");
      return;
    }

    String state = server.arg("state");
    if(state == "on") {
      digitalWrite(LED_PIN, HIGH);
    } else if(state == "off") {
      digitalWrite(LED_PIN, LOW);
    } else {
      server.send(400, "text/plain", "Invalid State");
      return;
    }
    server.send(200, "text/plain", state);
  });
}

void getStatus() {
  server.on("/relay/status", []() {
    server.send(200, "text/plain", digitalRead(LED_PIN) ? "on" : "off");
  });
}

void setup() {
  Serial.begin(115200);
  pinMode(LED_PIN, OUTPUT);

  preferences.begin("wifi", true);
  wifiSSID = preferences.getString("ssid", "");
  wifiPassword = preferences.getString("password", "");
  preferences.end();  WiFi.mode(WIFI_STA);

  bool connected = false;

  if (wifiSSID.length() > 0) {
    connected = connectToWiFi();
  }

  if (!connected) {
    startSetupAP();
  }

  setupRoutes();
  server.begin();

  Serial.println("HTTP server started");
}

void loop() {
  server.handleClient();
}