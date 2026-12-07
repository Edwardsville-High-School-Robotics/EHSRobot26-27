package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.groups.Groups.parallel;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import com.pedropathing.math.Pose;
import com.pedropathing.utils.Timer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.auto.AutoMode;
import org.firstinspires.ftc.teamcode.auto.BlueAudienceAuto;
import org.firstinspires.ftc.teamcode.auto.BlueAudienceTurretAuto;
import org.firstinspires.ftc.teamcode.auto.BlueFieldAuto;
import org.firstinspires.ftc.teamcode.auto.BlueFieldTurretAuto;
import org.firstinspires.ftc.teamcode.auto.RedAudienceAuto;
import org.firstinspires.ftc.teamcode.auto.RedAudienceTurretAuto;
import org.firstinspires.ftc.teamcode.auto.RedFieldAuto;
import org.firstinspires.ftc.teamcode.auto.RedFieldTurretAuto;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.systems.Feeder;
import org.firstinspires.ftc.teamcode.systems.Flowerbar;
import org.firstinspires.ftc.teamcode.systems.LLSystem;
import org.firstinspires.ftc.teamcode.systems.Turret;

@Autonomous(preselectTeleOp = "TeleopLL")
public class TurretAutoRunner extends LinearOpMode {
    private Timer AutoTimer;
    @Override
    public void runOpMode() throws InterruptedException {
        //Ballistics.SPIN_K_POLLEN = 2.8;

        /*
            D-pad up - full path
            D-pad down - start to box
            D-pad left - stay on side

            bumpers - delay
            y - field
            a - audience
            b - red
            x - blue
        */

        boolean isRed = false;
        boolean isAudience = false;
        Limelight3A limelight = hardwareMap.get(Limelight3A.class, "limelight");
        GoBildaPinpointDriver pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        Flowerbar flowerbar = new Flowerbar(hardwareMap);
        Follower follower = Constants.create(hardwareMap);
        Feeder feeder = new Feeder(hardwareMap);
        LLSystem llsystem = new LLSystem(limelight, pinpoint, telemetry);
        AutoTimer = new Timer();

        int delay = 0;
        AutoMode mode = AutoMode.START_TO_BOX;


        while (!isStarted())
        {
            if (gamepad1.b && !isRed) // b is red alliance (because b is red button)
            {
                isRed = true;
            }
            else if (gamepad1.x && isRed)
            {
                isRed = false;
            }

            if (gamepad1.y && !isAudience) {
                isAudience = true;
            }
            else if (gamepad1.a && isAudience)
            {
                isAudience = false;
            }

            if (gamepad1.leftBumperWasPressed())
            {
                delay -= 1;
            }

            if (gamepad1.rightBumperWasPressed())
            {
                delay += 1;
            }

            if (gamepad1.dpadUpWasPressed())
            {
                mode = AutoMode.FULL;
            }
            else if (gamepad1.dpadDownWasPressed())
            {
                mode = AutoMode.START_TO_BOX;
            }
            else if (gamepad1.dpadLeftWasPressed())
            {
                mode = AutoMode.STAY_ON_SIDE;
            }
            else if (gamepad1.dpadRightWasPressed())
            {
                mode = AutoMode.MIDDLE;
            }

            delay = Range.clip(delay, 0, 30);

            telemetry.addData("Current Config", "IsRed = " + isRed + "\nIsAudience = " + isAudience);
            telemetry.addData("Selected Mode", mode.toString());
            telemetry.addData("Delay", delay + " seconds");
            telemetry.update();
        }

        Turret turret = new Turret(hardwareMap, follower, llsystem, isRed);

        Command autoRoutine = null;
        Pose start = null;

        if (isRed)
        {
            if (isAudience)
            {
                autoRoutine = RedAudienceTurretAuto.autoRoutine(follower, turret, feeder, flowerbar, llsystem, mode);
                start = RedAudienceAuto.start;
            }
            else
            {
                autoRoutine = RedFieldTurretAuto.autoRoutine(follower, turret, feeder, flowerbar, llsystem, mode);
                start = RedFieldAuto.start;
            }
        }
        else
        {
            if (isAudience)
            {
                autoRoutine = BlueAudienceTurretAuto.autoRoutine(follower, turret, feeder, flowerbar, llsystem, mode);
                start = BlueAudienceAuto.start;

            }
            else
            {
                autoRoutine = BlueFieldTurretAuto.autoRoutine(follower, turret, feeder, flowerbar, llsystem, mode);
                start = BlueFieldAuto.start;
            }
        }

        follower.setPose(start);
        follower.update();

        Scheduler.reset();


        Command trackCommand = Command.build().setExecute(turret::Track).setDone(() -> {return false;});

        waitForStart();

        Command autoCommand = parallel(trackCommand, autoRoutine);
        autoCommand.schedule();

        AutoTimer.reset();

        while (opModeIsActive()) {
            flowerbar.RaiseArmbar();
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }
            if(AutoTimer.seconds() > 29.0){
                flowerbar.AfterAutoArmbar();
            }
            telemetry.update();
        }
    }
}
