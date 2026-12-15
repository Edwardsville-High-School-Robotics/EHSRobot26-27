package org.firstinspires.ftc.teamcode.common;
import com.pedropathing.utils.Timer;
public class PIDController {
    double p, i, d, c;
    double prev;
    double area = 0;
    Timer timer;
    public PIDController(double p, double i, double d)
    {
        this.p = p;
        this.i = i;
        this.d = d;
        this.c = 0;
        this.prev = 0;
        this.timer = new Timer();
    }
    public PIDController(double p, double i, double d, double c)
    {
        this.p = p;
        this.i = i;
        this.d = d;
        this.c = c;
        this.prev = 0;
        this.timer = new Timer();
    }
    public void SetP(double p)
    {
        this.p = p;
    }
    public void SetI(double i)
    {
        this.i = i;
    }
    public void SetD(double d)
    {
        this.d = d;
    }

    public double GetP()
    {
        return p;
    }
    public double GetI()
    {
        return i;
    }
    public double GetD()
    {
        return d;
    }
    public double Calculate(double target, double current)
    {
        if (!Double.isFinite(prev))
            Reset();

        double error = target - current;

        double slope = 0;

        if (prev != 0)
        {
            slope = (error - prev) / (timer.seconds());
            area += 0.5 * (error+prev) * timer.seconds();
            //area += error * timer.getElapsedTime();
        }

        prev = error;
        timer.reset();

        return p * (error + i * area + slope * d) + c;
    }

    public void Reset() {
        area = 0;
        prev = 0;
        timer.reset();
    }
}
