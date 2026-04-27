#ifndef DRIVE_CONTROL_H
#define DRIVE_CONTROL_H

#include <Arduino.h>

class DriveControl {
  private:
    int _enaPin, _enbPin;
    int _in1Pin, _in2Pin, _in3Pin, _in4Pin;
    int _pwmFreq;
    int _pwmResolution;

  public:
    // Constructor to assign pins for each board
    DriveControl(int ena, int enb, int in1, int in2, int in3, int in4);
    
    // Initialize pins and PWM
    void begin();
    
    // Process speeds and drive motors
    void setSpeeds(int8_t speedA, int8_t speedB);
    
    // Safety stop
    void stop();
};

#endif