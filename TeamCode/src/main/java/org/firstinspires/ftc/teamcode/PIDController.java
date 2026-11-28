package org.firstinspires.ftc.teamcode;


public class PIDController {
    private double kp;
    private double ki;
    private double kd;

    private double target;
    private double integral;
    private double previousError;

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