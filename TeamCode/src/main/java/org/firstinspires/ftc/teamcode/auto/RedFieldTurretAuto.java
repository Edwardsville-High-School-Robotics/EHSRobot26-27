//package org.firstinspires.ftc.teamcode.auto;
//
//import static com.pedropathing.api.Paths.*;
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
//import org.firstinspires.ftc.teamcode.systems.Feeder;
//import org.firstinspires.ftc.teamcode.systems.Flowerbar;
//import org.firstinspires.ftc.teamcode.systems.LLSystem;
//import org.firstinspires.ftc.teamcode.systems.Turret;
//
//public class RedFieldTurretAuto {
//
//    public static final PoseFactory poseFactory = PoseFactory.degrees();
//
//    public static final Pose start = poseFactory.of(62, 134, 90);
//    public static final Pose point1Control1 = poseFactory.of(64, 120, 90);
//    public static final Pose point1 = poseFactory.of(46.5, 120, 270);
//    public static final Pose point2 = poseFactory.of(46.5, 132, 90);
//    public static final Pose point3 = poseFactory.of(46.5, 120, 90);
//    public static final Pose point4 = poseFactory.of(24, 46.5, 180);
//    public static final Pose point4Control1 = poseFactory.of(19.31, 85.13, 0);
//    public static final Pose point5 = poseFactory.of(12, 46.5, 180);
//    public static final Pose point6 = poseFactory.of(24, 46.5, 180);
//    public static final Pose point7 = poseFactory.of(24, 9, 180);
//    public static final Pose point8 = poseFactory.of(9, 9, 180);
//    public static final Pose point9Start = poseFactory.of(9, 9, 180);
//    public static final Pose point9 = poseFactory.of(12, 120, 180);
//    public static final Pose point9Control1 = poseFactory.of(60.82, 63.4, 0);
//    public static Command autoRoutine(Follower follower, Turret turret, Feeder feeder, Flowerbar bar, LLSystem llsystem, AutoMode mode) {
//        Command shoot = turret.GetCommand(follower, llsystem, HiveType.RED_AUDIENCE);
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
//                endCommand = sequential(follow(follower, StartToOutNorthFlower()), follow(follower, OutNorthFlowerToBox()));
//                break;
//            case STAY_ON_SIDE:
//                endCommand = sequential(
//                        follow(follower, StartToOutNorthFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutNorthFlowerToInNorthFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InNorthFlowerToOutNorthFlower()),
//                        barup,
//                        follow(follower, OutNorthFlowerToBox())
//                );
//                break;
//            case FULL:
//                endCommand = sequential(
//
//                        follow(follower, StartToOutNorthFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutNorthFlowerToInNorthFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InNorthFlowerToOutNorthFlower()),
//                        barup,
//                        follow(follower, OutNorthFlowerToOutWestFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutWestFlowerToInWestFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InWestFlowerToOutWestFlower()),
//                        barup,
//                        follow(follower, OutWestFlowerToGardenStart()),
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
//    public static Path StartToOutNorthFlower() {return curve(start, point1Control1, point1).constant(point1);}
//    public static Path OutNorthFlowerToBox() { return Paths.line(point1, point8).constant(point8); }
//    public static Path OutNorthFlowerToInNorthFlower() {return Paths.line(point1, point2).tangent();}
//    public static Path InNorthFlowerToOutNorthFlower() {return Paths.line(point2, point3).reverseTangent();}
//    public static Path OutNorthFlowerToOutWestFlower() {return Paths.curve(point3, point4Control1, point4).constant(point4);}
//    public static Path OutWestFlowerToInWestFlower() {return Paths.line(point4, point5).tangent();}
//    public static Path InWestFlowerToOutWestFlower() {return Paths.line(point5, point6).reverseTangent();}
//    public static Path OutWestFlowerToGardenStart() {return Paths.line(point6, point7).constant(point7);}
//    public static Path GardenStartToGardenEnd() {return Paths.line(point7, point8).tangent();}
//    public static Path GardenEndToBottomBox() {return Paths.curve(point9Start, point9Control1, point9).linear(point9Start, point9);}
//}
