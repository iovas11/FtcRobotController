package org.firstinspires.ftc.teamcode;

public class PIDController1 {
    public double kp, ki, kd, kf;
    public double target = 0.0;
    public double integral = 0.0;
    public double previousValue = 0.0;
    public double maxIntegralOutput = 0.3;
    private boolean firstRun = true;

    public PIDController1(double kp, double ki, double kd, double kf) {
        this.kp = kp;
        this.ki = ki;
        this.kd = kd;
        this.kf = kf;
    }

    public void setTarget(double newTarget) {
        if (newTarget != this.target) {
            this.target = newTarget;
            this.integral = 0.0;
            this.firstRun = true;
        }
    }

    public double calculateOutput(double currentValue, double deltaTime) {
        if (deltaTime <= 1e-6) return 0.0;

        double error = target - currentValue;
        double p = kp * error;

        double d = 0.0;
        if (!firstRun) {
            double velocity = (currentValue - previousValue) / deltaTime;
            d = -kd * velocity;
        } else {
            firstRun = false;
        }
        previousValue = currentValue;


        if (ki != 0.0 && Math.abs(error) < 50.0) {
            integral += error * deltaTime;
            double maxInt = maxIntegralOutput / Math.abs(ki);
            integral = Math.max(-maxInt, Math.min(maxInt, integral));
        }
        double i = ki * integral;

        double f = kf * target;

        double output = p + i + d + f;
        return Math.max(-1.0, Math.min(1.0, output));
    }
}
