package org.firstinspires.ftc.teamcode;

public class laps {
    robothardwaremanager robot = new robothardwaremanager();
    localizationhub lLocalization = new localizationhub(robot);

    public static void doLap() {
        robotcontrols.TAKEITIN();
        Beziergen FLGen = new Beziergen(-50, -50, 0);
        for (short i = 200; i != 0; i--) {
            motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
        }
        Beziergen FRGen = new Beziergen(-50, 50, -3.14 / 2);
        for (short i = 200; i != 0; i--) {
            motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
        }
        Beziergen BRGen = new Beziergen(50, 50, -3.14);
        for (short i = 200; i != 0; i--) {
            motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
        }
        Beziergen BLGen = new Beziergen(50, 50, -3.14);
        for (short i = 200; i != 0; i--) {
            motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
        }
        Beziergen FLGenAgain = new Beziergen(-50, -50, 0);
        for (short i = 200; i != 0; i--) {
            motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
        }
        robotcontrols.makeitstopmakeitstopohgodmakeitstopplease();
    }

    public static void scanLapR() {
        robotcontrols.TAKEITIN();
        Beziergen FLGen = new Beziergen(-50, -50, 0);
        for (short i = 200; i != 0; i--) {
            motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
        }
        cameraB.scan();
        if (!cameraR.detected) {
            Beziergen FRGen = new Beziergen(-50, 50, -3.14 / 2);
            for (short i = 200; i != 0; i--) {
                motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
            }
            cameraB.scan();
            if (!cameraR.detected) {
                Beziergen BRGen = new Beziergen(50, 50, -3.14);
                for (short i = 200; i != 0; i--) {
                    motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
                    cameraB.scan();
                    if (!cameraR.detected) {
                        Beziergen BLGen = new Beziergen(50, 50, -3.14);
                        for (i = 200; i != 0; i--) {
                            motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
                        }
                        cameraB.scan();
                        if (!cameraR.detected) {
                            Beziergen FLGenAgain = new Beziergen(-50, -50, 0);
                            for (i = 200; i != 0; i--) {
                                motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng()); //i am currently living off of nine root beers a&ws beers and a mcdrive through
                            }
                        }
                    }
                }
            }
        }
        robotcontrols.makeitstopmakeitstopohgodmakeitstopplease();
    }
    public static void scanLapB() {
        robotcontrols.TAKEITIN();
        Beziergen FLGen = new Beziergen(-50, -50, 0);
        for (short i = 200; i != 0; i--) {
            motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
        }
        cameraB.scan();
        if (!cameraB.detected) {
            Beziergen FRGen = new Beziergen(-50, 50, -3.14 / 2);
            for (short i = 200; i != 0; i--) {
                motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
            }
            cameraB.scan();
            if (!cameraB.detected) {
                Beziergen BRGen = new Beziergen(50, 50, -3.14);
                for (short i = 200; i != 0; i--) {
                    motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
                    cameraB.scan();
                    if (!cameraB.detected) {
                        Beziergen BLGen = new Beziergen(50, 50, -3.14);
                        for (i = 200; i != 0; i--) {
                            motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng());
                        }
                        cameraB.scan();
                        if (!cameraB.detected) {
                            Beziergen FLGenAgain = new Beziergen(-50, -50, 0);
                            for (i = 200; i != 0; i--) {
                                motorcontrolB.Driveto(Beziergen.nextPoint().getXCoord(), Beziergen.nextPoint().getYCoord(), Beziergen.nextPoint().getHdng()); //i am currently living off of nine root beers a&ws beers and a mcdrive through
                            }
                        }
                    }
                }
            }
        }
        robotcontrols.makeitstopmakeitstopohgodmakeitstopplease();
    }
}