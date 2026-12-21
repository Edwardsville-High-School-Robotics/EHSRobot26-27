package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.commands.Commands.infinite;
import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;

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
import org.firstinspires.ftc.teamcode.auto.Navigator;
import org.firstinspires.ftc.teamcode.auto.TurretAutoRoutine;
import org.firstinspires.ftc.teamcode.common.Ballistics;
import org.firstinspires.ftc.teamcode.common.HiveType;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.systems.Feeder;
import org.firstinspires.ftc.teamcode.systems.Flowerbar;
import org.firstinspires.ftc.teamcode.systems.LLSystem;
import org.firstinspires.ftc.teamcode.systems.PinpointSystem;
import org.firstinspires.ftc.teamcode.systems.Turret;

@Autonomous(preselectTeleOp = "TurretTeleopLL")
public class TurretAutoRunner extends LinearOpMode {
    private Timer AutoTimer;
    public static Pose endPose;

    @Override
    public void runOpMode() throws InterruptedException {
        /*
            D-pad up - full path
            D-pad down - start to box
            D-pad left - stay on side

            bumpers - delay
            y - audience
            a - field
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

        PinpointSystem pp = new PinpointSystem(follower, isRed);
        Turret turret = new Turret(hardwareMap, feeder, follower, llsystem, pp, isRed);

        Pose start = null;
        HiveType hType;

        if (isRed)
        {
            start = isAudience ? TurretAutoRoutine.redAudienceStart : TurretAutoRoutine.redFieldStart;
            hType = isAudience ? HiveType.RED_AUDIENCE : HiveType.RED_FIELD;
        } else {
            start = isAudience ? TurretAutoRoutine.blueAudienceStart : TurretAutoRoutine.blueFieldStart;
            hType = isAudience ? HiveType.BLUE_AUDIENCE : HiveType.BLUE_FIELD;
        }

        follower.setPose(start);
        Navigator nav = new Navigator(follower, flowerbar, feeder, llsystem, isRed, !isAudience); // audience is opposite of top



        Command autoMode;
        switch (mode)
        {
            case FULL:
                autoMode = TurretAutoRoutine.Full(turret, nav);
                break;
            case START_TO_BOX:
                autoMode = TurretAutoRoutine.StartToBox(turret, llsystem, nav, hType);
                break;
            case STAY_ON_SIDE:
                autoMode = TurretAutoRoutine.StayOnSide(turret, llsystem, nav, hType);
                break;
            default:
                telemetry.addData("Warning", "Unknown auto selected. Defaulting to start-to-box");
                autoMode = TurretAutoRoutine.StartToBox(turret, llsystem, nav, hType);
                break;
        }

        follower.setPose(start);
        follower.update();

        Scheduler.reset();


        Command trackCommand = infinite(turret::Track);
        Command detectCommand = infinite(llsystem::Detect);

        waitForStart();
        flowerbar.RaiseArmbar();

        Command reset = instant(() -> {
           feeder.BlockShooter();
           feeder.StopFeeding();
           turret.StopShooting();
           flowerbar.RaiseArmbar();
        });

        Command autoRoutine = sequential(
            waitMs(delay * 1000),
            race(
                waitMs(25000 - delay * 1000),
                autoMode
            ),
            sequential(
                reset,
                nav.GoToBox(),
                reset
            )
        );
        Command autoCommand = parallel(trackCommand, detectCommand, autoRoutine);
        autoCommand.schedule();

        AutoTimer.reset();

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }
            telemetry.update();
        }
        endPose = follower.pose();
    }
}
