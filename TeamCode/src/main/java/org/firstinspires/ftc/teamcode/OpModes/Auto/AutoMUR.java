package org.firstinspires.ftc.teamcode.OpModes.Auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.util.ElapsedTime;


@Autonomous(name = "parcare")
public class AutoMUR extends OpMode {
    DcMotor FL , FR , BL , BR;
    ElapsedTime timer;
    @Override
    public void init()
    {
        FL = hardwareMap.get(DcMotor.class , "FL");
        FR = hardwareMap.get(DcMotor.class , "FR");
        BL = hardwareMap.get(DcMotor.class , "BL");
        BR = hardwareMap.get(DcMotor.class , "BR");
        FL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        FR.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BR.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        BL.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        FL.setDirection(DcMotorSimple.Direction.REVERSE);
        BL.setDirection(DcMotorSimple.Direction.REVERSE);
        timer = new ElapsedTime();

    }
    @Override
    public void start()
    {
        timer.reset();
    }
    @Override
    public void loop()
    {
        if(timer.seconds() <.5) {
            FR.setPower(.5);
            FL.setPower(.5);
            BR.setPower(.5);
            BL.setPower(.5);
        }
        else
        {
            FR.setPower(0);
            FL.setPower(0);
            BR.setPower(0);
            BL.setPower(0);
        }
    }
}