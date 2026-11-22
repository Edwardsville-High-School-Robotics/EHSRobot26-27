package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import static java.util.concurrent.locks.LockSupport.park;

import com.pedropathing.api.Paths;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.behaviors.EndCondition;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;

import org.firstinspires.ftc.teamcode.common.Ballistics;
import org.firstinspires.ftc.teamcode.common.Coordinate3D;
import org.firstinspires.ftc.teamcode.common.FireInfo;
import org.firstinspires.ftc.teamcode.common.HiveType;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.systems.Feeder;
import org.firstinspires.ftc.teamcode.systems.LLSystem;
import org.firstinspires.ftc.teamcode.systems.Shooter;

public class RedAudienceAuto {

    private static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose start = poseFactory.of(59.064, 12, 90);
    public static final Pose point1 = poseFactory.of(59.064, 24, 90);
    public static final Pose point2 = poseFactory.of(10.6143, 94.2851, 0);
    public static final Pose point1Control1 = poseFactory.of(20.9593, 42.246, 0);
    public static final Pose point2Control1 = poseFactory.of(24.7903, 34.5605, 0);
    public static Path path1(){
        return Paths.line(start, point1).linear(start, point1);
    }
    public static Path path2() {
        return Paths.curve(point1, point2Control1, point2).linear(point1, point2);
    }

    public static Command autoRoutine(Follower follower, Shooter shooter, Feeder feeder, LLSystem llSystem) {
        Command aim = shooter.GetCommand(follower, llSystem, HiveType.RED_AUDIENCE);
        Command spinupCommand = shooter.SpinUpCommand(follower, llSystem, HiveType.RED_AUDIENCE);
        Command startFeeding = Command.build().setStart(feeder::StartFeeding).setDone(()->{return true;});
        Command stopFeeding = Command.build().setStart(feeder::StopFeeding).setDone(()->{return true;});
        Command llTask = Command.build().setExecute(llSystem::Detect).setDone(() -> {
            return false;
        });
        Command shoot = sequential(spinupCommand, startFeeding, aim).setEnd((EndCondition cond)->{feeder.StopFeeding();});

        return race(llTask,sequential(
                follow(follower, path1()),
                shoot,
                follow(follower, path2())
        ));
    }
}