package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.teamcode.Systems.ShooterNovus;

@Config
@TeleOp
public class Robot extends LinearOpMode {

    public static double TRANSFER_POWER = 1.0;

    private ShooterNovus shooter;
    private boolean isShooting = false;

    private DcMotorEx intakeMotor;
    private DcMotorEx transferMotor;
    private Servo servoInel;

    private DcMotorEx leftFront;
    private DcMotorEx rightFront;
    private DcMotorEx leftBack;
    private DcMotorEx rightBack;

    @Override
    public void runOpMode() throws InterruptedException {
        leftFront = hardwareMap.get(DcMotorEx.class, "FL");
        rightFront = hardwareMap.get(DcMotorEx.class, "FR");
        leftBack = hardwareMap.get(DcMotorEx.class, "BL");
        rightBack = hardwareMap.get(DcMotorEx.class, "BR");

        leftFront.setDirection(DcMotorSimple.Direction.REVERSE);
        leftBack.setDirection(DcMotorSimple.Direction.REVERSE);
        rightFront.setDirection(DcMotorSimple.Direction.FORWARD);
        rightBack.setDirection(DcMotorSimple.Direction.FORWARD);

        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        servoInel = hardwareMap.get(Servo.class, "servoInel");
        intakeMotor = hardwareMap.get(DcMotorEx.class, "MotorIntake");
        transferMotor = hardwareMap.get(DcMotorEx.class, "MotorTransfer");

        intakeMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        transferMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transferMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        transferMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        shooter = new ShooterNovus(hardwareMap);

        waitForStart();

        while (opModeIsActive()) {
            shooter.periodic();

            double y = -gamepad1.left_stick_y;
            double x = -gamepad1.left_stick_x;
            double rx = gamepad1.right_stick_x;

            leftFront.setPower((y + x + rx) );
            leftBack.setPower((y - x + rx) );
            rightFront.setPower((y - x - rx) );
            rightBack.setPower((y + x - rx) );

            if (gamepad1.triangle) {
                isShooting = true;
                shooter.far();
                shooter.opengate();
                transferMotor.setPower(TRANSFER_POWER);
                servoInel.setPosition(0.8);
                intakeMotor.setPower(-1.0);
            } else if (gamepad1.circle) {
                isShooting = false;
                shooter.off();
                transferMotor.setPower(0.0);
                servoInel.setPosition(0.5);
                intakeMotor.setPower(0.0);
            } else if (gamepad1.x) {
                servoInel.setPosition(0.2);
            } else if (gamepad1.right_bumper) {
                intakeMotor.setPower(-1.0);
            } else if (gamepad1.left_bumper) {
                intakeMotor.setPower(1.0);
            }

            telemetry.addData("shooter velocity", shooter.getVelocity());
            telemetry.addData("target velocity", shooter.getTarget());
            telemetry.addData("at target peed", shooter.atTarget());
            telemetry.update();
        }
    }
}
