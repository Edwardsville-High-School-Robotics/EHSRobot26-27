package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.common.Ballistics;
import org.firstinspires.ftc.teamcode.common.Coordinate3D;
import org.firstinspires.ftc.teamcode.common.FireInfo;
import org.firstinspires.ftc.teamcode.common.HiveType;
import org.firstinspires.ftc.teamcode.systems.Feeder;
import org.firstinspires.ftc.teamcode.systems.LLSystem;
import org.firstinspires.ftc.teamcode.systems.Shooter;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.behaviors.EndCondition;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

public class BlueAudienceAuto {
    private static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(80, 12, 90);
    public static final Pose path1 = poseFactory.of(125, 20, 180);
   // private static final Pose path1Control1 = poseFactory.of(80, 34, 0);
   // private final Pose start = poseFactory.of(80, 12, 90);
   public static final Pose point1 = poseFactory.of(80, 24, 90);
    //private final Pose point2Start = poseFactory.of(80, 24, 90);
    public static final Pose point2 = poseFactory.of(125, 20, 180);

   // public static Path path1() {
     //   return Paths.curve(start, path1Control1, path1).linear(start, path1);
    //}
   public static Path path1() {
       return Paths.line(start, point1).constant(point1);
   }

    public static Path path2() {
        return Paths.line(point1, point2).linear(point1, point2);
    }
    public static Command autoRoutine(Follower follower, Shooter shooter, Feeder feeder, LLSystem llSystem) {
        Command aim = shooter.GetCommand(follower, llSystem, HiveType.BLUE_AUDIENCE);
        Command spinupCommand = shooter.SpinUpCommand(follower, llSystem, HiveType.BLUE_AUDIENCE);
        Command startFeeding = Command.build().setStart(feeder::StartFeeding).setDone(() -> {
            return true;
        });
        Command stopFeeding = Command.build().setStart(feeder::StopFeeding).setDone(() -> {
            return true;
        });
        Command llTask = Command.build().setExecute(llSystem::Detect).setDone(() -> {
            return false;
        });

        Command shoot = sequential(spinupCommand, startFeeding, aim).setEnd((EndCondition cond)->{feeder.StopFeeding();});

        return race(
                llTask,
                sequential(
                        // shoot
                        follow(follower, path1()),
                        race(
                                sequential(
                                        waitUntil(() -> {
                                            return llSystem.IsHiveUp(HiveType.BLUE_AUDIENCE);
                                        }),
                                        shoot),
                                waitMs(20000)
                        ),
                        follow(follower, path2())
                )
        );
    }
}
