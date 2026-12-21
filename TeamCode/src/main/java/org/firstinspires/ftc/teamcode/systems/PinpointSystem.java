package org.firstinspires.ftc.teamcode.systems;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.teamcode.common.Coordinate3D;
import org.firstinspires.ftc.teamcode.common.Hive;
import org.firstinspires.ftc.teamcode.common.HiveType;

public class PinpointSystem {

    public static double TURRET_HEIGHT = 14;
    public static double ERROR_THRESHOLD = 2;

    Follower follower;

    public PinpointSystem(Follower follower)
    {
        this.follower = follower;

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
        Coordinate3D pCoord = new Coordinate3D(p.x(), TURRET_HEIGHT, p.y());
        return goalPos.Sub(pCoord);
    }

    public HiveType GetClosest(boolean isRed)
    {
        Pose p = this.follower.pose();
        Coordinate3D pCoord = new Coordinate3D(p.x(), 0, p.y());


        if (isRed)
        {
            double distRA = Hive.RED_AUDIENCE_POS.Sub(pCoord).Length();
            double distRF = Hive.RED_FIELD_POS.Sub(pCoord).Length();
            if (distRF > distRA)
                return HiveType.RED_AUDIENCE;
            return HiveType.RED_FIELD;
        }

        double distBA = Hive.BLUE_AUDIENCE_POS.Sub(pCoord).Length();
        double distBF = Hive.BLUE_FIELD_POS.Sub(pCoord).Length();
        if (distBF > distBA)
            return HiveType.BLUE_AUDIENCE;
        return HiveType.BLUE_FIELD;
    }

    public void AlignHive(HiveType hType, Coordinate3D goalPos)
    {
        Pose p = follower.pose();
        Coordinate3D pCoord = new Coordinate3D(p.x(), 0, p.y());
        Coordinate3D testGoalPose = GetGoalPos(hType).Add(pCoord);

        Coordinate3D error = goalPos.Sub(testGoalPose);

        if (error.Length() < ERROR_THRESHOLD)
            return;

        Pose newPose = new Pose(p.x() - error.x, p.y() - error.z, p.heading());
        follower.setPose(newPose);
    }
}
