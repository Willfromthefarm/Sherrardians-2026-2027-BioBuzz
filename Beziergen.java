// originally from will's branch

package org.firstinspires.ftc.teamcode;
import org.firstinspires.ftc.teamcode.robothardwaremanager;

public class Beziergen {
    robothardwaremanager bGRobot = new robothardwaremanager();
    localizationhub bGLocalization = new localizationhub(bGRobot);
    public static utilityclass utility = new utilityclass();
    public static utilityclass.Queue pathQueue = utility.new Queue(201);
    public double currentVelocity = 2;
    public double targetVelocity = 2;
    public double bDestX;
    public double bDestY;
    public double bDestH;

    // initialize variables for the checks
    double lastHeading = 0;
    double previousX = 0;
    double previousY = 0;
    double xDiff = 0;
    double yDiff = 0;
    double estdHeading = 0;
    double slope = 0;
    double lastEstdHeading = 0;
    double headingChg = 0;
    double acceptableMax = (3.14 / 2); // maximum accepted turn radius !!IN RADIANS!! - set to a right angle for now

    public Beziergen(double targetX, double targetY, double targetHeading){
        bDestH = targetHeading;
        bDestY = targetY;
        bDestX = targetX;
        bGLocalization.updatePosition();
        double Y_0 = bGLocalization.currentypose;
        double X_0 = bGLocalization.currentxpose;
        double Y_1 = ((bGLocalization.currentypose)+Math.cos(bGLocalization.currentheading))*currentVelocity;
        double X_1 = ((bGLocalization.currentxpose)+Math.cos(bGLocalization.currentheading))*currentVelocity;
        double Y_2 = ((targetY)+Math.cos(targetHeading))*targetVelocity;
        double X_2 = ((targetX)+Math.cos(targetHeading))*targetVelocity;
        double Y_3 = targetY;
        double X_3 = targetX;
        for (int slice = 0; slice <= 200; slice++) {
            //converts the slice into the step
            double t = (double) slice/200;
            //eliminates some of the math in the curve gen
            double oneLessThanT = 1- t;
            double oneMinusSlice = 1 - slice;
            //the curve gen, converts 4 points into a vector navigation path
            double xPoseCoords = (oneLessThanT*oneLessThanT*oneLessThanT*X_0)+(3*oneLessThanT*oneLessThanT*t*X_1)+(3*oneLessThanT*t*t*X_2)+(t*t*t*X_3);
            double yPoseCoords = (oneLessThanT*oneLessThanT*oneLessThanT*Y_0)+(3*oneLessThanT*oneLessThanT*t*Y_1)+(3*oneLessThanT*t*t*Y_2)+(t*t*t*Y_3);
            //DONE: generated derivatives
            double xPoseDerivative = 3 * Math.pow(oneMinusSlice , 2) * (X_1 - X_0) + 6 * oneMinusSlice * slice * (X_2 - X_1) + 3 * Math.pow(slice, 2) * (X_3 - X_2);
            double yPoseDerivative = 3 * Math.pow(oneMinusSlice , 2) * (Y_1 - Y_0) + 6 * oneMinusSlice * slice * (Y_2 - Y_1) + 3 * Math.pow(slice, 2) * (Y_3 - Y_2);
            double slopeFromDerivative = yPoseDerivative / xPoseDerivative;
            double headingPoseCoords = Math.atan(slopeFromDerivative);
            //stores the values in a queue
            if (slice == 0) {
                pathQueue.insert(
                        new utilityclass.coordsandangle(xPoseCoords, yPoseCoords, headingPoseCoords)
                );
            }
            if (slice < 2) { //last est'd heading being undefined before the second point
                double lastHeading = headingPoseCoords;

            }
            if (slice >= 2) { //last est'd heading being undefined before the second point
                headingChg = lastHeading - headingPoseCoords; // est'd heading change between points, in radians

                if (headingChg >= acceptableMax) {
                    // break function and stop generating curve if the change in heading from one point to another is steeper than possible (i.e. if it's over the acceptable maximum)
                    return; // or something - just abort the function

                }

            }
            double lastHeading = headingPoseCoords;

        }


    }
    public static utilityclass.coordsandangle nextPoint(){
        return pathQueue.remove();
    }
    public static boolean empty(){
        return pathQueue.isEmpty();
    }
    public static boolean full(){
        return pathQueue.isFull();
    }

}
