package org.firstinspires.ftc.teamcode.systems;

import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.sequential;

import static org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.normalizeDegrees;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.behaviors.EndCondition;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.teamcode.common.Ballistics;
import org.firstinspires.ftc.teamcode.common.Coordinate3D;
import org.firstinspires.ftc.teamcode.common.FireInfo;
import org.firstinspires.ftc.teamcode.common.Hive;
import org.firstinspires.ftc.teamcode.common.HiveType;
import org.firstinspires.ftc.teamcode.common.PIDController;

import java.util.concurrent.TimeUnit;

public class Turret {
    public static final double SEE_THRESHOLD = 3; //must be 3 degrees away from target angle to shoot
    public static final double WHEEL_CIRCUMFERENCE = 0.096 * Math.PI;
    public static final double MAX_TURRET_ROTATION = 75; // a lot of buffer just in case (until we've tuned)
    public static double SWEEP_PERIOD = 4; // time for one sweep cycle
    public static double FIRE_MOTOR_SPEED_OFFSET = 1.13;
    public static double MOTOR_SPEED_THRESHOLD = 0.95;
    public static double SHOOT_TIME = 3.0; // run shoot for 3 seconds
    public static double YAW_MOTOR_MAX_SPEED = 180; // maximum speed of 180 degrees/sec
    public static double YAW_MOTOR_TICKS_TO_DEG = 4.133333;
    public static double P = 0;
    public static double I = 0;
    public static double D = 0;
    private boolean isShooting;
    private boolean isSweepingRight;
    private Timer shooterTimer; // times how long we've been shooting
    DcMotorEx shooterMotor;
    DcMotorEx shooterMotor2;
    public Servo pitchServo;
    DcMotorEx yawMotor;
    double R = 10;
    static double zoffset = 0;
    static double yoffset = 0;
    private boolean isRed;
    private boolean isTracking;

    FireInfo curPollen, curNectar;
    Follower follower;
    LLSystem llSystem;
    Feeder feeder;
    PinpointSystem pp;

    PIDController pid;

    public Turret(HardwareMap map, Feeder feeder, Follower follower, LLSystem llSystem, PinpointSystem pp, boolean isRed) {

        shooterMotor = map.get(DcMotorEx.class, "shooter_motor");
        shooterMotor2 = map.get(DcMotorEx.class, "shooter_motor2");
        shooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        shooterMotor2.setDirection(DcMotorSimple.Direction.REVERSE);

        shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooterMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        pitchServo = map.get(Servo.class, "pitch");
        yawMotor = map.get(DcMotorEx.class, "yaw");
        pitchServo.setDirection(Servo.Direction.FORWARD);
        yawMotor.setDirection(CRServo.Direction.FORWARD);

        pitchServo.scaleRange(0, .22); // 15 - 80 degrees

        isShooting = false;
        isSweepingRight = false;
        isTracking = false;

        this.isRed = isRed;
        this.follower = follower;
        this.llSystem = llSystem;
        this.feeder = feeder;
        this.pp = pp;

        shooterTimer = new Timer();

        pid = new PIDController(P, I, D);
    }

    public boolean IsTimerElapsed() {
        return shooterTimer.seconds() > SHOOT_TIME;
    }

    public boolean IsShooting() {
        return isShooting;
    }

    public void StartShooting() {
        isShooting = true;
        shooterTimer.reset();
        feeder.UnblockShooter();
        feeder.StartFeeding();
    }

    public void StopShooting() {
        isShooting = false;
        shooterMotor.setVelocity(0);
        shooterMotor2.setVelocity(0);
        feeder.BlockShooter();
        feeder.StopFeeding();
    }

    // calculated the motor speed (deg/s) required to shoot a ball at the desired
    // velocity (m/s)
    public double calculateMotorSpeed(double fireSpeed) {
        return 360 * fireSpeed / WHEEL_CIRCUMFERENCE;
    }

    public CommandBuilder SpinUpCommand() {
        return Command.build()
                .setDone(() -> {
                    if (curPollen == null) return false;
                    double speed = calculateMotorSpeed(curPollen.speed) * FIRE_MOTOR_SPEED_OFFSET;
                    shooterMotor.setVelocity(speed, AngleUnit.DEGREES);
                    shooterMotor2.setVelocity(speed, AngleUnit.DEGREES);
                    return shooterMotor.getVelocity(AngleUnit.DEGREES) >= speed * MOTOR_SPEED_THRESHOLD &&
                            shooterMotor2.getVelocity(AngleUnit.DEGREES) >= speed * MOTOR_SPEED_THRESHOLD;
                });
    }

    public CommandBuilder FireCommand() {
        return Command.build().setStart(this::StartShooting).setExecute(this::Shoot)
                .setDone(this::IsTimerElapsed).setEnd((EndCondition cond) -> {
                    this.StopShooting();
                });
    }

    public CommandBuilder ShootCommand()
    {
        return sequential(waitUntil(()->{ return isTracking; }), SpinUpCommand(), FireCommand());
    }


    public double GetRotation() {
        return yawMotor.getCurrentPosition() * YAW_MOTOR_TICKS_TO_DEG;
    }

    public void Track() {
        double rot = GetRotation();
        double roboRot = Math.toDegrees(follower.pose().heading());

        if (llSystem.HasNewFrame()) {
            Hive h = llSystem.GetAllianceHive(isRed);
            HiveType llhType;
            if (isRed) {
                if (llSystem.IsHiveUp(HiveType.RED_AUDIENCE))
                    llhType = HiveType.RED_AUDIENCE;
                else
                    llhType = HiveType.RED_FIELD;
            }else
            {
                if (llSystem.IsHiveUp(HiveType.BLUE_AUDIENCE))
                    llhType = HiveType.BLUE_AUDIENCE;
                else
                    llhType = HiveType.BLUE_FIELD;
            }

            if (h != null)
            {
                Coordinate3D coord = h.CalculatePos(roboRot + rot);
                pp.AlignHive(llhType, coord);
            }
        }

        double targetRelAngle = 0;
        double pitch = 15;

        HiveType closestHive = pp.GetClosest(isRed);
        Coordinate3D hPos = pp.GetGoalPos(closestHive);

        Coordinate3D velocity = new Coordinate3D(-follower.velocity().vy, 0, follower.velocity().vx);

        curPollen = Ballistics.GetFireInfoTurretInch(hPos, velocity, roboRot);
        if (curPollen == null)
        {
            isTracking = false;
//                yawMotor.setVelocity(0);
            pid.Reset();
            return;
        }

        double targetGlobalAngle = Math.toDegrees(Math.atan2(-curPollen.pointToLookAt.x, curPollen.pointToLookAt.z));

        targetRelAngle = normalizeDegrees(targetGlobalAngle - roboRot);
        boolean seesTarget = Math.abs(targetRelAngle - rot) < SEE_THRESHOLD;
        isTracking = Math.abs(targetRelAngle) <= MAX_TURRET_ROTATION && seesTarget;

        pitch = curPollen.launchAngle;



        pid.SetP(P);
        pid.SetI(I);
        pid.SetD(D);
        double out = Range.clip(pid.Calculate(targetRelAngle, GetRotation()), -YAW_MOTOR_MAX_SPEED, YAW_MOTOR_MAX_SPEED);

        if ((out > 0 && GetRotation() > MAX_TURRET_ROTATION) || (out < 0 && GetRotation() < -MAX_TURRET_ROTATION))
        {
            out = 0;
        }
//            yawMotor.setVelocity(out,AngleUnit.DEGREES);

        pitch = Range.clip((pitch - 15) / 65, 0, 1); // 15 degrees is 0 on the servo, and it can go up to 80 (65 degree range)
        pitchServo.setPosition(pitch);

    }

    public void Shoot() {
        if (isShooting && curPollen != null) {
            double targetSpeed = calculateMotorSpeed(curPollen.speed) * FIRE_MOTOR_SPEED_OFFSET;
            shooterMotor.setVelocity(targetSpeed, AngleUnit.DEGREES);
            shooterMotor2.setVelocity(targetSpeed, AngleUnit.DEGREES);
        }
    }
    // if (isShooting) {
    // Hive audience, field;
    //
    // if (isRed)
    // {
    // audience = llSystem.GetHive(HiveType.RED_AUDIENCE);
    // field = llSystem.GetHive(HiveType.RED_FIELD);
    // } else {
    // audience = llSystem.GetHive(HiveType.BLUE_AUDIENCE);
    // field = llSystem.GetHive(HiveType.BLUE_FIELD);
    // }
    //
    // double heading = follower.pose().heading() +
    // yawServo.getController().getServoPosition();
    // Hive target = audience.IsUp(heading) ? audience : field;
    //
    // Coordinate3D hivePos = target.CalculatePos(heading);
    //
    // if (hivePos == null)
    // return;
    //
    // Coordinate3D velocity = new Coordinate3D(follower.velocity().vy, 0,
    // follower.velocity().vx);
    // curPollen = Ballistics.GetFireInfoTurretInch(hivePos, velocity, heading, );
    //
    //// shooterServoBig.setPosition(curNectar.launchAngle * R);
    // pitchServo.setPosition(curPollen.launchAngle * R);
    // if (curPollen != null)
    // shooterMotor.setVelocity(calculateMotorSpeed(curPollen.speed /
    // 39.3700787402), AngleUnit.DEGREES);
    //// if (nectar != null)
    //// shooterMotorBig.setVelocity(calculateMotorSpeed(nectar.speed /
    // 39.3700787402), AngleUnit.DEGREES);
    //// shooterMotorBig.setVelocity(calculateMotorSpeed(FIRE_SPEED));
    // }
    // }

}
