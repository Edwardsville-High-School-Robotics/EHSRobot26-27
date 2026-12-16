package org.firstinspires.ftc.teamcode.systems;

import static com.pedropathing.ivy.groups.Groups.sequential;

import static org.firstinspires.ftc.robotcore.external.navigation.AngleUnit.normalizeDegrees;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.CommandBuilder;
import com.pedropathing.ivy.behaviors.EndCondition;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.CRServo;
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

public class Turret {
    public static final double FIRE_SPEED = 4;
    final double WHEEL_CIRCUMFERENCE = 0.096 * Math.PI;
    public static double FIRE_MOTOR_SPEED_OFFSET = 1.13;
    public static double MOTOR_SPEED_THRESHOLD = 0.85;
    double SHOOT_TIME = 3.0; // run shoot for 3 seconds
    double YAW_MOTOR_MAX_SPEED = 180; // maximum speed of 180 degrees/sec
    double YAW_MOTOR_TICKS_TO_DEG = 1.0f;
    private boolean isShooting;
    private Timer shooterTimer; // times how long we've been shooting

    DcMotorEx shooterMotor;
    DcMotorEx shooterMotor2;
    Servo pitchServo;
    DcMotorEx yawMotor;
    double R = 10;
    static double zoffset = 0;
    static double yoffset = 0;
    private boolean isRed;

    public static final Coordinate3D LL_OFFSET = new Coordinate3D(0, 0, 0); // offset of the shooter from the camera's
                                                                            // position

    FireInfo curPollen, curNectar;
    Follower follower;
    LLSystem llSystem;
    Feeder feeder;

    PIDController pid;
    final double P = 1;
    final double I = 0;
    final double D = 0;

    public Turret(HardwareMap map, Feeder feeder, Follower follower, LLSystem llSystem, boolean isRed) {

        shooterMotor = map.get(DcMotorEx.class, "shooter_motor");
        shooterMotor2 = map.get(DcMotorEx.class, "shooter_motor2");
        shooterMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        shooterMotor2.setDirection(DcMotorSimple.Direction.FORWARD);

        pitchServo = map.get(Servo.class, "pitch");
        yawMotor = map.get(DcMotorEx.class, "yaw");
        pitchServo.setDirection(Servo.Direction.FORWARD);
        yawMotor.setDirection(CRServo.Direction.FORWARD);

        pitchServo.scaleRange(0, .22); // 15 - 80 degrees

        isShooting = false;
        this.isRed = isRed;
        this.follower = follower;
        this.llSystem = llSystem;
        this.feeder = feeder;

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
                    double speed = calculateMotorSpeed(Ballistics.STARTING_FIRING_SPEED)
                            * MOTOR_SPEED_THRESHOLD;
                    this.shooterMotor.setVelocity(speed, AngleUnit.DEGREES);
                    return this.shooterMotor
                            .getVelocity(AngleUnit.DEGREES) >= speed;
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
        return sequential(SpinUpCommand(), FireCommand());
    }


    public double GetRotation() {
        return yawMotor.getCurrentPosition() * YAW_MOTOR_TICKS_TO_DEG;
    }

    public void SetHive() {

    }


    public void Track() {
        double rot = GetRotation();
        double roboRot = Math.toDegrees(follower.pose().heading());

        Hive h = llSystem.GetAllianceHive(isRed);

        if (h == null) {
            yawMotor.setPower(0);
            return;
        }

        Coordinate3D hPos = h.CalculatePos(roboRot + rot);

        Coordinate3D velocity = new Coordinate3D(follower.velocity().vy, 0, follower.velocity().vx);

        curPollen = Ballistics.GetFireInfoTurretInch(hPos, velocity, roboRot, 0);
        double targetGlobalAngle = Math.toDegrees(Math.atan2(-curPollen.pointToLookAt.x, curPollen.pointToLookAt.z));

        double targetRelAngle = normalizeDegrees(targetGlobalAngle - roboRot);
        double out = Range.clip(pid.Calculate(targetRelAngle, GetRotation()), -YAW_MOTOR_MAX_SPEED, YAW_MOTOR_MAX_SPEED);

        if ((out > 0 && GetRotation() > 179) || (out < 0 && GetRotation() < -179))
        {
            out = 0;
        }
        yawMotor.setVelocity(out,AngleUnit.DEGREES);

        double pitch = curPollen.launchAngle;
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
