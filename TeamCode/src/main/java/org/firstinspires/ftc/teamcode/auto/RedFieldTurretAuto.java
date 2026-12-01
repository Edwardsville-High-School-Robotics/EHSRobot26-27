package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class RedFieldTurretAuto {

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(62, 134, 90);
    public static final Pose point1 = poseFactory.of(46.5, 120, 270);
    public static final Pose point2 = poseFactory.of(46.5, 132, 90);
    public static final Pose point3 = poseFactory.of(46.5, 120, 90);
    public static final Pose point4 = poseFactory.of(24, 46.5, 180);
    public static final Pose point4Control1 = poseFactory.of(19.31, 85.13, 0);
    public static final Pose point5 = poseFactory.of(12, 46.5, 180);
    public static final Pose point6 = poseFactory.of(24, 46.5, 180);
    public static final Pose point7 = poseFactory.of(24, 9, 180);
    public static final Pose point8 = poseFactory.of(9, 9, 180);
    public static final Pose point9Start = poseFactory.of(9, 9, 180);
    public static final Pose point9 = poseFactory.of(12, 120, 180);
    public static final Pose point9Control1 = poseFactory.of(60.82, 63.4, 0);

    public Path StartToOutNorthFlower() {return Paths.line(start, point1).constant(point1);}
    public Path OutNorthFlowerToInNorthFlower() {return Paths.line(point1, point2).tangent();}
    public Path InNorthFlowerToOutNorthFlower() {return Paths.line(point2, point3).reverseTangent();}
    public Path OutNorthFlowerToOutWestFlower() {return Paths.curve(point3, point4Control1, point4).constant(point4);}
    public Path OutWestFlowerToInWestFlower() {return Paths.line(point4, point5).tangent();}
    public Path InWestFlowerToOutWestFlower() {return Paths.line(point5, point6).reverseTangent();}
    public Path OutWestFlowerToGardenStart() {return Paths.line(point6, point7).constant(point7);}
    public Path GardenStartToGardenEnd() {return Paths.line(point7, point8).tangent();}
    public Path GardenEndToBottomBox() {return Paths.curve(point9Start, point9Control1, point9).linear(point9Start, point9);}
}
