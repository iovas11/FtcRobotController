
package org.firstinspires.ftc.teamcode;

public class PIDFController {

    private double kP;
    private double kI;
    private double kD;
    private double kF;

    private double integral = 0;
    private double previousVelocity = 0;
    private double previousTime = 0;

    private double integralLimit = 10000;

    private double minOutput = 0;
    private double maxOutput = 1;

    public PIDFController(
            double kP,
            double kI,
            double kD,
            double kF
    ) {
        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
        this.kF = kF;
    }

    public double update(
            double targetVelocity,
            double currentVelocity
    ) {

        double currentTime = System.nanoTime() / 1e9;

        double dt = currentTime - previousTime;

        double error = targetVelocity - currentVelocity;


        if (previousTime == 0 || dt <= 0) {

            previousTime = currentTime;
            previousVelocity = currentVelocity;

            double feedforward = kF * targetVelocity;

            return clamp(feedforward, minOutput, maxOutput);
        }


        double p = kP * error;


        double derivative =
                -(currentVelocity - previousVelocity) / dt;

        double d = kD * derivative;


        double f = kF * targetVelocity;


        double previousIntegral = integral;

        integral += error * dt;

        integral = clamp(
                integral,
                -integralLimit,
                integralLimit
        );

        double i = kI * integral;


        double output = p + i + d + f;


        if ((output > maxOutput && error > 0) ||
                (output < minOutput && error < 0)) {

            integral = previousIntegral;

            i = kI * integral;

            output = p + i + d + f;
        }


        previousVelocity = currentVelocity;
        previousTime = currentTime;

        return clamp(output, minOutput, maxOutput);
    }


    public void reset() {

        integral = 0;

        previousVelocity = 0;
        previousTime = 0;
    }


    public void setPIDF(
            double kP,
            double kI,
            double kD,
            double kF
    ) {

        this.kP = kP;
        this.kI = kI;
        this.kD = kD;
        this.kF = kF;
    }


    public void setIntegralLimit(double limit) {

        integralLimit = Math.abs(limit);
    }


    public void setOutputLimits(double min, double max) {

        minOutput = min;
        maxOutput = max;
    }


    private double clamp(
            double value,
            double min,
            double max
    ) {

        return Math.max(min, Math.min(max, value));
    }
}
