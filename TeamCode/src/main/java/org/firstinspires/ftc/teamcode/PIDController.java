package org.firstinspires.ftc.teamcode;


public class PIDController {
    public double kp;
    public double ki;
    public double kd;

    public double target;
    public double integral;
    public double previousError;
    public double maxIntegral = 1.0;

    private boolean firstRun = true;

    public PIDController(double kp, double ki, double kd) {
        this.kp = kp;
        this.ki = ki;
        this.kd = kd;
        this.target = 0.0;
        this.integral = 0.0 ;
        this.previousError = 0.0;

    }

    public void setTarget (double target) {
        this.target=target;
        this.integral = 0.0;
        this.previousError= 0.0;
        this.firstRun = true;
    }
    public double calculateOutput(double currentValue , double deltaTime) {
        if (deltaTime <= 0) return 0.0;
        double error = target - currentValue;
        double proportionalTerm = kp * error;
        integral += error * deltaTime;
        double integralTerm = ki * integral;
        double derivativeTerm = kd * ((error - previousError) / deltaTime);
        double output = proportionalTerm + integralTerm + derivativeTerm;
        previousError = error;
        return output;
    }
}