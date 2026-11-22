package org.firstinspires.ftc.teamcode.auto;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.behaviors.EndCondition;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static java.util.concurrent.locks.LockSupport.park;

import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;

import org.firstinspires.ftc.teamcode.common.Ballistics;
import org.firstinspires.ftc.teamcode.common.Coordinate3D;
import org.firstinspires.ftc.teamcode.common.FireInfo;
import org.firstinspires.ftc.teamcode.common.HiveType;
import org.firstinspires.ftc.teamcode.systems.Feeder;
import org.firstinspires.ftc.teamcode.systems.LLSystem;
import org.firstinspires.ftc.teamcode.systems.Shooter;

public class RedFieldAuto {

    private static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(61.1754, 133.8562, 270);
    public static final Pose point1 = poseFactory.of(61.1754, 121.8562, 270);
    private static final Pose path2 = poseFactory.of(15, 120.1985, 0);
    private static final Pose path1Control1 = poseFactory.of(69.0922, 115.2381, 0);
    public static Path path1() {
        return Paths.line(start, point1).linear(start, point1);
    }
    public static Path path2() {
        return Paths.line(point1, path2).linear(point1, path2);
    }
    public static Command autoRoutine(Follower follower, Shooter shooter, Feeder feeder, LLSystem llSystem) {
        Command aim = shooter.GetCommand(follower, llSystem, HiveType.RED_FIELD);
        Command spinupCommand = shooter.SpinUpCommand(follower, llSystem, HiveType.RED_FIELD);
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
                                            return llSystem.IsHiveUp(HiveType.RED_FIELD);
                                        }),
                                        shoot),
                                waitMs(20000)
                        ),
                        follow(follower, path2())
                )
        );
    }
}
