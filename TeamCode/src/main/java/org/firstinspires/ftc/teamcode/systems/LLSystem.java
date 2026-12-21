package org.firstinspires.ftc.teamcode.systems;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.teamcode.common.Coordinate3D;
import org.firstinspires.ftc.teamcode.common.Hive;
import org.firstinspires.ftc.teamcode.common.HiveType;

import java.util.List;

public class LLSystem {

    public static final double UP_THRESHOLD = 47; // the height a hive has to be considered up
    public static final double LL_Y_ANGLE_OFFSET = 55; // limelight is angled up 55 degrees
    public static final double LL_HEIGHT = 13;
    private Hive[] hives;

    private GoBildaPinpointDriver pinpoint;
    private Limelight3A lime_light;
    double lastFrame = -1;
    boolean hasNewFrame = false;

    Telemetry telemetry;

    public static final Coordinate3D LL_OFFSET = new Coordinate3D(-4, 0, 0); // offset of the shooter from the camera's

    public LLSystem(Limelight3A limelight, GoBildaPinpointDriver pinpoint, Telemetry telemetry)
    {
        this.telemetry = telemetry;
        this.pinpoint = pinpoint;

        if (!limelight.isRunning())
            limelight.start();

        this.lime_light = limelight;
        hives = new Hive[4];
        for (int i = 0; i < hives.length; i++)
        {
            hives[i] = new Hive();
        }
    }
    public double GetRotation()
    {
        return pinpoint.getHeading(AngleUnit.DEGREES);
    }

    public boolean IsHiveUp(HiveType ht)
    {
        return hives[ht.ordinal()].IsUp(pinpoint.getHeading(AngleUnit.DEGREES));
    }

    public void Detect() {
        LLResult result = lime_light.getLatestResult();

        double currentFrame = result.getTimestamp();
        if (currentFrame == lastFrame) {
            hasNewFrame = false;
            return;
        }

        lastFrame = currentFrame;
        hasNewFrame = true;

        for (Hive hive : hives) hive.Clear();
        if (result == null || !result.isValid()) {
            telemetry.addData("LLSystem", "Invalid result = " + ((result == null) ? "null" : result.isValid()));
            return;  // no fresh data: all hives empty, so isDetected becomes false
        }

        List<LLResultTypes.FiducialResult> results = result.getFiducialResults();
        telemetry.addData("LLSystem", "Num Tags = " + results.toArray().length);

        for (LLResultTypes.FiducialResult tag : results) {
            if (tag.getFiducialId() < 30 || tag.getFiducialId() > 45)
                continue;
            HiveType type = Hive.GetHiveType(tag.getFiducialId());
            hives[type.ordinal()].AddAprilTag(tag);
        }
    }

    public boolean HasNewFrame()
    {
        return hasNewFrame;
    }

    public Hive GetAllianceHive(boolean isRed)
    {
        if (isRed)
        {
            if (IsHiveUp(HiveType.RED_FIELD))
            {
                return this.GetHive(HiveType.RED_FIELD);
            }
            else if (IsHiveUp(HiveType.RED_AUDIENCE))
            {
                return this.GetHive(HiveType.RED_AUDIENCE);
            }
        }
        else
        {
            if (IsHiveUp(HiveType.BLUE_FIELD))
            {
                return this.GetHive(HiveType.BLUE_FIELD);
            }
            else if (IsHiveUp(HiveType.BLUE_AUDIENCE))
            {
                return this.GetHive(HiveType.BLUE_AUDIENCE);
            }
        }
        return null;
    }

    public HiveType GetClosestHive()
    {
        double closest = 1000000; // big number
        HiveType h = null;
        for (int i=0; i<4; i++)
        {
            Coordinate3D coord = hives[i].CalculatePos(GetRotation());
            if (coord == null)
                continue;

//            telemetry.addData("Hive: " + HiveType.values()[i].toString(), "Coord: " + coord.toString());

            double dist = coord.Length();
            if (dist < closest)
            {
                h = HiveType.values()[i];
                closest = dist;

//                telemetry.addData("Closest Hive", "Closest: " + h.toString() + " Dist: " + dist);
            }
        }

        return h;
    }

    public Hive GetHive(HiveType hType)
    {
        return hives[hType.ordinal()];
    }
}
