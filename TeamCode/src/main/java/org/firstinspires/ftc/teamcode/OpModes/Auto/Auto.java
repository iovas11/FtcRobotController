package org.firstinspires.ftc.teamcode.OpModes.Auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous
public class Auto extends OpMode {
    DcMotor FL, FR, BL, BR;
    DcMotor shooterMotor, turretMotor, transferMotor;
    Servo servoInel;
    ElapsedTime timer;

    @Override
    public void init() {
        FL = hardwareMap.get(DcMotor.class, "FL");
        FR = hardwareMap.get(DcMotor.class, "FR");
        BL = hardwareMap.get(DcMotor.class, "BL");
        BR = hardwareMap.get(DcMotor.class, "BR");

        FL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        FR.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BR.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        FL.setDirection(DcMotorSimple.Direction.REVERSE);
        BL.setDirection(DcMotorSimple.Direction.REVERSE);

        shooterMotor = hardwareMap.get(DcMotor.class, "MotorOuttake1");
        turretMotor = hardwareMap.get(DcMotor.class, "MotorOuttake2");
        transferMotor = hardwareMap.get(DcMotor.class, "MotorTransfer");
        servoInel = hardwareMap.get(Servo.class, "servoInel");

        transferMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        servoInel.setPosition(0.5);

        timer = new ElapsedTime();
    }

    @Override
    public void start() {
        timer.reset();
    }

    @Override
    public void loop() {
        if (timer.seconds() < 0.5) {
            FR.setPower(-0.5);
            FL.setPower(-0.5);
            BR.setPower(-0.5);
            BL.setPower(-0.5);
            shooterMotor.setPower(0.8);
        } else if (timer.seconds() < 1.5) {
            FR.setPower(0);
            FL.setPower(0);
            BR.setPower(0);
            BL.setPower(0);
            shooterMotor.setPower(0.8);
        } else if (timer.seconds() < 5.0) {
            shooterMotor.setPower(0.8);
            turretMotor.setPower(0.75);
            transferMotor.setPower(1.0);
            servoInel.setPosition(0.8);
        } else {
            FR.setPower(0);
            FL.setPower(0);
            BR.setPower(0);
            BL.setPower(0);
            shooterMotor.setPower(0);
            turretMotor.setPower(0);
            transferMotor.setPower(0);
            servoInel.setPosition(0.5);
        }
    }
}
