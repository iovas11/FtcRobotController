
package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@Config
@TeleOp(name = "Measure Flywheel")
public class TestbenchFlywheel extends LinearOpMode {

    public static double TEST_POWER = 0.20;

    private DcMotorEx turretMotor;

    @Override
    public void runOpMode() {

        turretMotor = hardwareMap.get(
                DcMotorEx.class,
                "MotorOuttake1"
        );

        turretMotor.setMode(
                DcMotor.RunMode.RUN_USING_ENCODER
        );

        turretMotor.setZeroPowerBehavior(
                DcMotor.ZeroPowerBehavior.FLOAT
        );

        telemetry = new MultipleTelemetry(
                telemetry,
                FtcDashboard.getInstance().getTelemetry()
        );

        telemetry.addLine("Ready to measure flywheel");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {

            turretMotor.setPower(TEST_POWER);

            double velocity = turretMotor.getVelocity();

            telemetry.addData("Test Power", TEST_POWER);
            telemetry.addData("Velocity (ticks/sec)", velocity);

            telemetry.update();
        }

        turretMotor.setPower(0);
    }
}
