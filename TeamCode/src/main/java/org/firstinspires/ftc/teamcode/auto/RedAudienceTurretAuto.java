//package org.firstinspires.ftc.teamcode.auto;
//
//import static com.pedropathing.ivy.commands.Commands.waitMs;
//import static com.pedropathing.ivy.groups.Groups.sequential;
//import static com.pedropathing.ivy.pedro.PedroCommands.follow;
//
//import com.pedropathing.algorithm.Foresight;
//import com.pedropathing.algorithm.ForesightConfig;
//import com.pedropathing.api.Paths;
//import com.pedropathing.api.PoseFactory;
//import com.pedropathing.follower.Follower;
//import com.pedropathing.ivy.Command;
//import com.pedropathing.math.Pose;
//import com.pedropathing.paths.Path;
//
//import org.firstinspires.ftc.teamcode.common.HiveType;
//import org.firstinspires.ftc.teamcode.pedro.Constants;
//import org.firstinspires.ftc.teamcode.pedro.procedures.ForesightTuner;
//import org.firstinspires.ftc.teamcode.systems.Feeder;
//import org.firstinspires.ftc.teamcode.systems.Flowerbar;
//import org.firstinspires.ftc.teamcode.systems.LLSystem;
//import org.firstinspires.ftc.teamcode.systems.Shooter;
//import org.firstinspires.ftc.teamcode.systems.Turret;
//
//public class RedAudienceTurretAuto {
//    public static final PoseFactory poseFactory = PoseFactory.degrees();
//
//    public static final Pose start = poseFactory.of(60, 10, 180);
//    public static final Pose point1 = poseFactory.of(10, 10, 180);
//    public static final Pose point2 = poseFactory.of(24, 48, 180);
//    public static final Pose point3 = poseFactory.of(12, 48, 180);
//    public static final Pose point4 = poseFactory.of(24, 48, 180);
//    public static final Pose point5 = poseFactory.of(47, 120, 90);
//    public static final Pose point5Control1 = poseFactory.of(30.0119, 75.4653, 0);
//    public static final Pose point6 = poseFactory.of(47, 132, 90);
//    public static final Pose point7 = poseFactory.of(47, 120, 90);
//    public static final Pose point8 = poseFactory.of(12, 96, 0);
//    public static final Pose point8Control1 = poseFactory.of(40.8626, 93.4587, 0);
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
//                endCommand = sequential(follow(follower, StartToOutWestFlower()), follow(follower, OutWestFlowerToBox()));
//                break;
//            case STAY_ON_SIDE:
//                endCommand = sequential(
//
//                        startFeeding,
//                        follow(follower, StartToGarden()),
//                        stopFeeding,
//                        shoot,
//                        follow(follower, GardenToOutWestFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutWestFlowerToInWestFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InWestFlowerToOutWestFlower()),
//                        barup,
//                        follow(follower, OutWestFlowerToBox())
//                    );
//                break;
//            case FULL:
//                endCommand = sequential(
//
//                        startFeeding,
//                        follow(follower, StartToGarden()),
//                        stopFeeding,
//                        shoot,
//                        follow(follower, GardenToOutWestFlower()),
//                        bardown,
//                        startFeeding,
//                        follow(follower, OutWestFlowerToInWestFlower()),
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InWestFlowerToOutWestFlower()),
//                        barup,
//                        follow(follower, OutWestFlowerToOutNorthFlower()),
//                        shoot,
//                        bardown,
//                        follow(follower, OutNorthFlowerToInNorthFlower()),
//                        startFeeding,
//                        waitMs(3000),
//                        stopFeeding,
//                        follow(follower, InNorthFlowerToOutNorthFlower()),
//                        shoot,
//                        follow(follower, OutNorthFlowerToBottomBox())
//                );
//                break;
//            default:
//                endCommand = Command.build();
//        }
//
//        return sequential(shoot, endCommand);
//    }
//
//    public static Path StartToGarden() {return Paths.line(start, point1).constant(point1).with(Constants.foresightConfig.maxPathSpeed.at(10.0));}
//    public static Path StartToOutWestFlower() { return Paths.line(start, point2).constant(point2); }
//    public static Path OutWestFlowerToBox() { return Paths.line(point2, point8).constant(point8); }
//    public static Path GardenToOutWestFlower() {return Paths.line(point1, point2).constant(point2);}
//    public static Path OutWestFlowerToInWestFlower() {return Paths.line(point2, point3).tangent();}
//    public static Path InWestFlowerToOutWestFlower() {return Paths.line(point3, point4).reverseTangent();}
//    public static Path OutWestFlowerToOutNorthFlower() {return Paths.curve(point4, point5Control1, point5).constant(point5);}
//    public static Path OutNorthFlowerToInNorthFlower() {return Paths.line(point5, point6).constant(point6);}
//    public static Path InNorthFlowerToOutNorthFlower() {return Paths.line(point6, point7).reverseTangent();}
//    public static Path OutNorthFlowerToBottomBox() {return Paths.curve(point7, point8Control1, point8).constant(point8);}
//}
