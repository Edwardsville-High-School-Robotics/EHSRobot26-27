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

import com.pedropathing.follower.Follower;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.common.Ballistics;
import org.firstinspires.ftc.teamcode.common.PIDController;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.systems.Feeder;
import org.firstinspires.ftc.teamcode.systems.Flowerbar;
import org.firstinspires.ftc.teamcode.systems.LLSystem;
import org.firstinspires.ftc.teamcode.systems.MechanumWheels;
import org.firstinspires.ftc.teamcode.systems.PinpointSystem;
import org.firstinspires.ftc.teamcode.systems.Turret;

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
public class TurretTeleopLL extends LinearOpMode {
    final double MAX_DRIVE_POWER = 1.0;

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
        Follower follower = Constants.create(hardwareMap);

        if (TurretAutoRunner.endPose != null)
            follower.setPose(TurretAutoRunner.endPose);

        MechanumWheels mechWheels = new MechanumWheels(hardwareMap, MAX_DRIVE_POWER, parameters); // needs to be after follower because it sets motor directions

        boolean isRed = false;
        while (!isStarted())
        {
            if (isRed)
                telemetry.addData("Selected Alliance", "red");
            else
                telemetry.addData("Selected Alliance", "blue");

            if (gamepad1.x)
                isRed = false;
            else if (gamepad1.b)
                isRed = true;

            telemetry.update();
        }

        PinpointSystem pp = new PinpointSystem(follower, isRed);

        waitForStart();

        flowerbar.RaiseArmbar();
        
        double pitchStart = 0;

        Turret turret = new Turret(hardwareMap, feeder, follower, llSystem, pp, isRed);

        // a = intake
        // b = track
        // y = shoot
        // triggers = turret p
        // bumpers = turret d
        // dpad left/right = turret i
        // dpad up/down = tuningVal
        // leftstick down = global/local toggle
        // rightstick down = invert intake

        double tuningVal = 0.1;

        while (opModeIsActive()) {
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
//                Ballistics.SPIN_K_POLLEN -= tuningVal;
//                Turret.I -= tuningVal;
                pitchStart -= tuningVal;

            }

            if (gamepad1.dpadRightWasPressed())
            {
//                Ballistics.SPIN_K_POLLEN += tuningVal;
//                Turret.I += tuningVal;
                pitchStart += tuningVal;
            }

            if (gamepad1.rightStickButtonWasPressed())
            {
                if (feeder.IsReverse())
                    feeder.StopReverse();
                else
                    feeder.Reverse();
            }

            if(gamepad1.leftTriggerWasPressed())
            {
//                Turret.SWEEP_PERIOD -= tuningVal;
//                Turret.P -= tuningVal;
                Flowerbar.UP_SERVO -= tuningVal;

            }
            if(gamepad1.rightTriggerWasPressed())
            {
//                Turret.SWEEP_PERIOD += tuningVal;
//                Turret.P += tuningVal;
                Flowerbar.UP_SERVO += tuningVal;

            }

            if (gamepad1.leftBumperWasPressed())
            {
                Turret.D -= tuningVal;
            }
            if (gamepad1.rightBumperWasPressed())
            {
                Turret.D += tuningVal;
            }

            if (gamepad1.leftStickButtonWasPressed()) {
                mechWheels.SetIsLocal(!mechWheels.GetIsLocal()); // toggle is local
            }

            if (gamepad1.yWasPressed())
            {
                if (turret.IsShooting())
                    turret.StopShooting();
                else
                    turret.StartShooting();
            }
            if (gamepad1.xWasPressed())
            {
                if (flowerbar.IsLowered())
                    flowerbar.RaiseArmbar();
                else
                    flowerbar.LowerArmbar();
            }

            pitchStart = Range.clip(pitchStart, 0, 1-0.22);
            turret.pitchServo.scaleRange(pitchStart, pitchStart + 0.22);
            turret.pitchServo.setPosition(0);

            follower.localizer.update();
            llSystem.Detect();
            turret.Track();
            turret.Shoot();

            if (flowerbar.IsLowered())
                flowerbar.LowerArmbar();
            else
                flowerbar.RaiseArmbar();

            mechWheels.SetSpeed(x, y, rx);

            telemetry.addData("Mechanum Wheels", "Global Pos = " + (mechWheels.GetIsLocal() ? "on" : "off"));
            telemetry.addData("Tuning", "Tuning val: " + tuningVal);
            telemetry.addData("Turret", "Shooting = " + (turret.IsShooting() ? "yes" : "no"));
            telemetry.addData("Turret", "Angle = " + turret.GetRotation());
            telemetry.addData("Turret", "Sweep Period = " + Turret.SWEEP_PERIOD);
            telemetry.addData("Ballistics", "Spin-k = " + Ballistics.SPIN_K_POLLEN);
            telemetry.addData("Turret", "P: " + Turret.P);
            telemetry.addData("Turret", "I: " + Turret.I);
            telemetry.addData("Turret", "D: " + Turret.D);
            telemetry.addData("Armbar", "UP: " + Flowerbar.UP_SERVO);
            telemetry.addData("Armbar", "DOWN: " + Flowerbar.DOWN_SERVO);

            telemetry.update();
        }
        flowerbar.Reset();
    }
}
