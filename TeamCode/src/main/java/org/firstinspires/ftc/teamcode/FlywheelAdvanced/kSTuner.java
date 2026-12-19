package org.firstinspires.ftc.teamcode.FlywheelAdvanced;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;


public class kSTuner extends OpMode {
    Flywheel flywheel = new Flywheel();

    @Override
    public void init() {
        flywheel.init(hardwareMap);

    }

    @Override
    public void loop() {

    }
}
