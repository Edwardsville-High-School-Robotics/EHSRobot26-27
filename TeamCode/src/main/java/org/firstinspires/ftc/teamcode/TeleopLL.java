/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.common.Ballistics;
import org.firstinspires.ftc.teamcode.common.Coordinate3D;
import org.firstinspires.ftc.teamcode.common.FireInfo;
import org.firstinspires.ftc.teamcode.common.Hive;
import org.firstinspires.ftc.teamcode.common.HiveType;
import org.firstinspires.ftc.teamcode.common.PIDController;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.systems.Feeder;
import org.firstinspires.ftc.teamcode.systems.Flowerbar;
import org.firstinspires.ftc.teamcode.systems.LLSystem;
import org.firstinspires.ftc.teamcode.systems.MechanumWheels;
import org.firstinspires.ftc.teamcode.systems.Shooter;

/*
 * This file contains an minimal example of a Linear "OpMode". An OpMode is a 'program' that runs in either
 * the autonomous or the teleop period of an FTC match. The names of OpModes appear on the menu
 * of the FTC Driver Station. When a selection is made from the menu, the corresponding OpMode
 * class is instantiated on the Robot Controller and executed.
 *
 * This particular OpMode just executes a basic Tank Drive Teleop for a two wheeled robot
 * It includes all the skeletal structure that all linear OpModes contain.
 *
 * Use Android Studio to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list
 */

@TeleOp
public class TeleopLL extends LinearOpMode {
    private static final double YAW_TUNING_FACTOR = 0.1;
    final double MAX_DRIVE_POWER = 1.0;

    public String HiveTypeToString(HiveType hType)
    {
        if (hType == null)
            return "none";
        return hType.toString();
    }

    @Override
    public void runOpMode() {
        telemetry.addData("Status ", "Initialized");
        telemetry.update();

        Limelight3A lime_light = hardwareMap.get(Limelight3A.class, "limelight");

        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setHeading(0, AngleUnit.DEGREES);
        pinpoint.setOffsets(Constants.localizerConfig.xPodOffset.get(), Constants.localizerConfig.yPodOffset.get(), Constants.localizerConfig.offsetUnits.get());
        pinpoint.setEncoderDirections(Constants.localizerConfig.xPodDirection.get(), Constants.localizerConfig.yPodDirection.get());

        IMU.Parameters parameters = new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.UP,
                RevHubOrientationOnRobot.UsbFacingDirection.RIGHT));

        LLSystem llSystem = new LLSystem(lime_light, pinpoint, telemetry);
        Flowerbar flowerbar = new Flowerbar(hardwareMap);
        Feeder feeder = new Feeder(hardwareMap);
        MechanumWheels mechWheels = new MechanumWheels(hardwareMap, MAX_DRIVE_POWER, parameters);

        PIDController pdController = new PIDController(4.0, 0.0, 0.03);
        waitForStart();

        flowerbar.RaiseArmbar();

        boolean isIntaking = false;
        boolean isShooting = false;
        boolean isTracking = false;

        double intakeMotorSpeed = .7;
        double pollenMotorSpeed = 0.55;

        double timeSinceUpdate = 0;
        Shooter shooter = new Shooter(hardwareMap);

        double xOffset = 0, yOffset = 0;

        // a = intake
        // b = track
        // y = shoot
        // dpad-up/down = intake motor speed
        // dpad-left/right = fire speed
        // bumper-left/right = z offset
        // trigger-left/right = y offset
        // leftstick down = global/local toggle
        // rightstick down = invert intake

        double tuningVal = 0.1;

        boolean isRedAlliance = true;

        while (opModeIsActive()) {
            pinpoint.update();
            double rx = -gamepad1.right_stick_x;
            double x = -gamepad1.left_stick_x;
            double y = gamepad1.left_stick_y;


            if (gamepad1.aWasPressed()) {
                if (feeder.IsFeeding())
                    feeder.StopFeeding();
                else
                    feeder.StartFeeding();
            }
            if (gamepad1.dpadUpWasPressed())
            {
                tuningVal *= 10;
            }
            if (gamepad1.dpadDownWasPressed())
            {
                tuningVal /= 10;
            }

            if (gamepad1.dpadLeftWasPressed())
            {
                Ballistics.SPIN_K_POLLEN -= tuningVal;
            }

            if (gamepad1.dpadRightWasPressed())
            {
                Ballistics.SPIN_K_POLLEN += tuningVal;
            }

            if (gamepad1.rightStickButtonWasPressed())
            {
                if (feeder.IsReverse())
                    feeder.StopReverse();
                else
                    feeder.Reverse();
            }


            if (gamepad1.leftBumperWasPressed())
            {
//                shooter.UpdateFireRateOffset(-tuningVal);
                Flowerbar.UP_SERVO -= tuningVal;
            }
            if (gamepad1.rightBumperWasPressed())
            {
//                shooter.UpdateFireRateOffset(tuningVal);
                Flowerbar.UP_SERVO += tuningVal;
            }

            if(gamepad1.leftTriggerWasPressed())
            {
//                Ballistics.SPIN_K_NECTAR -= tuningVal;
                Flowerbar.DOWN_SERVO -= tuningVal;

            }
            if(gamepad1.rightTriggerWasPressed())
            {
//                Ballistics.SPIN_K_NECTAR += tuningVal;
                Flowerbar.DOWN_SERVO += tuningVal;

            }

            intakeMotorSpeed = Range.clip(intakeMotorSpeed, -1, 1);
            pollenMotorSpeed = Range.clip(pollenMotorSpeed, -1, 1);

            if (gamepad1.leftStickButtonWasPressed()) {
                mechWheels.SetIsLocal(!mechWheels.GetIsLocal()); // toggle is local
            }

            if (gamepad1.bWasPressed())
            {
                isTracking = !isTracking;
            }

            if (gamepad1.yWasPressed())
            {
                if (shooter.IsShooting())
                    shooter.StopShooting();
                else
                    shooter.StartShooting();
            }
            if (gamepad1.xWasPressed())
            {
                if (flowerbar.IsLowered())
                    flowerbar.RaiseArmbar();
                else
                    flowerbar.LowerArmbar();
            }
            if (gamepad1.backWasPressed())
            {
                isRedAlliance = !isRedAlliance;
            }


           llSystem.Detect();
           Hive targetHive = llSystem.GetAllianceHive(isRedAlliance);
           Coordinate3D targetPos = new Coordinate3D(0,0,0);
           boolean isDetected = targetHive != null;
           double robotHeading = pinpoint.getHeading(AngleUnit.DEGREES);
           if (isDetected) {
               targetPos = targetHive.CalculatePos(robotHeading);
           }
            FireInfo infoPollen = null, infoNectar = null;
           if (isTracking && isDetected)
           {
               Coordinate3D velocity = new Coordinate3D(-pinpoint.getVelY(DistanceUnit.INCH), 0, pinpoint.getVelX(DistanceUnit.INCH));
               infoPollen = Ballistics.GetFireInfoWithVelocityInch(targetPos, velocity, 0, Shooter.FIRE_ANGLE_POLLEN, Ballistics.SPIN_K_POLLEN);
//               infoNectar = Ballistics.GetFireInfoWithVelocityInch(targetPos, velocity, 0, Shooter.FIRE_ANGLE_NECTAR, Ballistics.SPIN_K_NECTAR);
               if (infoPollen != null) {
                   infoPollen.pointToLookAt = new Coordinate3D(infoPollen.pointToLookAt.x + yOffset, infoPollen.pointToLookAt.y, infoPollen.pointToLookAt.z + xOffset);
                   double bearing = Math.toDegrees(Math.atan2(-infoPollen.pointToLookAt.x, infoPollen.pointToLookAt.z)); // field, CCW+

                   double direction = bearing - robotHeading;

                   double offset = direction * YAW_TUNING_FACTOR;

                   double error = AngleUnit.normalizeDegrees(bearing - robotHeading + offset);
                   if (Double.isFinite(error)) {
                       rx = Range.clip(pdController.Calculate(error, 0) / 360, -1, 1);
                   } else {
                       rx = 0;
                       pdController.Reset();
                   }
//               double angleX = Math.atan2(info.pointToLookAt.x, info.pointToLookAt.z) * 180 / Math.PI;
//                // target angle 0 (directly forward)
//                // pdController.Calculate gives degrees/second the robot should be turning
//               rx = pdController.Calculate(angleX, robotHeading) / 360; // divide by 360 to convert to motor power
//               rx = Range.clip(rx, -1, 1);
               }
               if (infoNectar == null)
               {
                   telemetry.addData("Shooter", "Nectar is null");
               }
               else {
                   telemetry.addData("Shooter", "Nectar valid");
               }
               shooter.UpdateFiring(infoPollen, infoNectar);
           }
           else if (isTracking) {
               pdController.Reset();
           }


            if (flowerbar.IsLowered())
            {
                flowerbar.LowerArmbar();
            }
            else
            {
                flowerbar.RaiseArmbar();
            }
            mechWheels.SetSpeed(x, y, rx);

            telemetry.addData("Teleop", "Is Red Alliance = " + isRedAlliance);
            telemetry.addData("Mechanum Wheels", "Global Pos = " + (mechWheels.GetIsLocal() ? "on" : "off"));
            telemetry.addData("Shooter", "Shooting = " + (shooter.IsShooting() ? "yes" : "no"));
            telemetry.addData("PID", "Tuning val: " + tuningVal);
//            telemetry.addData("PID", "P: " + pdController.GetP());
//            telemetry.addData("PID", "I: " + pdController.GetI());
//            telemetry.addData("PID", "D: " + pdController.GetD());
            telemetry.addData("LLSystem", "Tracking = " + (isTracking ? "on" : "off"));
            telemetry.addData("LLSystem", "Hive Pos = " + targetPos.toString());
            if (isTracking) {
                telemetry.addData("LLSystem", "Rot Pow = " + rx);

                telemetry.addData("Shooter", "X-Offset = " + xOffset);
                telemetry.addData("Shooter", "Y-Offset = " + yOffset);
                telemetry.addData("Shooter", "Gear Ratio = " + shooter.getRatio());
                telemetry.addData("Shooter", "Fire Rate Offset = " + shooter.getFireSpeedOffset());
                telemetry.addData("Ballistics", "SPIN_K_POLLEN = " + Ballistics.SPIN_K_POLLEN);
//                telemetry.addData("Ballistics", "SPIN_K_NECTAR = " + Ballistics.SPIN_K_NECTAR);
                if (infoPollen != null)
                    telemetry.addData("Shooter", "Calculated Speed = " + shooter.calculateMotorSpeed(infoPollen.speed / 39.3700787402));
                if (infoNectar != null)
                    telemetry.addData("Shooter", "Calculated Speed = " + shooter.calculateMotorSpeed(infoNectar.speed / 39.3700787402));

                telemetry.addData("Shooter", "Fire Angle = " + shooter.getAngle());

            }
            telemetry.addData("Intake", "Intake Speed = " + intakeMotorSpeed);
            telemetry.addData("Shooter", "Shooter Speed = " + pollenMotorSpeed);
            telemetry.update();
        }
        flowerbar.Reset();
    }
}
