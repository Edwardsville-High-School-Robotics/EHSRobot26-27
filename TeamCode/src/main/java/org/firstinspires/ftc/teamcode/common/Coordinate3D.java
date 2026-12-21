package org.firstinspires.ftc.teamcode.common;

import androidx.annotation.NonNull;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose3D;
import org.firstinspires.ftc.robotcore.external.navigation.Position;
import org.firstinspires.ftc.robotcore.external.navigation.YawPitchRollAngles;

import java.text.DecimalFormat;

public class Coordinate3D {

    public double x;
    public double y;
    public double z;

    private static DecimalFormat df = new DecimalFormat("#.##");

    public static double[] GetGoalPos(
            double angleX,
            double angleY,
            double distance) {

        double x = distance
                * Math.cos(Math.toRadians(angleY))
                * Math.cos(Math.toRadians(angleX));

        double y = distance
                * Math.cos(Math.toRadians(angleY))
                * Math.sin(Math.toRadians(angleX));

        double z = distance
                * Math.sin(Math.toRadians(angleY));

        return new double[] {x, y, z};
    }

    public Coordinate3D Sub(Coordinate3D b)
    {
        return new Coordinate3D(x-b.x, y-b.y, z-b.z);
    }

    public Coordinate3D Add(Coordinate3D b)
    {
        return new Coordinate3D(x+b.x, y+b.y, z+b.z);

    }

    public double Length()
    {
        return Math.sqrt(x*x + y*y + z*z);
    }

    public Coordinate3D(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Pose3D ToPose3D()
    {
        return new Pose3D(new Position(DistanceUnit.INCH, x, y, z, 0), new YawPitchRollAngles(AngleUnit.DEGREES,0,0,0,0));
    }


    @NonNull
    @Override
    public String toString() {
        return "("+df.format(x)+", "+df.format(y)+", "+df.format(z)+")";
    }
}
