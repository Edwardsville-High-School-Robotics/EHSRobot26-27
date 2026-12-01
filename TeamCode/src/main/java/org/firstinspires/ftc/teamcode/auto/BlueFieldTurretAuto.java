package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class BlueFieldTurretAuto {

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(80, 132, 90);
    public static final Pose point1 = poseFactory.of(132, 132, 0);
    public static final Pose point2 = poseFactory.of(120, 94, 0);
    public static final Pose point3 = poseFactory.of(132, 94, 0);
    public static final Pose point4 = poseFactory.of(120, 94, 0);
    public static final Pose point5 = poseFactory.of(95, 24, 270);
    public static final Pose point5Control1 = poseFactory.of(111.4897, 35.7357, 0);
    public static final Pose point6 = poseFactory.of(95, 12, 270);
    public static final Pose point7 = poseFactory.of(95, 24, -90);
    public static final Pose point8 = poseFactory.of(132, 46, 180);
    public static final Pose point8Control1 = poseFactory.of(96.4147, 38.9626, 0);

    public Path StartToGarden() {
        return Paths.line(start, point1).constant(point1);
    }

    public Path GardenToOutEastFlower() {
        return Paths.line(point1, point2).constant(point2);
    }

    public Path OutEastFlowerToInEastFlower() {
        return Paths.line(point2, point3).tangent();
    }

    public Path InEastFlowerToOutEastFlower() {
        return Paths.line(point3, point4).reverseTangent();
    }

    public Path OutEastFlowerToOutSouthFlower() {
        return Paths.curve(point4, point5Control1, point5).constant(point5);
    }

    public Path OutSouthFlowerToInSouthFlower() {
        return Paths.line(point5, point6).constant(point6);
    }

    public Path InSouthFlowerToOutSouthFlower() {
        return Paths.line(point6, point7).reverseTangent();
    }

    public Path OutSouthFlowerToTopBox() {
        return Paths.curve(point7, point8Control1, point8).constant(point8);
    }
}
