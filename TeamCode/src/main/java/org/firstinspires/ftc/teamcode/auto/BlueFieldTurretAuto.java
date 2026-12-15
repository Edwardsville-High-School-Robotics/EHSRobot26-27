//package org.firstinspires.ftc.teamcode.auto;
//
//import static com.pedropathing.api.Paths.*;
//import static com.pedropathing.ivy.commands.Commands.conditional;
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
//public class BlueFieldTurretAuto {
//
//    public static final PoseFactory poseFactory = PoseFactory.degrees();
//
//    public static final Pose start = poseFactory.of(80, 132, 0);
//    public static final Pose point1 = poseFactory.of(132, 132, 0);
//    public static final Pose point2 = poseFactory.of(120, 94, 0);
//    public static final Pose point3 = poseFactory.of(132, 94, 0);
//    public static final Pose point4 = poseFactory.of(120, 94, 0);
//    public static final Pose point5 = poseFactory.of(95, 24, 270);
//    public static final Pose point5Control1 = poseFactory.of(111.4897, 35.7357, 0);
//    public static final Pose point6 = poseFactory.of(95, 12, 270);
//    public static final Pose point7 = poseFactory.of(95, 24, -90);
//    public static final Pose point8 = poseFactory.of(132, 46, 180);
//    public static final Pose point8Control1 = poseFactory.of(96.4147, 38.9626, 0);
//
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
//                endCommand = sequential(follow(follower, StartToOutEastFlower()), follow(follower, OutEastFlowerToBox()));
//                break;
//            case STAY_ON_SIDE:
//                endCommand = sequential(
//
//                        startFeeding,
//                        follow(follower, StartToGarden()),
//                        stopFeeding,
//                        shoot,
//                        follow(follower, GardenToOutEastFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutEastFlowerToInEastFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InEastFlowerToOutEastFlower()),
//                        barup,
//                        follow(follower, OutEastFlowerToBox())
//                );
//                break;
//            case FULL:
//                endCommand = sequential(
//
//                        /*
//                        navigator.feed(GARDEN),
//                        navigator.goToUpHive(),
//                        shoot,
//                        navigator.feed(CLOSEST_FLOWER),
//                        navigator.goToUpHive(),
//                        shoot,
//                        navigator.feed(CLOSEST_FLOWER),
//                        navigator.goToUpHive(),
//                        shoot
//                        */
//                        startFeeding,
//                        follow(follower, StartToGarden()),
//                        stopFeeding,
//                        conditional(llsystem.IsHiveUp(HiveType.BLUE_FIELD), shoot, null),
//                        follow(follower, GardenToOutEastFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutEastFlowerToInEastFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InEastFlowerToOutEastFlower()),
//                        barup,
//                        follow(follower, OutEastFlowerToOutSouthFlower()),
//                        shoot,
//                        bardown,
//                        follow(follower, OutSouthFlowerToInSouthFlower()),
//                        startFeeding,
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InSouthFlowerToOutSouthFlower()),
//                        shoot,
//                        follow(follower, OutSouthFlowerToTopBox())
//                );
//                break;
//            default:
//                endCommand = Command.build();
//        }
//
//        return sequential(shoot, endCommand);
//    }
//
//    public static Path StartToGarden() {
//        return Paths.line(start, point1).constant(point1);
//    }
//
//    public static Path GardenToOutEastFlower() {
//        return Paths.line(point1, point2).constant(point2);
//    }
//
//    public static Path StartToOutEastFlower()
//    {
//        return Paths.line(start, point2).constant(point2);
//    }
//
//    public static Path OutEastFlowerToInEastFlower() {
//        return Paths.line(point2, point3).tangent();
//    }
//
//    public static Path InEastFlowerToOutEastFlower() {
//        return Paths.line(point3, point4).reverseTangent();
//    }
//
//    public static Path OutEastFlowerToBox()
//    {
//        return Paths.line(point4, point8).constant(point8);
//    }
//    public static Path OutEastFlowerToOutSouthFlower() {
//        return Paths.curve(point4, point5Control1, point5).constant(point5);
//    }
//
//    public static Path OutSouthFlowerToInSouthFlower() {
//        return Paths.line(point5, point6).constant(point6);
//    }
//
//    public static Path InSouthFlowerToOutSouthFlower() {
//        return Paths.line(point6, point7).reverseTangent();
//    }
//
//    public static Path OutSouthFlowerToTopBox() {
//        return Paths.curve(point7, point8Control1, point8).constant(point8);
//    }
//}
