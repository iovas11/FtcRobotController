package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

@Config
@TeleOp
public class Robot extends LinearOpMode {

    public static double SHOOTER_POWER = 0.68;
    public static double TURRET_POWER = 0.68;

    public static double TRANSFER_POWER = 1;

    public static double TRANSFER_DIRECTION = 1;





    public static double kP = 0.00;
    public static double kS = 0.00;
    public static double kV = 0.0000;
    public static int velocityTolerance = 25;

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

        shooterMotor = hardwareMap.get(DcMotorEx.class, "MotorOuttake1");
        turretMotor = hardwareMap.get(DcMotorEx.class, "MotorOuttake2");

        transferMotor.setDirection(DcMotorSimple.Direction.REVERSE);


        shooterMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        shooterMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        turretMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        turretMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        telemetry.addData("Status", "Robotul este pregatit. Apasa START.");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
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
                turretMotor.setPower(TURRET_POWER);
                shooterMotor.setPower(SHOOTER_POWER);
                transferMotor.setPower(TRANSFER_POWER);
                servoInel.setPosition(0.8);
                intakeMotor.setPower(-1);
            } else if (gamepad1.circle) {
                turretMotor.setPower(0.0);
                shooterMotor.setPower(0.0);
                transferMotor.setPower(0.0);
                servoInel.setPosition(0.5);
                intakeMotor.setPower(0);
            } else if (gamepad1.x) {
                servoInel.setPosition(0.2);
            } else if (gamepad1.right_bumper) {
                intakeMotor.setPower(-1.0);
            } else if (gamepad1.left_bumper) {
                intakeMotor.setPower(1.0);
            } else {

            }


            telemetry.addData("Shooter Velocity", shooterMotor.getPower());
            telemetry.addData("Turret Velocity", turretMotor.getPower());
            telemetry.update();
        }
    }
}
