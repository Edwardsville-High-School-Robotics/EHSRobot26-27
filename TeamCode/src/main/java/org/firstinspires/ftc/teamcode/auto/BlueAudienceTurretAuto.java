//package org.firstinspires.ftc.teamcode.auto;
//import static com.pedropathing.api.Paths.curve;
//import static com.pedropathing.ivy.commands.Commands.waitMs;
//import static com.pedropathing.ivy.groups.Groups.sequential;
//import static com.pedropathing.ivy.pedro.PedroCommands.follow;
//
//import com.pedropathing.api.Paths;
//
//import com.pedropathing.api.PoseFactory;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.ivy.Command;
//import com.pedropathing.math.Pose;
//import com.pedropathing.paths.Path;
//
//import org.firstinspires.ftc.teamcode.common.HiveType;
//import org.firstinspires.ftc.teamcode.pedro.Constants;
//import org.firstinspires.ftc.teamcode.systems.Feeder;
//import org.firstinspires.ftc.teamcode.systems.Flowerbar;
//import org.firstinspires.ftc.teamcode.systems.LLSystem;
//import org.firstinspires.ftc.teamcode.systems.Turret;
//
//public class BlueAudienceTurretAuto {
//    public static final PoseFactory poseFactory = PoseFactory.degrees();
//
//    public static final Pose start = poseFactory.of(82, 10, 90);
//    public static final Pose point1Control1 = poseFactory.of(80, 24, 0);
//    public static final Pose point1 = poseFactory.of(94.5, 24, 270);
//    public static final Pose point2 = poseFactory.of(94.5, 12, -90);
//    public static final Pose point3 = poseFactory.of(94.5, 24, -90);
//    public static final Pose point4 = poseFactory.of(120, 94, 0);
//    public static final Pose point4Control1 = poseFactory.of(124.6882, 58.8685, 0);
//    public static final Pose point5 = poseFactory.of(132, 94, 0);
//    public static final Pose point6 = poseFactory.of(120, 94, 0);
//    public static final Pose point7 = poseFactory.of(120, 135, 0);
//    public static final Pose point8 = poseFactory.of(135, 135, 0);
//    public static final Pose point9Start = poseFactory.of(135, 135, 0);
//    public static final Pose point9 = poseFactory.of(132, 24, 180);
//    public static final Pose point9Control1 = poseFactory.of(83.1752, 80.5962, 0);
//
//
//    public static Command autoRoutine(Follower follower, Turret turret, Feeder feeder, Flowerbar bar, LLSystem llsystem, AutoMode mode) {
//        Command shoot = turret.FireCommand();
//        Command startFeeding = Command.build().setStart(feeder::StartFeeding).setDone(() -> {
//            return true;
//        });
//        Command stopFeeding = Command.build().setStart(feeder::StopFeeding).setDone(() -> {
//            return true;
//        });
//
//        Command bardown = Command.build().setStart(bar::LowerArmbar).setDone(() -> {
//            return true;
//        });
//        Command barup = Command.build().setStart(bar::RaiseArmbar).setDone(() -> {
//            return true;
//        });
//
//        Command endCommand;
//
//        switch (mode)
//        {
//            case START_TO_BOX:
//                endCommand = sequential(follow(follower, StartToOutSouthFlower()), follow(follower, OutSouthFlowerToBox()));
//                break;
//            case STAY_ON_SIDE:
//                endCommand = sequential(
//                        follow(follower, StartToOutSouthFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutSouthFlowerToInSouthFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InSouthFlowerToOutSouthFlower()),
//                        barup,
//                        follow(follower, OutSouthFlowerToBox())
//                );
//                break;
//            case FULL:
//                endCommand = sequential(
//
//                        follow(follower, StartToOutSouthFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutSouthFlowerToInSouthFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InSouthFlowerToOutSouthFlower()),
//                        barup,
//                        follow(follower, OutSouthFlowerToOutEastFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutEastFlowerToInEastFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InEastFlowerToOutEastFlower()),
//                        barup,
//                        follow(follower, OutEastFlowerToGardenStart()),
//                        shoot,
//                        startFeeding,
//                        follow(follower, GardenStartToGardenEnd()),
//                        stopFeeding,
//                        shoot,
//                        follow(follower, GardenEndToBottomBox())
//                );
//                break;
//            default:
//                endCommand = Command.build();
//        }
//
//        return sequential(shoot, endCommand);
//    }
//
//    public static Path StartToOutSouthFlower() {return curve(start, point1Control1, point1).constant(point1);}
//    public static Path OutSouthFlowerToBox() { return Paths.line(point1, point8).constant(point8); }
//    public static Path OutSouthFlowerToInSouthFlower() {return Paths.line(point1, point2).tangent();}
//    public static Path InSouthFlowerToOutSouthFlower() {return Paths.line(point2, point3).reverseTangent();}
//    public static Path OutSouthFlowerToOutEastFlower() {return curve(point3, point4Control1, point4).constant(point4);}
//    public static Path OutEastFlowerToInEastFlower() {return Paths.line(point4, point5).tangent();}
//    public static Path InEastFlowerToOutEastFlower() {return Paths.line(point5, point6).reverseTangent();}
//    public static Path OutEastFlowerToGardenStart() {return Paths.line(point6, point7).constant(point7);}
//    public static Path GardenStartToGardenEnd() {return Paths.line(point7, point8).tangent().with(Constants.foresightConfig.maxPathSpeed.at(10.0));}
//    public static Path GardenEndToBottomBox() {return curve(point9Start, point9Control1, point9).linear(point9Start, point9);}
//}
