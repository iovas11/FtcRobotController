package org.firstinspires.ftc.teamcode.Systems;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.util.Range;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

@Config
public class ShooterNovus {
    private DcMotorEx motorLeft;
    private DcMotorEx motorRight;
    private Servo Gate;
    private Servo Elice;

    public static double targetVelocity = 0;
    private boolean activated = false;

    public static double kP = 0.01;
    public static double kS = 0.07;
    public static double kV = 0.000365;
    public static int velocityTolerance = 25;

    public static double CLOSE = 630;
    public static double FAR = 1725;
    public static double AUTOFAR = 1530;
    public static double AUTOCLOSE = 630;

    public static double OPENGATEPOS = 0.15, CLOSEGATE = 0.0;

    private double lastError = 0;
    private boolean isGettingUpToSpeed = true;
    private boolean onceShot = false;

    public ShooterNovus(HardwareMap hardwareMap) {
        motorLeft = hardwareMap.get(DcMotorEx.class, "MotorOuttake1");
        motorRight = hardwareMap.get(DcMotorEx.class, "MotorOuttake2");

        Elice = hardwareMap.get(Servo.class, "hood");
        Gate = hardwareMap.get(Servo.class, "gate");

        closegate();

        motorLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        motorRight.setDirection(DcMotorSimple.Direction.REVERSE);

        motorLeft.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motorRight.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        motorLeft.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
        motorRight.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.FLOAT);
    }

    public void setTarget(double velocity) {
        targetVelocity = velocity;
        activated = true;
        isGettingUpToSpeed = true;
        onceShot = false;
    }

    public void off() {
        activated = false;
        motorLeft.setPower(0.0);
        motorRight.setPower(0.0);
        closegate();
    }

    public double getVelocity() {
        return motorLeft.getVelocity();
    }

    public double getTarget() {
        return targetVelocity;
    }

    public void periodic() {
        if (!activated) {
            motorLeft.setPower(0);
            motorRight.setPower(0);
            return;
        }

        double currentVelocity = getVelocity();
        double error = targetVelocity - currentVelocity;

        double power = kP * error + kV * targetVelocity + kS * Math.signum(targetVelocity);
        power = Range.clip(power, -1.0, 1.0);


        motorLeft.setPower(power);
        motorRight.setPower(power);

        if (isGettingUpToSpeed && atTarget()) {
            isGettingUpToSpeed = false;
        }

        lastError = error;
    }

    public boolean hasShot() {
        if (atTarget() || isGettingUpToSpeed) {
            onceShot = false;
            return false;
        }

        double currentError = targetVelocity - getVelocity();
        double derivative = currentError - lastError;

        if (derivative > 0 && currentError > 160 && !onceShot) {
            onceShot = true;
            return true;
        }
        return false;
    }

    public boolean atTarget() {
        return Math.abs(targetVelocity - getVelocity()) <= velocityTolerance;
    }

    public void close() {
        setTarget(CLOSE);
    }

    public void shoot(double velo, double pos) {
        setTarget(velo);
        opengate();
        Elice.setPosition(pos);
    }

    public void AUTOCLOSE() {
        setTarget(AUTOCLOSE);
    }

    public void far() {
        setTarget(FAR);
    }

    public void autofar() {
        setTarget(AUTOFAR);
    }

    public void opengate() {
        Gate.setPosition(OPENGATEPOS);
    }

    public void closegate() {
        Gate.setPosition(CLOSEGATE);
    }
}