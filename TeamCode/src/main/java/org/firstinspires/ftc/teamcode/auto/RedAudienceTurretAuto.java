package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class RedAudienceTurretAuto {
    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(60, 10, 90);
    public static final Pose point1 = poseFactory.of(10, 10, 180);
    public static final Pose point2 = poseFactory.of(24, 48, 180);
    public static final Pose point3 = poseFactory.of(12, 48, 180);
    public static final Pose point4 = poseFactory.of(24, 48, 180);
    public static final Pose point5 = poseFactory.of(47, 120, 90);
    public static final Pose point5Control1 = poseFactory.of(30.0119, 75.4653, 0);
    public static final Pose point6 = poseFactory.of(47, 132, 90);
    public static final Pose point7 = poseFactory.of(47, 120, 90);
    public static final Pose point8 = poseFactory.of(12, 96, 0);
    public static final Pose point8Control1 = poseFactory.of(40.8626, 93.4587, 0);

    public Path StartToGarden() {return Paths.line(start, point1).constant(point1);}
    public Path GardenToOutWestFlower() {return Paths.line(point1, point2).constant(point2);}
    public Path OutWestFlowerToInWestFlower() {return Paths.line(point2, point3).tangent();}
    public Path InWestFlowerToOutWestFlower() {return Paths.line(point3, point4).reverseTangent();}
    public Path OutWestFlowerToOutNorthFlower() {return Paths.curve(point4, point5Control1, point5).constant(point5);}
    public Path OutNorthFlowerToInNorthFlower() {return Paths.line(point5, point6).constant(point6);}
    public Path InNorthFlowerToOutNorthFlower() {return Paths.line(point6, point7).reverseTangent();}
    public Path OutNorthFlowerToBottomBox() {return Paths.curve(point7, point8Control1, point8).constant(point8);}
}
