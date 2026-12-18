package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@Config
@TeleOp
public class Robot extends LinearOpMode {
    public static double TARGET_VELOCITY = 1400;
    public static double TURRET_POWER = 0.75;
    public static double TRANSFER_POWER = -1;
    public static double kP = 0.05;
    public static double kI = 0.000;
    public static double kD = 0.005;
    public static double kF = 0.000;
    public static int velocityTolerance = 15;

    private ElapsedTime timer;
    private PIDController1 shooterPID;
    private boolean isShooting = false;

    private DcMotorEx shooterMotor;
    private DcMotorEx turretMotor;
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

        shooterMotor = hardwareMap.get(DcMotorEx.class, "MotorOuttake1");
        turretMotor = hardwareMap.get(DcMotorEx.class, "MotorOuttake2");

        shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        shooterPID = new PIDController1(kP, kI, kD, kF);
        timer = new ElapsedTime();

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        telemetry.update();

        waitForStart();
        timer.reset();

        while (opModeIsActive()) {
            double deltaTime = timer.seconds();
            timer.reset();

            shooterPID.kp = kP;
            shooterPID.ki = kI;
            shooterPID.kd = kD;
            shooterPID.kf = kF;

            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x;
            double rx = gamepad1.right_stick_x;
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);

            leftFront.setPower((y + x + rx) / denominator);
            leftBack.setPower((y - x + rx) / denominator);
            rightFront.setPower((y - x - rx) / denominator);
            rightBack.setPower((y + x - rx) / denominator);

            if (gamepad1.triangle) {
                if (!isShooting) {
                    isShooting = true;
                    shooterPID.setTarget(TARGET_VELOCITY);
                }
                turretMotor.setPower(TURRET_POWER);
                transferMotor.setPower(TRANSFER_POWER);
                servoInel.setPosition(0.8);
                intakeMotor.setPower(-1);
            } else if (gamepad1.circle) {
                isShooting = false;
                shooterPID.setTarget(0);
                turretMotor.setPower(0.0);
                transferMotor.setPower(0.0);
                servoInel.setPosition(0.5);
                intakeMotor.setPower(0);
            } else if (gamepad1.x) {
                servoInel.setPosition(0.2);
            } else if (gamepad1.right_bumper) {
                intakeMotor.setPower(-1.0);
            } else if (gamepad1.left_bumper) {
                intakeMotor.setPower(1.0);
            }

            double currentVelocity = shooterMotor.getVelocity();

            if (isShooting) {
                shooterPID.target = TARGET_VELOCITY;
                double pidPower = shooterPID.calculateOutput(currentVelocity, deltaTime);
                shooterMotor.setPower(pidPower);
            } else {
                shooterMotor.setPower(0.0);
            }

            telemetry.addData("target velocity", TARGET_VELOCITY);
            telemetry.addData("current velocity", currentVelocity);
            telemetry.addData("shooter power", shooterMotor.getPower());
            telemetry.addData("at target", Math.abs(TARGET_VELOCITY - currentVelocity) <= velocityTolerance);
            telemetry.update();
        }
    }
}
