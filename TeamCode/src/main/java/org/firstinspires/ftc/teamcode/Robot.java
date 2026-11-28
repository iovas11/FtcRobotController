package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@Config
@TeleOp
public class Robot extends  LinearOpMode {

    public static double KP = 0.005;
    public static double KI = 0.0;
    public static double KD = 0.0001;
    public static double TURRET_TARGET = 500.0;
    private PIDController turretPID;
    private ElapsedTime pidTimer;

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
        transferMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        shooterMotor = hardwareMap.get(DcMotorEx.class, "MotorOuttake1");
        turretMotor = hardwareMap.get(DcMotorEx.class, "MotorOuttake2");

        shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        turretMotor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        turretPID = new PIDController(KP, KI, KD);
        pidTimer = new ElapsedTime();

        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Robotul este pregatit. Apasa START.");
        telemetry.update();

        pidTimer.reset();
        turretPID.setTarget(0);


        waitForStart();

        while (opModeIsActive()) {
            double deltaTime = pidTimer.seconds();
            pidTimer.reset();

            double y = -gamepad1.left_stick_y;
            double x = -gamepad1.left_stick_x;
            double rx = gamepad1.right_stick_x;


            double frontLeftPower = (y + x + rx);
            double backLeftPower = (y - x + rx);
            double frontRightPower = (y - x - rx);
            double backRightPower = (y + x - rx);

            leftFront.setPower(frontLeftPower);
            leftBack.setPower(backLeftPower);
            rightFront.setPower(frontRightPower);
            rightBack.setPower(backRightPower);


            if (gamepad1.triangle) {
                turretPID.setTarget(TURRET_TARGET);
                turretMotor.setPower(0.6);
                shooterMotor.setPower(0.7);
                transferMotor.setPower(1.0);
                servoInel.setPosition(0.8);
                intakeMotor.setPower(-0.8);
            } else if (gamepad1.circle) {
                turretPID.setTarget(0);
                turretMotor.setPower(0.0);
                shooterMotor.setPower(0.0);
                transferMotor.setPower(0.0);
                servoInel.setPosition(0.5);
            } else if (gamepad1.x) {
                servoInel.setPosition(0.2);
            } else if (gamepad1.right_bumper) {
                intakeMotor.setPower(-1.0);
            } else if (gamepad1.left_bumper) {
                intakeMotor.setPower(1.0);
            } else {
                intakeMotor.setPower(0.0);
            }
            if (deltaTime > 0) {
                double currentTurretPos = turretMotor.getCurrentPosition();
                double turretPower = turretPID.calculateOutput(currentTurretPos, deltaTime);
                turretMotor.setPower(turretPower);
            }
        }

        telemetry.addData("Pozitie Tureta", turretMotor.getCurrentPosition());
        telemetry.addData("Putere Tureta", turretMotor.getPower());
        telemetry.update();
    }
}