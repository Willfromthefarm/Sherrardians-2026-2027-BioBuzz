package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

// this code demonstrates the advanced decision-making process of the Sherrardian Autonomous

// can we call it Authonomas Thomas

@Autonomous(name="CommandAutoRed", group="Robot")
//@Disabled
public class commandcenterR extends LinearOpMode {
    //nevermind, the motors will be set up in another program evidently
    robotcontrols rc = new robotcontrols();

    org.firstinspires.ftc.teamcode.robothardwaremanager robot = new org.firstinspires.ftc.teamcode.robothardwaremanager();
    @Override

    public void runOpMode() {

        robot.init(hardwareMap);

        localizationhub localization = new localizationhub(robot);



        waitForStart();
        //do fun things
        localization.updatePosition();
        telemetry.addData("X", localization.currentxpose);
        telemetry.addData("Y", localization.currentypose);
        telemetry.addData("Heading", localization.currentheading);
        telemetry.update();
        while(opModeIsActive()) { //rough script where the robot does a lap around the arena, does another looking for a turret, and then spews all of its balls out, rinse and repeat
            laps.doLap();
            laps.scanLapR();
            rc.rotate(cameraR.targetB);
            for (short i = 0; i < 4; i++) {
                rc.fire();
            }
            rc.SPITITOUT();
            sleep(1000);
            rc.makeitstopmakeitstopohgodmakeitstopplease();
        }

    }
}
