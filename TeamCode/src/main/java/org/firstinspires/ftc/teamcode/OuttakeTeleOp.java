package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@Config
@TeleOp
public class OuttakeTeleOp extends LinearOpMode {

    public static double OUTTAKE_POWER = 0.6;

    private DcMotorEx outtakeMotor1;
    private DcMotorEx outtakeMotor2;

    @Override
    public void runOpMode() throws InterruptedException {
        outtakeMotor1 = hardwareMap.get(DcMotorEx.class, "MotorOuttake1");
        outtakeMotor2 = hardwareMap.get(DcMotorEx.class, "MotorOuttake2");

        outtakeMotor1.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        outtakeMotor1.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        outtakeMotor2.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        outtakeMotor2.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        waitForStart();

        while (opModeIsActive()) {
            if (gamepad1.triangle) {
                outtakeMotor1.setPower(OUTTAKE_POWER);
                outtakeMotor2.setPower(OUTTAKE_POWER);
            } else if (gamepad1.cross) {
                outtakeMotor1.setPower(-OUTTAKE_POWER);
                outtakeMotor2.setPower(-OUTTAKE_POWER);
            } else if (gamepad1.circle) {
                outtakeMotor1.setPower(0.0);
                outtakeMotor2.setPower(0.0);
            }


        }
    }
}
