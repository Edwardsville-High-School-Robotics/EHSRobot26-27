package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.commands.Commands.waitUntil;
import static com.pedropathing.ivy.groups.Groups.race;
import static com.pedropathing.ivy.groups.Groups.repeat;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.common.HiveType;
import org.firstinspires.ftc.teamcode.systems.LLSystem;
import org.firstinspires.ftc.teamcode.systems.Shooter;
import org.firstinspires.ftc.teamcode.systems.Turret;

public class TurretAutoRoutine {
    private static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose redFieldStart = poseFactory.of(62, 134, 90);
    public static final Pose redAudienceStart = poseFactory.of(60, 10, 180);
    public static final Pose blueFieldStart = poseFactory.of(80, 132, 0);
    public static final Pose blueAudienceStart = poseFactory.of(82, 10, 90);

    public static Command ShootWaitCommand(Turret turret, LLSystem llsystem, HiveType hType)
    {
        return race(
                waitMs(20000),
                sequential(waitUntil(() -> {
                            return llsystem.IsHiveUp(hType);
                        }),
                        turret.ShootCommand()));
    }

    public static Command StartToBox(Turret turret, LLSystem llsystem, Navigator nav, HiveType hType)
    {
        return sequential(
                nav.StartToClosestPoint(),
                ShootWaitCommand(turret, llsystem, hType),
                nav.GoToBox()
        );
    }

    public static Command StayOnSide(Turret turret, LLSystem llsystem, Navigator nav, HiveType hType)
    {
        return sequential(
                race(
                    waitMs(20000),
                    sequential(
                        nav.StartToClosestPoint(),
                        ShootWaitCommand(turret, llsystem, hType),
                        nav.FeedClosest(),
                        nav.GoToHive(hType),
                        ShootWaitCommand(turret, llsystem, hType))
                ),
                nav.GoToBox());
    }

    public static Command Full(Turret turret, Navigator nav)
    {
        return sequential(
                race(
                        waitMs(25000),
                        sequential(
                            nav.StartToClosestPoint(),
                            repeat(
                                sequential(
                                    nav.GoToUpHive(),
                                    turret.ShootCommand(),
                                    nav.FeedClosest()
                                ),
                                    3 // repeat this 3 times cause we have 3 sources of pollen.
                            )
                        )
                ),
                nav.GoToBox()
        );
    }
}
