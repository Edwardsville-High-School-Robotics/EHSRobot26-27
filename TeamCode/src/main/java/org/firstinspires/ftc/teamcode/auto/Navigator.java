package org.firstinspires.ftc.teamcode.auto;

import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.lazy;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.ivy.Command;
import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.common.HiveType;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.systems.Feeder;
import org.firstinspires.ftc.teamcode.systems.Flowerbar;
import org.firstinspires.ftc.teamcode.systems.LLSystem;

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

    public static final Pose blueBoxBottom =  poseFactory.of(132, 24, 180);
    public static final Pose blueBoxTop = poseFactory.of(132, 46, 180);
    public static final Pose redBoxBottom =  poseFactory.of(12, 96, 0);
    public static final Pose redBoxTop =  poseFactory.of(12, 120, 180);


    private boolean isRed, isTop;
    private Follower follower;
    private Flowerbar flowerbar;
    private Feeder feeder;
    private LLSystem llsystem;


    boolean[] fullPollen; // audience, middle, field

    public Navigator(Follower follower, Flowerbar flowerbar, Feeder feeder, LLSystem llsystem, boolean isRed, boolean isTop)
    {
        this.follower = follower;
        this.feeder = feeder;
        this.flowerbar = flowerbar;
        this.isRed = isRed;
        this.llsystem = llsystem;
        this.isTop = isTop;

        fullPollen = new boolean[]{true, true, true};
    }


    private int GetClosestPoint()
    {
        double bottom, middle, top;
        if (isRed)
        {
            bottom = follower.pose().distance(redBottom);
            middle = follower.pose().distance(redMiddle);
            top = follower.pose().distance(redTop);
        } else {
            bottom = follower.pose().distance(blueBottom);
            middle = follower.pose().distance(blueMiddle);
            top = follower.pose().distance(blueTop);
        }

        if (bottom < top && bottom < middle)
        {
            return 0;
        } else if (top < bottom && top < middle) {
            return 2;
        } else {
            return 0;
        }
    }

    public Command StartToClosestPoint()
    {
        return lazy(()->{
            int closest = GetClosestPoint();
            Pose start = follower.pose();
            switch (closest)
            {

                case 0:
                    if (isRed)
                    {
                        return follow(follower, Paths.line(start, redBottom).constant(redBottom));
                    } else {
                        return follow(follower, Paths.curve(start, poseFactory.of(80, 24, 0), blueBottom).linear(start, blueBottom));
                    }
                case 2:
                    if (isRed)
                    {
                        return follow(follower, Paths.curve(start, poseFactory.of(64, 120, 90), redTop).linear(start, redTop));
                    } else {
                        return follow(follower, Paths.line(start, blueTop).constant(blueTop));
                    }
                default:
                    return instant(()->{});
            }
        });
    }

    // 0 = audience|bottom
    // 1 = middle
    // 2 = field|top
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

    public Command FeedFromFlower(Pose start, Pose in)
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

    public Command FeedFromGarden()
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

    public Command BottomToMid()
    {
        if(isRed)
        {
            return follow(follower, Paths.line(redGardenStart, westFlowerOut).constant(westFlowerOut));
        }
        else{
            return follow(follower, Paths.curve(southFlowerOut, blueAudienceToMidCP, eastFlowerOut).linear(southFlowerOut, eastFlowerOut));
        }
    }

    public Command MidToTop()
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

    public Command TopToMid()
    {
        if(isRed)
        {
            return follow(follower, Paths.curve(northFlowerOut, redFieldToMidCP, westFlowerOut).linear(northFlowerOut, westFlowerOut));
        }
        else {
            return follow(follower, Paths.line(blueGardenStart, eastFlowerOut).constant(eastFlowerOut));
        }
    }

    public Command MidToBottom()
    {
        if(isRed)
        {
            return follow(follower, Paths.line(westFlowerOut, redGardenStart).constant(redGardenStart));
        }
        else {
            return follow(follower, Paths.curve(eastFlowerOut, blueAudienceToMidCP, southFlowerOut).constant(southFlowerOut));
        }
    }

    public Command GoToBox()
    {
        return lazy(()->{

            Pose dest;
            if (isTop)
                dest = isRed ? redBoxTop : blueBoxTop;
            else
                dest = isRed ? redBoxBottom : blueBoxBottom;
            return follow(follower, Paths.line(follower.pose(), dest).constant(dest));
        });
    }

    public Command FeedClosest()
    {
        if (isRed)
        {
            return lazy(()->{
                Pose start = follower.pose();
                switch (GetPoint()) {
                    case 0: // audience
                        if (fullPollen[0]) {
                            fullPollen[0] = false;
                            return FeedFromGarden();
                        }
                        if (fullPollen[1]) {
                            fullPollen[1] = false;
                            return sequential(
                                    BottomToMid(),
                                    FeedFromFlower(westFlowerOut, westFlowerIn)
                            );
                        }
                        if (fullPollen[2]) {
                            fullPollen[2] = false;
                            return sequential(
                                    BottomToMid(),
                                    MidToTop(),
                                    FeedFromFlower(northFlowerOut, northFlowerIn)
                            );
                        }
                        return GoToBox();

                    case 1:
                        if (fullPollen[1]) {
                            fullPollen[1] = false;
                            return FeedFromFlower(start, westFlowerIn);
                        }
                        if (fullPollen[0])
                        {
                            fullPollen[0] = false;
                            return sequential(MidToBottom(), FeedFromGarden());
                        }
                        if (fullPollen[2])
                        {
                            fullPollen[2] = false;
                            return sequential(MidToTop(), FeedFromFlower(northFlowerOut, northFlowerIn));
                        }
                        return GoToBox();

                    case 2:
                        if(fullPollen[2]) {
                            fullPollen[2] = false;
                            return FeedFromFlower(start, northFlowerIn);
                        }
                        if(fullPollen[1]) {
                            fullPollen[1] = false;
                            return sequential(
                                    TopToMid(),
                                    FeedFromFlower(westFlowerOut, westFlowerIn)
                            );
                        }
                        if(fullPollen[0]) {
                            fullPollen[0] = false;
                            return sequential(
                                    TopToMid(),
                                    MidToBottom(),
                                    FeedFromGarden()
                            );
                        }
                        return GoToBox();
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
                        if (fullPollen[0]) {
                            fullPollen[0] = false;
                            return FeedFromFlower(start, southFlowerIn);
                        }
                        if (fullPollen[1]) {
                            fullPollen[1] = false;
                            return sequential(
                                    BottomToMid(),
                                    FeedFromFlower(eastFlowerOut, eastFlowerIn));
                        }
                        if (fullPollen[2])
                        {
                            fullPollen[2] = false;
                            return sequential(
                                    BottomToMid(),
                                    MidToTop(),
                                    FeedFromGarden());
                        }
                        return GoToBox();
                    case 1:
                        if (fullPollen[1]) {
                            fullPollen[1] = false;
                            return FeedFromFlower(start, eastFlowerIn);
                        }
                        if (fullPollen[2])
                        {
                            fullPollen[2] = false;
                            return sequential(MidToTop(), FeedFromGarden());
                        }
                        if (fullPollen[0])
                        {
                            fullPollen[0] = false;
                            return sequential(MidToBottom(), FeedFromFlower(southFlowerOut, southFlowerIn));
                        }
                        return GoToBox();
                    case 2:
                        if(fullPollen[2]) {
                            fullPollen[2] = false;
                            return FeedFromGarden();
                        }
                        if(fullPollen[1]) {
                            fullPollen[1] = false;
                            return sequential(
                                    TopToMid(),
                                    FeedFromFlower(eastFlowerOut, eastFlowerIn));
                        }
                        if(fullPollen[0])
                        {
                            fullPollen[0] = false;
                            return sequential(
                                TopToMid(),
                                MidToBottom(),
                                FeedFromFlower(southFlowerOut, southFlowerIn));
                        }
                        return GoToBox();
                    default:
                        return instant(()->{}); // we don't know where we are, but we're likely at box
                }
            });
        }
    }

    public Command GoToHive(HiveType hType)
    {
        boolean audience = hType == HiveType.BLUE_AUDIENCE || hType == HiveType.RED_AUDIENCE;
        return lazy(() -> {
            if (isRed)
            {
                switch (GetPoint())
                {
                    case 0:
                        if (audience)
                            return instant(()->{});
                        else
                            return sequential(BottomToMid(), MidToTop());
                    case 1:
                        if (audience)
                            return MidToBottom();
                        else
                            return MidToTop();
                    case 2:
                        if (!audience)
                            return instant(()->{});
                        else
                            return sequential(TopToMid(), MidToBottom());
                    default:
                        return instant(()->{});
                }
            }
            else
            {
                switch (GetPoint())
                {
                    case 0:
                        if (audience)
                            return instant(()->{});
                        else
                            return sequential(BottomToMid(), MidToTop());
                    case 1:
                        if (!audience)  // mid-blue can see field
                            return MidToTop();
                        else
                            return MidToBottom();
                    case 2:
                        if (!audience)
                            return instant(()->{});
                        else
                            return sequential(TopToMid(), MidToBottom());
                    default:
                        return instant(()->{});
                }
            }
        });
    }
    public Command GoToUpHive()
    {
        return lazy(() -> {
            if (isRed)
            {
                // use audience because red can see audience from mid
                boolean audience = llsystem.IsHiveUp(HiveType.RED_AUDIENCE);

                return audience ? GoToHive(HiveType.RED_AUDIENCE) : GoToHive(HiveType.RED_FIELD);
            }
            else
            {
                // use field because blue can see field from mid
                boolean field = llsystem.IsHiveUp(HiveType.BLUE_FIELD);

                return field ? GoToHive(HiveType.BLUE_FIELD) : GoToHive(HiveType.BLUE_AUDIENCE);
            }
        });
    }
}
