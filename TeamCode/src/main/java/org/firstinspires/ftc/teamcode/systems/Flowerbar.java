package org.firstinspires.ftc.teamcode.systems;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Flowerbar {
    private Servo LeftFlowerbarServo;
    private Servo RightFlowerbarServo;
    private boolean isLowered;
    public boolean IsLowered()
    {
        return isLowered;
    }
    public Flowerbar(HardwareMap hardwareMap) { 
        LeftFlowerbarServo = hardwareMap.get(Servo.class, "left_flowerbar");
        RightFlowerbarServo = hardwareMap.get(Servo.class, "right_flowerbar");
        isLowered = false;
        //Reset();
    }

    public void Reset()
    {
        LeftFlowerbarServo.setPosition(.80);
        RightFlowerbarServo.setPosition(0.20);
    }
    public void LowerArmbar() {
        LeftFlowerbarServo.setPosition(0.43);
        RightFlowerbarServo.setPosition(0.57);

       isLowered = true;
    }
    public void RaiseArmbar() {
        LeftFlowerbarServo.setPosition(0.75);
        RightFlowerbarServo.setPosition(0.25);
    
       isLowered = false;
    }
    public void AfterAutoArmbar()
    {
        LeftFlowerbarServo.setPosition(0.95);
        RightFlowerbarServo.setPosition(0.05);
        isLowered = false;
    }

    public Command LowerBarCommand() {
        return sequential(instant(this::LowerArmbar), waitMs(500));
    }
    public Command RaiseBarCommand(){
        return sequential(instant(this::RaiseArmbar), waitMs(500));
    }
}
    

