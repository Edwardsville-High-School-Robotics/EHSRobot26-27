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

    public static final Pose redGardenStart = poseFactory.of(24, 9, 180);
    public static final Pose redGardenEnd = poseFactory.of(9, 9, 180);
    public static final Pose westFlowerOut = poseFactory.of(24, 46.5, 180);
    public static final Pose westFlowerIn = poseFactory.of(12, 46.5, 180);
    public static final Pose redFieldToMidCP = poseFactory.of(19.31, 85.13, 180);
    public static final Pose northFlowerOut = poseFactory.of(47, 120, 90);
    public static final Pose northFlowerIn = poseFactory.of(47, 132, 90);

    public static final Pose redTop = northFlowerOut;
    public static final Pose redMiddle = westFlowerOut;
    public static final Pose redBottom = redGardenStart;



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
            if (follower.pose().distance(redTop) < 10)
                return 2;
            if (follower.pose().distance(redMiddle) < 10)
                return 1;
            if (follower.pose().distance(redBottom) < 10)
                return 0;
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
            start = redGardenStart;
            in = redGardenEnd;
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

    private Command BottomToMid()
    {
        if(isRed)
        {
            return follow(follower, Paths.line(redGardenStart, westFlowerOut).constant(westFlowerOut));
        }
        else{
            return follow(follower, Paths.curve(southFlowerOut, blueAudienceToMidCP, eastFlowerOut).linear(southFlowerOut, eastFlowerOut));
        }
    }

    private Command MidToTop()
    {
        if(isRed)
        {
            return follow(follower, Paths.curve(westFlowerOut, redFieldToMidCP, northFlowerOut).linear(westFlowerOut, northFlowerOut));
        }
        else
        {
            return follow(follower, Paths.line(eastFlowerOut, blueGardenStart).constant(blueGardenStart));
        }
    }

    private Command TopToMid()
    {
        if(isRed)
        {
            return follow(follower, Paths.curve(northFlowerOut, redFieldToMidCP, westFlowerOut).linear(westFlowerOut,northFlowerOut));
        }
        else {
            return follow(follower, Paths.line(blueGardenStart, eastFlowerOut).constant(eastFlowerOut));
        }
    }

    private Command MidToBottom()
    {
        if(isRed)
        {
            return follow(follower, Paths.line(westFlowerOut, redGardenStart).constant(redGardenStart));
        }
        else {
            return follow(follower, Paths.curve(eastFlowerOut, blueAudienceToMidCP, southFlowerOut));
        }
    }
    public Command FeedClosest()
    {
        if (isRed)
        {
            return lazy(()->{
                Pose start = follower.pose();
                switch (GetPoint())
                {
                    case 0: // audience
                        if(fullPollen[0])
                            return FeedFromGarden();
                        if(fullPollen[1])
                            return sequential(
                                    BottomToMid(),
                                    FeedFromFlower(westFlowerOut, westFlowerIn)
                            );
                        if(fullPollen[2])
                            return sequential(
                                    BottomToMid(),
                                    MidToTop(),
                                    FeedFromFlower(northFlowerOut, northFlowerIn)
                            );
                    case 1:
                    case 2:
                        if(fullPollen[2])
                            return FeedFromFlower(start, northFlowerIn);
                        if(fullPollen[1])
                            return sequential(
                                    TopToMid(),
                                    FeedFromFlower(westFlowerOut, westFlowerIn)
                            );
                        if(fullPollen[0])
                            return sequential(
                                    TopToMid(),
                                    MidToBottom(),
                                    FeedFromGarden()
                            );
                    default:
                        return null;
                }
            });
        }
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
                                    BottomToMid(),
                                    FeedFromFlower(eastFlowerOut, eastFlowerIn));
                        if (fullPollen[2])
                            return sequential(
                                    BottomToMid(),
                                    MidToTop(),
                                    FeedFromGarden());
                    case 1:

                    case 2:
                        if(fullPollen[2])
                            return FeedFromGarden();
                        if(fullPollen[1])
                            return  sequential(
                                    TopToMid(),
                                    FeedFromFlower(eastFlowerOut,eastFlowerIn));
                        if(fullPollen[0])
                            return sequential(
                                    TopToMid(),
                                    MidToBottom(),
                                    FeedFromGarden());
                    default:
                        return null;
                }
            });
        }
    }
}
