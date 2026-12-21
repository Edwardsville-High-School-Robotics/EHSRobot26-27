package org.firstinspires.ftc.teamcode.systems;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.utils.Timer;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.common.Coordinate3D;
import org.firstinspires.ftc.teamcode.common.Hive;
import org.firstinspires.ftc.teamcode.common.HiveType;

public class PinpointSystem {

    public static double TURRET_HEIGHT = 14;
    public static double ERROR_GAIN = 0.2f;
    public static double ERROR_THRESHOLD = 2;
    public static double SWITCH_MARGIN = 6;
    public static Coordinate3D TURRET_OFFSET = new Coordinate3D(0,0,0);

    Follower follower;
    HiveType currentTarget;
    boolean isRed;

    public PinpointSystem(Follower follower, boolean isRed)
    {
        this.follower = follower;
        this.isRed = isRed;
        currentTarget = isRed ? HiveType.RED_FIELD : HiveType.BLUE_FIELD;
    }

    public Coordinate3D GetGoalPos(HiveType hType)
    {
        Coordinate3D goalPos;
        switch (hType)
        {
            case BLUE_AUDIENCE:
                goalPos = Hive.BLUE_AUDIENCE_POS;
                break;
            case BLUE_FIELD:
                goalPos = Hive.BLUE_FIELD_POS;
                break;
            case RED_AUDIENCE:
                goalPos = Hive.RED_AUDIENCE_POS;
                break;
            case RED_FIELD:
                goalPos = Hive.RED_FIELD_POS;
                break;
            default:
                goalPos = new Coordinate3D(0,0,0);
                break;
        }

        Pose p = follower.pose();
        double dx = goalPos.x - p.x();
        double dy = goalPos.z - p.y();
        return new Coordinate3D(-dy, goalPos.y + TURRET_HEIGHT, dx);
    }

    public HiveType GetClosest(boolean isRed) {
        Pose p = follower.pose();
        Coordinate3D coord = new Coordinate3D(p.x(), -54, p.y());
        HiveType a = isRed ? HiveType.RED_AUDIENCE : HiveType.BLUE_AUDIENCE;
        HiveType f = isRed ? HiveType.RED_FIELD    : HiveType.BLUE_FIELD;
        double distA = isRed ? Hive.RED_AUDIENCE_POS.Sub(coord).Length() : Hive.BLUE_AUDIENCE_POS.Sub(coord).Length();
        double distF = isRed ? Hive.RED_FIELD_POS.Sub(coord).Length() : Hive.BLUE_FIELD_POS.Sub(coord).Length();


        if (currentTarget == null)
            currentTarget = distA < distF ? a : f;
        else if (currentTarget == a && distF < distA - SWITCH_MARGIN)
            currentTarget = f;
        else if (currentTarget == f && distA < distF - SWITCH_MARGIN)
            currentTarget = a;

        return currentTarget;
    }

    public void AlignHive(HiveType hType, Coordinate3D goalPos)
    {
        Pose p = follower.pose();
        Coordinate3D testGoalPose = GetGoalPos(hType);

        Coordinate3D error = goalPos.Sub(testGoalPose);
        double errx = error.z;
        double erry = -error.x;
        if (error.Length() < ERROR_THRESHOLD)
            return;

        Pose newPose = new Pose(p.x() - errx * ERROR_GAIN, p.y() - erry * ERROR_GAIN, p.heading());
        follower.setPose(newPose);
    }
}
