package org.firstinspires.ftc.teamcode;

public class automove {

    private double targetx;
    private double targety;
    public double xmotorpower;
    public double ymotorpower;
    public double thetamotorpower;

    robothardwaremanager robot = new robothardwaremanager();
    PIDclass Xpid = new PIDclass(.003,0,0);
    PIDclass Ypid= new PIDclass(.003,0,0);
    PIDclass Thetapid= new PIDclass(.003,0,0);
    localizationhub Autolocal = new localizationhub(robot);

    public void init(){

    }
    public void calculatepower(double targetx,double targety){
        xpower(targetx);
        ypower(targety);
    }
    public void xpower(double targetx){
        double Xdifference = targetx - Autolocal.currentxpose;
        double Xadjusteddiff = Xpid.calculateCorrection(Xdifference);
        xmotorpower = Math.max(1,Math.min(1,Xadjusteddiff));
    }
    public void ypower(double targety){
        double Ydifference = targety - Autolocal.currentypose;
        double Yadjusteddiff = Ypid.calculateCorrection(Ydifference);
        ymotorpower = Math.max(-1,Math.min(1,Yadjusteddiff));
    }
    public void calculatepower(double targetx,double targety,double targetTheta){
        xpower(targetx);
        ypower(targety);
        thetapower(targetTheta);
    }
    public void thetapower(double targetTheta){
        double thetadifference = targetTheta - Autolocal.currentheading;
        double thetaadjusteddiff = Thetapid.calculateCorrection(thetadifference);
        thetamotorpower = Math.max(1,Math.min(1,thetaadjusteddiff));
    }

    public void forwardsMM(double DistinMM){
        double targetX = Autolocal.currentxpose+DistinMM;
        xpower(targetX);
    }
    public void forwardsIN(double DistinIN){
        forwardsMM(DistinIN*25.4);
    }
}
