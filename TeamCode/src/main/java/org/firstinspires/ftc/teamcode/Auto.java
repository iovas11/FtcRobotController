package org.firstinspires.ftc.teamcode;

import  com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import  com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

@Autonomous(name="Autonomie_Novus", group = "Robot")
public class Auto extends LinearOpMode {

    private DcMotor leftFront, rightFront, leftRear, rightRear;
    private DcMotor motorIntake;
    private Servo servoPreload;

    final double POZITIE_BLOCAT = 0.0;
    final double POZITIE_ELIBERAT = 1.0;

    @Override
    public void runOpMode() throws InterruptedException {

        leftFront = hardwareMap.get(DcMotor.class, "left_front_drive");
        rightFront = hardwareMap.get(DcMotor.class, "right_front_drive");
        leftRear = hardwareMap.get(DcMotor.class, "left_rear_drive");
        rightRear = hardwareMap.get(DcMotor.class, "right_rear_drive");

        motorIntake = hardwareMap.get(DcMotor.class, "MotorIntake");
        servoPreload = hardwareMap.get((Class<? extends Servo>) DcMotor.class, "servo_preload");

        leftFront.setDirection(DcMotor.Direction.REVERSE);
        leftRear.setDirection(DcMotor.Direction.REVERSE);
        rightFront.setDirection(DcMotor.Direction.FORWARD);
        rightRear.setDirection(DcMotor.Direction.FORWARD);

        servoPreload.setPosition(POZITIE_BLOCAT);

        telemetry.addData("Status", "Configurat. Astept Start...");
        telemetry.update();

        waitForStart();

        if (opModeIsActive()) {

            telemetry.addData("Pas", "1. Deplasare catre zona de scor");
            telemetry.update();
            mergiFataSpate(0.5, 1200);
            stopRoti();
            sleep(200);

            telemetry.addData("Pas", "2. Lansare Preload");
            telemetry.update();
            servoPreload.setPosition(POZITIE_ELIBERAT);
            sleep(1000);

            telemetry.addData("Pas","3. Mers spre colt");
            telemetry.update();
            mergiFataSpate(-0.5, 500);
            stopRoti();
            sleep(200);

            translaterStangaDreapta(-0.5, 1500);
            stopRoti();
            sleep(200);

            telemetry.addData("Pas", "4. Collect the bile");
            telemetry.update();
            motorIntake.setPower(0.8);
            mergiFataSpate(0.3, 1000);
            stopRoti();
            sleep(1500);
            motorIntake.setPower(0);

            telemetry.addData("Pas","5. Parcare");
            telemetry.update();
            mergiFataSpate(-0.6, 1800);
            stopRoti();

            telemetry.addData("Status", "Autonomie terminata");
            telemetry.update();

        }
    }

    private void translaterStangaDreapta(double putere, int timpMilisecunde) {
        leftFront.setPower(-putere);
        rightFront.setPower(putere);
        leftRear.setPower(-putere);
        rightRear.setPower(putere);
        sleep(timpMilisecunde);
    }

    private void stopRoti() {
        leftFront.setPower(0);
        rightFront.setPower(0);
        leftRear.setPower(0);
        rightRear.setPower(0);
    }

    private void mergiFataSpate(double putere, int timpMilisecunde) {
        leftFront.setPower(putere);
        rightFront.setPower(putere);
        leftRear.setPower(putere);
        rightRear.setPower(putere);
        sleep(timpMilisecunde);
    }
}