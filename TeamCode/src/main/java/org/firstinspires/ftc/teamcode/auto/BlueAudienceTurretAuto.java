package org.firstinspires.ftc.teamcode.auto;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
public class BlueAudienceTurretAuto {
    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(82, 10, 90);
    public static final Pose point1 = poseFactory.of(94.5, 24, 270);
    public static final Pose point2 = poseFactory.of(94.5, 12, -90);
    public static final Pose point3 = poseFactory.of(94.5, 24, -90);
    public static final Pose point4 = poseFactory.of(120, 94, 0);
    public static final Pose point4Control1 = poseFactory.of(124.6882, 58.8685, 0);
    public static final Pose point5 = poseFactory.of(132, 94, 0);
    public static final Pose point6 = poseFactory.of(120, 94, 0);
    public static final Pose point7 = poseFactory.of(120, 135, 0);
    public static final Pose point8 = poseFactory.of(135, 135, 0);
    public static final Pose point9Start = poseFactory.of(135, 135, 0);
    public static final Pose point9 = poseFactory.of(132, 24, 180);
    public static final Pose point9Control1 = poseFactory.of(83.1752, 80.5962, 0);

    public Path StartToOutSouthFlower() {return Paths.line(start, point1).constant(point1);}
    public Path OutSouthFlowerToInSouthFlower() {return Paths.line(point1, point2).tangent();}
    public Path InSouthFlowerToOutSouthFlower() {return Paths.line(point2, point3).reverseTangent();}
    public Path OutSouthFlowerToOutEastFlower() {return Paths.curve(point3, point4Control1, point4).constant(point4);}
    public Path OutEastFlowerToInEastFlower() {return Paths.line(point4, point5).tangent();}
    public Path InEastFlowerToOutEastFlower() {return Paths.line(point5, point6).reverseTangent();}
    public Path OutEastFlowerToGardenStart() {return Paths.line(point6, point7).constant(point7);}
    public Path GardenStartToGardenEnd() {return Paths.line(point7, point8).tangent();}
    public Path GardenEndToBottomBox() {return Paths.curve(point9Start, point9Control1, point9).linear(point9Start, point9);}
}
