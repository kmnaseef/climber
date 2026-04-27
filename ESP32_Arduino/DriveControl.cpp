#include "DriveControl.h"

// Constructor
DriveControl::DriveControl(int ena, int enb, int in1, int in2, int in3, int in4) {
  _enaPin = ena;
  _enbPin = enb;
  _in1Pin = in1;
  _in2Pin = in2;
  _in3Pin = in3;
  _in4Pin = in4;
  _pwmFreq = 3000;
  _pwmResolution = 8;
}

void DriveControl::begin() {
  pinMode(_in1Pin, OUTPUT);
  pinMode(_in2Pin, OUTPUT);
  pinMode(_in3Pin, OUTPUT);
  pinMode(_in4Pin, OUTPUT);

  // Stop everything initially
  stop();

  // Initialize PWM for ESP32 Arduino Core v3.x
  ledcAttach(_enaPin, _pwmFreq, _pwmResolution);
  ledcAttach(_enbPin, _pwmFreq, _pwmResolution);

  ledcWrite(_enaPin, 0);
  ledcWrite(_enbPin, 0);
}

void DriveControl::setSpeeds(int8_t speedA, int8_t speedB) {
  // --- Motor A Direction Logic ---
  if (speedA > 0) {
    digitalWrite(_in1Pin, HIGH);
    digitalWrite(_in2Pin, LOW);
  } else if (speedA < 0) {
    digitalWrite(_in1Pin, LOW);
    digitalWrite(_in2Pin, HIGH);
  } else {
    digitalWrite(_in1Pin, LOW);
    digitalWrite(_in2Pin, LOW);
  }

  // --- Motor B Direction Logic ---
  if (speedB > 0) {
    digitalWrite(_in3Pin, HIGH);
    digitalWrite(_in4Pin, LOW);
  } else if (speedB < 0) {
    digitalWrite(_in3Pin, LOW);
    digitalWrite(_in4Pin, HIGH);
  } else {
    digitalWrite(_in3Pin, LOW);
    digitalWrite(_in4Pin, LOW);
  }

  // --- PWM Duty Cycle Logic ---
  int absA = abs(speedA);
  int absB = abs(speedB);

  // Map the 0-100 range to the 0-255 8-bit PWM range
  int dutyA = map(absA, 0, 100, 0, 255);
  int dutyB = map(absB, 0, 100, 0, 255);

  ledcWrite(_enaPin, dutyA);
  ledcWrite(_enbPin, dutyB);
}

void DriveControl::stop() {
  digitalWrite(_in1Pin, LOW);
  digitalWrite(_in2Pin, LOW);
  digitalWrite(_in3Pin, LOW);
  digitalWrite(_in4Pin, LOW);
  
  ledcWrite(_enaPin, 0);
  ledcWrite(_enbPin, 0);
}