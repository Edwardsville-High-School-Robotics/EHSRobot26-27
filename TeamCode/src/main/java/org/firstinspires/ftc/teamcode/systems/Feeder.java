package org.firstinspires.ftc.teamcode.systems;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class Feeder {
    private DcMotorEx intakeMotor;
    private Servo shooterBlockServo;
    private Servo feederBlockServo;

    private double IntakeMotorSpeed = 0.7;
    boolean isFeeding;
    boolean isReversed;

    public Feeder(HardwareMap map)
    {
        shooterBlockServo = map.get(Servo.class, "shooter_blocker");
        shooterBlockServo.setPosition(0);
//        feederBlockServo = map.get(Servo.class, "intake_blocker");
//        feederBlockServo.setPosition(0);
        intakeMotor = map.get(DcMotorEx.class, "artifact_feeder");
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        isFeeding = false;
        isReversed = false;
    }

    public void UnblockShooter()
    {
        shooterBlockServo.setPosition(1);
    }
    public void BlockShooter()
    {
        shooterBlockServo.setPosition(0);
    }

    public void BlockIntake()
    {
        //feederBlockServo.setPosition(0);
    }
    public void UnblockIntake()
    {
        //feederBlockServo.setPosition(1);
    }



    public void StartFeeding()
    {
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        intakeMotor.setPower(IntakeMotorSpeed);
        UnblockIntake();
        isFeeding = true;
        isReversed = false;
    }

    public void StopFeeding()
    {
        intakeMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        intakeMotor.setPower(0);
        BlockIntake();
        isFeeding = false;
        isReversed = false;
    }

    public boolean IsFeeding()
    {
        return isFeeding;
    }

    public boolean IsReverse()
    {
        return isReversed;
    }

    public void Reverse()
    {
        isReversed = true;
        isFeeding = false;
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor.setPower(IntakeMotorSpeed);
        UnblockIntake();
    }
    public void StopReverse()
    {
        isReversed = false;
        isFeeding = false;
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor.setPower(0);
        BlockIntake();
    }

    public Command StartFeedingCommand() {
        return instant(this::StartFeeding);
    }
    public Command StopFeedingCommand(){
        return instant(this::StopFeeding);
    }
}
