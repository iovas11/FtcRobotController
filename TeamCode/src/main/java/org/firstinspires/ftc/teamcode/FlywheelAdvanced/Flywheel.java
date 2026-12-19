package org.firstinspires.ftc.teamcode.FlywheelAdvanced;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class Flywheel {
    private DcMotorEx motorTurret;
    private double gearRatio = 3; //?
    private double encoderCPM = 20;
    private double kV, kS, kP;
    private void init(HardwareMap hwMap) {
        motorTurret= hwMap.get(DcMotorEx.class, "MotorOuttake1");
        motorTurret.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

    }
    public void setMotorPower(double power) {
        motorTurret.setPower(power);
    }
    public double getTicksPerSec() {
        return motorTurret.getVelocity();
    }

    public double getRPM(){
        return((getTicksPerSec()/encoderCPM)*60)/ gearRatio;
    }

}
