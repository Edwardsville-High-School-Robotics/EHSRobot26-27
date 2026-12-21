package org.firstinspires.ftc.teamcode.systems;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Flowerbar {
    public static double UP_SERVO = 0.3;//.75;
    public static double DOWN_SERVO = 0.0;//.43;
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
        LowerArmbar();
    }
    public void LowerArmbar() {
        LeftFlowerbarServo.setPosition(DOWN_SERVO);
        RightFlowerbarServo.setPosition(1-DOWN_SERVO);

       isLowered = true;
    }
    public void RaiseArmbar() {
        LeftFlowerbarServo.setPosition(UP_SERVO);
        RightFlowerbarServo.setPosition(1 - UP_SERVO);
    
       isLowered = false;
    }
    public void AfterAutoArmbar()
    {
        Reset();
    }

    public Command LowerBarCommand() {
        return sequential(instant(this::LowerArmbar), waitMs(500));
    }
    public Command RaiseBarCommand(){
        return sequential(instant(this::RaiseArmbar), waitMs(500));
    }
}
    

