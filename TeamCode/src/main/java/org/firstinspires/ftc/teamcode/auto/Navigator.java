package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.systems.Feeder;
import org.firstinspires.ftc.teamcode.systems.Flowerbar;

public class Navigator {

    public static final PoseFactory poseFactory = PoseFactory.degrees();

    public static final Pose blueGardenStart = poseFactory.of(120, 135, 0);
    public static final Pose blueGardenEnd = poseFactory.of(135, 135, 0);
    public static final Pose eastFlowerOut = poseFactory.of(120, 94, 0);
    public static final Pose eastFlowerIn = poseFactory.of(132, 94, 0);
    public static final Pose blueAudienceToMidCP = poseFactory.of(111.49, 35.74, 0);
    public static final Pose southFlowerOut = poseFactory.of(94.5, 24, 270);
    public static final Pose southFlowerIn = poseFactory.of(94.5, 12, -90);

    public static final Pose blueTop = blueGardenStart;
    public static final Pose blueMiddle = eastFlowerOut;
    public static final Pose blueBottom = southFlowerOut;



    private boolean isRed;
    private Follower follower;
    private Flowerbar flowerbar;
    private Feeder feeder;


    boolean[] fullPollen; // audience, middle, field

    Navigator(Follower follower, Flowerbar flowerbar, Feeder feeder, boolean isRed)
    {
        this.follower = follower;
        this.feeder = feeder;
        this.flowerbar = flowerbar;
        this.isRed = isRed;

        fullPollen = new boolean[]{true, true, true};
    }


    // 0 = audience
    // 1 = middle
    // 2 = field
    // -1 = invalid
    private int GetPoint()
    {
        if (!isRed)
        {
            if (follower.pose().distance(blueTop) < 10)
                return 2;
            if (follower.pose().distance(blueMiddle) < 10)
                return 1;
            if (follower.pose().distance(blueBottom) < 10)
                return 0;
        }
        else
        {

        }
        return -1;
    }

    private Command FeedFromFlower(Pose start, Pose in)
    {
        return sequential(
                flowerbar.LowerBarCommand(),
                feeder.StartFeedingCommand(),
                follow(follower, Paths.line(start, in).constant(in)),
                waitMs(3000),
                follow(follower, Paths.line(in, start).constant(in)),
                feeder.StopFeedingCommand(),
                flowerbar.RaiseBarCommand());
    }

    private Command FeedFromGarden()
    {
        Pose start, in;
        if (isRed)
        {

        }
        else
        {
            start = blueGardenStart;
            in = blueGardenEnd;
        }
        return sequential(
                feeder.StartFeedingCommand(),
                follow(follower, Paths.line(start, in).constant(in).with(Constants.foresightConfig.maxVelocityConstraint.at(10.0))),
                feeder.StopFeedingCommand(),
                follow(follower, Paths.line(in, start).constant(in)));
    }
    public Command FeedClosest()
    {
        if (isRed)
        {}
        else
        {
            return lazy(()->{
                Pose start = follower.pose();
                switch (GetPoint()) {
                    case 0: // audience
                        if (fullPollen[0])
                            return FeedFromFlower(start, southFlowerIn);
                        if (fullPollen[1])
                            return sequential(
                                    follow(follower, Paths.curve(start, blueAudienceToMidCP, eastFlowerOut).linear(start, eastFlowerOut)),
                                    FeedFromFlower(eastFlowerOut, eastFlowerIn));
                        if (fullPollen[2])
                            return sequential(
                                    follow(follower, Paths.curve(start, blueAudienceToMidCP, eastFlowerOut).linear(start, blueGardenStart)),
                                    follow(follower, Paths.line(eastFlowerOut, blueGardenStart).constant(blueGardenStart)),

                            )
                    case 1:

                    case 2:

                }
            })
        }
    }
}
