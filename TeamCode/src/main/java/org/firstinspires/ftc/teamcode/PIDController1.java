package org.firstinspires.ftc.teamcode;

public class PIDController1 {
    public double kp;
    public double ki;
    public double kd;
    public double kf;

    public double target;
    public double integral;
    public double previousError;
    public double maxIntegral = 1.0;

    private boolean firstRun = true;

    public PIDController1(double kp, double ki, double kd, double kf) {
        this.kp = kp;
        this.ki = ki;
        this.kd = kd;
        this.kf = kf;
        this.target = 0.0;
        this.integral = 0.0;
        this.previousError = 0.0;
    }

    public void setTarget(double target) {
        this.target = target;
        this.integral = 0.0;
        this.previousError = 0.0;
        this.firstRun = true;
    }

    public double calculateOutput(double currentValue, double deltaTime) {
        if (deltaTime <= 1e-6) return 0.0;

        double error = target - currentValue;
        double p = kp * error;

        integral += error * deltaTime;
        integral = Math.max(-maxIntegral, Math.min(maxIntegral, integral));
        double i = ki * integral;

        double d = 0.0;
        if (!firstRun) {
            d = kd * ((error - previousError) / deltaTime);
        } else {
            firstRun = false;
        }

        double f = kf * target;

        previousError = error;
        double output = p + i + d + f;
        return Math.max(-1.0, Math.min(1.0, output));
    }
}
