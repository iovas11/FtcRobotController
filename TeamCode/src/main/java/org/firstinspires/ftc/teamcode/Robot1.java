package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;
import org.firstinspires.ftc.robotcore.external.navigation.VoltageUnit;

@Config
@TeleOp
public class Robot1 extends LinearOpMode {
    public static double TURRET_IDLE_POWER = 0.5;
    public static double TRANSFER_POWER = -1;
    public static double VELOCITY_TOLERANCE = 75;
    public static double kP = 0.0004;
    public static double kI = 0;
    public static double kD = 0;
    public static double kF = 0.0005;

    public static double GOAL_X_MM = 0.0;
    public static double GOAL_Y_MM = 0.0;
    public static double BASE_VELOCITY = 1500;
    public static double VEL_PER_MM = 0.25;
    public static double MIN_VELOCITY = 1000;
    public static double MAX_VELOCITY = 2600;

    private PIDFController flywheelController;
    private GoBildaPinpointDriver pinpoint;

    private boolean isShooting = false;
    private boolean flywheelEnabled = false;
    private boolean feedersActive = false;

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

        turretMotor = hardwareMap.get(DcMotorEx.class, "MotorOuttake1");
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");
        pinpoint.setOffsets(-84.0, -168.0, DistanceUnit.MM);
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        pinpoint.setEncoderDirections(
                GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD
        );
        pinpoint.resetPosAndIMU();

        flywheelController = new PIDFController(kP, kI, kD, kF);

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        telemetry.update();

        waitForStart();
        if (isStopRequested()) return;

        while (opModeIsActive()) {
            pinpoint.update();
            Pose2D pos = pinpoint.getPosition();
            double currentX = pos.getX(DistanceUnit.MM);
            double currentY = pos.getY(DistanceUnit.MM);
            double distanceToGoal = Math.hypot(GOAL_X_MM - currentX, GOAL_Y_MM - currentY);

            if (gamepad1.dpad_down) {
                pinpoint.resetPosAndIMU();
            }

            double targetVelocity = Range.clip(
                    BASE_VELOCITY + (distanceToGoal * VEL_PER_MM),
                    MIN_VELOCITY,
                    MAX_VELOCITY
            );

            double y = -gamepad1.left_stick_y;
            double x = gamepad1.left_stick_x;
            double rx = gamepad1.right_stick_x;
            double denominator = Math.max(Math.abs(y) + Math.abs(x) + Math.abs(rx), 1);

            leftFront.setPower((y + x + rx) / denominator);
            leftBack.setPower((y - x + rx) / denominator);
            rightFront.setPower((y - x - rx) / denominator);
            rightBack.setPower((y + x - rx) / denominator);

            if (gamepad1.triangle) {
                flywheelEnabled = true;
                isShooting = true;
                servoInel.setPosition(0.8);
            } else if (gamepad1.circle) {
                flywheelEnabled = false;
                flywheelController.reset();
                isShooting = false;
                feedersActive = false;
                transferMotor.setPower(0);
                servoInel.setPosition(0.5);
                intakeMotor.setPower(0);
            } else if (gamepad1.x) {
                servoInel.setPosition(0.2);
            } else if (gamepad1.right_bumper) {
                intakeMotor.setPower(-1.0);
            } else if (gamepad1.left_bumper) {
                intakeMotor.setPower(1.0);
            }

            double currentVelocity = turretMotor.getVelocity();
            double velocityError = targetVelocity - currentVelocity;
            boolean reachedTarget = targetVelocity >= 0
                    ? currentVelocity >= targetVelocity - VELOCITY_TOLERANCE
                    : currentVelocity <= targetVelocity + VELOCITY_TOLERANCE;

            if (flywheelEnabled) {
                flywheelController.setPIDF(kP, kI, kD, kF);
                double flywheelPower = flywheelController.update(targetVelocity, currentVelocity);
                turretMotor.setPower(flywheelPower);

                if (isShooting && reachedTarget) {
                    feedersActive = true;
                }

                if (feedersActive) {
                    transferMotor.setPower(TRANSFER_POWER);
                    intakeMotor.setPower(-1.0);
                } else {
                    transferMotor.setPower(0);
                    if (!gamepad1.right_bumper && !gamepad1.left_bumper) {
                        intakeMotor.setPower(0);
                    }
                }

                telemetry.addData("Active kF", kF);
                telemetry.addData("target velocity", targetVelocity);
                telemetry.addData("flywheel power", flywheelPower);
                telemetry.addData("velocity error", velocityError);
                telemetry.addData("feedersActive", feedersActive);
            } else {
                turretMotor.setPower(TURRET_IDLE_POWER);
                telemetry.addData("idle power", TURRET_IDLE_POWER);
                telemetry.addData("feedersActive", false);
            }

            telemetry.addData("Distance to Goal (mm)", distanceToGoal);
            telemetry.addData("Robot X (mm)", currentX);
            telemetry.addData("Robot Y (mm)", currentY);
            telemetry.addData("current velocity", currentVelocity);
            telemetry.update();
        }

        turretMotor.setPower(0);
        intakeMotor.setPower(0);
        transferMotor.setPower(0);
        leftFront.setPower(0);
        rightFront.setPower(0);
        leftBack.setPower(0);
        rightBack.setPower(0);
    }
}
