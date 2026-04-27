#include <WiFi.h>
#include <WiFiUdp.h>
#include "DriveControl.h" 

const char* ssid = "🌴";
const char* password = "climber123";

WiFiUDP udp;
const int udpPort = 1234;
int8_t packetBuffer[2]; 

// Motor Driver Setup
DriveControl board1Right(39, 1, 40, 41, 42, 2); 
DriveControl board2Left(4, 16, 5, 6, 7, 15);    

// Safety Timeout Settings
unsigned long lastPacketTime = 0;
const unsigned long timeoutMs = 1000; 
bool isTimedOut = false;              

void setup() {
  Serial.begin(115200);
  delay(1000);
  board1Right.begin();
  board2Left.begin();

  Serial.println("\nSetting up Access Point...");
  
  // 1. Start the Access Point
  WiFi.softAP(ssid, password);

  // 2. Get the ESP32's AP IP (Default is usually 192.168.4.1)
  IPAddress myIP = WiFi.softAPIP();
  Serial.print("AP IP address: ");
  Serial.println(myIP);

  udp.begin(udpPort);
  Serial.print("Listening on UDP port ");
  Serial.println(udpPort);
  
  lastPacketTime = millis();
}

void loop() {
  // --- UDP Packet Processing ---
  int packetSize = udp.parsePacket();

  if (packetSize >= 2) {
    udp.read((char*)packetBuffer, 2);
    Serial.print("packet size = ");
    Serial.println(packetSize);
    lastPacketTime = millis();
    if (isTimedOut) {
      Serial.println("Controller reconnected!");
      isTimedOut = false;
    }

    int8_t verticalSpeed = packetBuffer[0];   
    int8_t horizontalSpeed = packetBuffer[1]; 

    // --- Diagonal Override for Left/Right Buttons ---
    if (abs(verticalSpeed) < 15 && abs(horizontalSpeed) > 15) {
      verticalSpeed = abs(horizontalSpeed); 
    }

    // --- Mecanum Kinematics ---
    int frontLeft  = verticalSpeed + horizontalSpeed;
    int frontRight = verticalSpeed - horizontalSpeed;
    int rearLeft   = verticalSpeed - horizontalSpeed;
    int rearRight  = verticalSpeed + horizontalSpeed;

    // --- Normalization ---
    int maxSpeed = max(max(abs(frontLeft), abs(frontRight)), max(abs(rearLeft), abs(rearRight)));
    if (maxSpeed > 100) {
      frontLeft  = (frontLeft * 100) / maxSpeed;
      frontRight = (frontRight * 100) / maxSpeed;
      rearLeft   = (rearLeft * 100) / maxSpeed;
      rearRight  = (rearRight * 100) / maxSpeed;
    }

    board1Right.setSpeeds(rearRight, frontRight);
    board2Left.setSpeeds(frontLeft, rearLeft);
  }

  // --- Safety Timeout Logic ---
  if ((millis() - lastPacketTime > timeoutMs) && !isTimedOut) {
    board1Right.stop(); 
    board2Left.stop(); 
    Serial.println("No signal from controller! Stopping.");
    isTimedOut = true; 
  }
}