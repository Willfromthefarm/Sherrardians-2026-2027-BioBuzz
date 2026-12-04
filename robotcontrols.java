package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class robotcontrols extends LinearOpMode{
    // Motors
    private DcMotor frontLeft, frontRight, backLeft, backRight;
    private DcMotor speedyleft;
    private DcMotor intake2;
    private DcMotor speedyright;
    private DcMotor intake1;
    private CRServo servolaunch;
    private CRServo servo1;
    // Pinpoint odometry
    private static GoBildaPinpointDriver odo;
    private static DcMotor Launcher;
    private static DcMotor Launcher2;
    private static CRServo bottomtrans;
    private static CRServo middletrans;
    private static CRServo toptrans;
    private static CRServo tiptoptrans; //whose idea was it to separate this from the other trans servos
    private static DcMotor intake;

    // Movement parameters
    private static final double MAX_SPEED = 0.8;
    private static final double MIN_SPEED = 0.15;
    private static final double SLOWDOWN_DISTANCE = 6.0; // inches - start slowing down
    private static final double POSITION_TOLERANCE = 0.3; // inches
    private static final double HEADING_TOLERANCE = 1.5; // degrees
    public robothardwaremanager robot = new robothardwaremanager();
    public localizationhub rcLocalization = new localizationhub(robot);
    static PIDclass PID = new PIDclass(1,1,1); //Allan plz tune PID controller
    public boolean rev = false;
    public void runOpMode(){
        robot.init(hardwareMap);
    }
    public void forward(double mmininches) {
        double inches = (mmininches*25.4);
        odo.update();
        double startY = odo.getPosY(DistanceUnit.MM);
        double targetY = startY + inches;

        telemetry.addData("Forward", "%.1f inches", inches);
        telemetry.update();

        while (opModeIsActive()) {
            odo.update();
            double currentY = odo.getPosY(DistanceUnit.MM);
            double remaining = PID.calculate(targetY, currentY);

            // Stop if we've reached or passed the target
            if (Math.abs(remaining) < POSITION_TOLERANCE) {
                break;
            }

            // Prevent overshooting - stop if we've gone past
            if ((inches > 0 && currentY > targetY) || (inches < 0 && currentY < targetY)) {
                break;
            }

            // Calculate speed with slowdown
            double speed = calculateSpeed(Math.abs(remaining));
            if (remaining < 0) speed = -speed;

            // Mecanum forward: all wheels same direction
            frontLeft.setPower(-speed/2);
            frontRight.setPower(-speed/2);
            backLeft.setPower(-speed/2);
            backRight.setPower(-speed/2);

            telemetry.addData("Current Y", "%.1f", currentY);
            telemetry.addData("Target Y", "%.1f", targetY);
            telemetry.addData("Remaining", "%.1f", remaining);
            telemetry.update();
        }

        stopMotors();
        sleep(100);
    }

    /**
     * Move backward the specified number of inches
     */
    public void backward(double inches) {
        forward(-inches);
    }

    /**
     * Strafe right (positive) or left (negative) the specified number of inches
     */
    public void strafe(double mmininch) {
        double inches = (mmininch*25.4);
        odo.update();
        double startX = odo.getPosX(DistanceUnit.MM);
        double targetX = startX + inches;

        telemetry.addData("Strafe", "%.1f inches", inches);
        telemetry.update();

        while (opModeIsActive()) {
            odo.update();
            double currentX = odo.getPosX(DistanceUnit.MM);
            double remaining = PID.calculate(targetX, currentX);

            // Stop if we've reached or passed the target
            if (Math.abs(remaining) < POSITION_TOLERANCE) {
                break;
            }

            // Prevent overshooting - stop if we've gone past
            if ((inches > 0 && currentX > targetX) || (inches < 0 && currentX < targetX)) {
                break;
            }

            // Calculate speed with slowdown
            double speed = calculateSpeed(Math.abs(remaining));
            if (remaining < 0) speed = -speed;

            // Mecanum strafe right: FL/BR forward, FR/BL backward
            frontLeft.setPower(speed/2);
            frontRight.setPower(-speed/2);
            backLeft.setPower(-speed/2);
            backRight.setPower(speed/2);

            telemetry.addData("Current X", "%.1f", currentX);
            telemetry.addData("Target X", "%.1f", targetX);
            telemetry.addData("Remaining", "%.1f", remaining);
            telemetry.update();
        }

        stopMotors();
        sleep(100);
    }

    /**
     * Rotate clockwise (positive) or counterclockwise (negative) in degrees
     */
    public void rotate(double degrees) {
        odo.update();
        double startHeading = odo.getHeading(AngleUnit.DEGREES);
        double targetHeading = PID.calculateCorrection(degrees); // Negative for intuitive CW direction

        // Normalize to -180 to 180
        while (targetHeading > 180) targetHeading -= 360;
        while (targetHeading < -180) targetHeading += 360;

        telemetry.addData("Rotate", "%.1f degrees", degrees);
        telemetry.update();

        while (opModeIsActive()) {
            odo.update();
            double currentHeading = odo.getHeading(AngleUnit.DEGREES);
            double error = targetHeading - currentHeading;

            // Normalize error to -180 to 180
            while (error > 180) error -= 360;
            while (error < -180) error += 360;

            // Stop if we've reached target
            if (Math.abs(error) < HEADING_TOLERANCE) {
                break;
            }

            // Calculate turn speed with slowdown (slowdown starts at 30 degrees)
            double speed = calculateSpeed(Math.abs(error) / 5.0); // Scale degrees to inches equivalent
            speed = Math.max(0.12, Math.min(0.5, speed)); // Limit turn speed range
            if (error < 0) speed = -speed;

            // Mecanum rotate: left side forward, right side backward
            frontLeft.setPower(speed);
            frontRight.setPower(-speed);
            backLeft.setPower(speed);
            backRight.setPower(-speed);

            telemetry.addData("Current Heading", "%.1f", currentHeading);
            telemetry.addData("Target Heading", "%.1f", targetHeading);
            telemetry.addData("Error", "%.1f", error);
            telemetry.update();
        }

        stopMotors();
        sleep(100);
    }

    /**
     * Calculate speed based on remaining distance with slowdown
     */
    private double calculateSpeed(double remainingDistance) {
        if (remainingDistance > SLOWDOWN_DISTANCE) {
            return MAX_SPEED;
        } else {
            // Linear slowdown from MAX_SPEED to MIN_SPEED
            double ratio = remainingDistance / SLOWDOWN_DISTANCE;
            return MIN_SPEED + (MAX_SPEED - MIN_SPEED) * ratio;
        }
    }

    public void stopMotors() {
        frontLeft.setPower(0);
        frontRight.setPower(0);
        backLeft.setPower(0);
        backRight.setPower(0);
    }
    public static void fire(){
        ((DcMotorEx) Launcher).setVelocity(1200);
        ((DcMotorEx) Launcher2).setVelocity(1200);
        bottomtrans.setPower(-1);
        middletrans.setPower(1);
        toptrans.setPower(-1);
        tiptoptrans.setPower(1);
    }

    public static void TAKEITIN(){ //buzzov*en referenc
        intake.setPower(1);
    }
    public static void SPITITOUT(){
        intake.setPower(-1);
    }
    public static void makeitstopmakeitstopohgodmakeitstopplease(){
        intake.setPower(0);
    }
}
