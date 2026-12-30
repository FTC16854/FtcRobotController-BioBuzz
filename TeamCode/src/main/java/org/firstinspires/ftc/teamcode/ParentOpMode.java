/* Copyright (c) 2017 FIRST. All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted (subject to the limitations in the disclaimer below) provided that
 * the following conditions are met:
 *
 * Redistributions of source code must retain the above copyright notice, this list
 * of conditions and the following disclaimer.
 *
 * Redistributions in binary form must reproduce the above copyright notice, this
 * list of conditions and the following disclaimer in the documentation and/or
 * other materials provided with the distribution.
 *
 * Neither the name of FIRST nor the names of its contributors may be used to endorse or
 * promote products derived from this software without specific prior written permission.
 *
 * NO EXPRESS OR IMPLIED LICENSES TO ANY PARTY'S PATENT RIGHTS ARE GRANTED BY THIS
 * LICENSE. THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS
 * "AS IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
 * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE
 * ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE
 * FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL
 * DAMAGES (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR
 * SERVICES; LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER
 * CAUSED AND ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY,
 * OR TORT (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE
 * OF THIS SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DigitalChannel;

import com.qualcomm.robotcore.hardware.Gamepad;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

/**
 * Original FTC opmode header block
 *
 * This file contains an minimal example of a Linear "OpMode". An OpMode is a 'program' that runs in either
 * the autonomous or the teleop period of an FTC match. The names of OpModes appear on the menu
 * of the FTC Driver Station. When an selection is made from the menu, the corresponding OpMode
 * class is instantiated on the Robot Controller and executed.
 *
 * This particular OpMode just executes a basic Tank Drive Teleop for a two wheeled robot
 * It includes all the skeletal structure that all linear OpModes contain.
 *
 * Use Android Studios to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this opmode to the Driver Station OpMode list
 **/

/** Parent OpMode Class
 * All Teleop and Autonomous OpModes should inherit from (extend) ParentOpMode.
 * Each child/subclass OpMode should have its own unique runOpMode() method that will
 * override the ParentOpMode runOpMode() method.
 **/

@TeleOp(name="Parent Opmode", group="Linear Opmode")
@Disabled
public class ParentOpMode extends LinearOpMode {

    // Declare OpMode members, hardware variables
    public ElapsedTime runtime = new ElapsedTime();
    private DcMotor rightFront = null;
    private DcMotor rightBack = null;
    private DcMotor leftfrunt = null;
    private DcMotor leftback = null;

    private DcMotor intake = null;
    private DcMotorEx pollen_shoooter = null;
    private DcMotorEx nectar_shooter = null;

    private Servo pollenGate = null;
    private Servo nectarGate = null;
    private Servo flowerExtracterL = null;
    private Servo flowerExtracterR = null;

    private DigitalChannel countSwitch = null;

    private Servo tinylight= null;

    GoBildaPinpointDriver pinpoint;

    //Other Global Variables
    //put global variables here...

    //haptic vibes
    Gamepad.RumbleEffect effect = new Gamepad.RumbleEffect.Builder()    //NEED TO FINISH
            .addStep(0.0, 1.0, 250)  //  Rumble right motor 100% for 500 mSec
           .addStep(1.0, 0.0, 250)  //  Rumble left motor 100% for 250 mSec
            .build();
    Gamepad.RumbleEffect Nectareffect = new Gamepad.RumbleEffect.Builder()    //NEED TO FINISH
            .addStep(0.0, 1.0, 800)  //  Rumble right motor 100% for 500 mSec
            .addStep(1.0, 0.0, 800)  //  Rumble left motor 100% for 250 mSec
            .build();

    //Shooter Variables
    boolean pollenflywheeltoggle=false;
    boolean nectarflywheeltoggle=false;
    double pollentargetVelocity =1150 ;//pulses per second //1175
    double nectartargetVelocity=1230;
    double pollentargetmaxdifrents=20;
    double nectartargetmaxdifrents=20;
    double PPR=28;//pulses per revolution

    double pollengateop=0.2;
    double pollengateCl=0;

    double nectargateop=0.08;
    double nectargateCl=0.0;

    //Flower extractor
    double flowerPowerup=0;
    double flowerPowerdown=0.4;
    double flowerPowerPose= flowerPowerup;


    //Intake
    double speedintake=1;
    double reversspeedintske=0.2;
    // Ball Counter
    public ElapsedTime ballCountTimer = new ElapsedTime();
    double debouncetime=35;//ms
    int ballcount=0;
    boolean currentSwitchState=false;
    boolean previousSwitchState=false;

    // odometry
    Pose2D pose2D;
    double robotwhy=0;
    double robotx=0;
    double headinghi=0;
    double headinghiOffset = 0;

    double terspeed=0.2;
    double speedroll=terspeed;


    //light colors
    double blue= 0.611;
    double green= 0.500;
    double red= 0.288;
    double yellow= 0.388;
    double orange= 0.333;
    double violet= 0.701;
    double white = 1.0;
    double off = 0.0;


    public void initialize(){
        // Initialize the hardware variables. Note that the strings used here as parameters
        // to 'get' must correspond to the names assigned during the robot configuration
        // step (using the FTC Driver Station app or Driver Hub).
        rightFront = hardwareMap.get(DcMotor.class, "rf_drive");
        rightBack = hardwareMap.get(DcMotor.class, "rb_drive");
        leftback = hardwareMap.get(DcMotor.class,"lb_drive");
        leftfrunt = hardwareMap.get(DcMotor.class,"lf_drive");


        intake = hardwareMap.get(DcMotor.class,"intake");
        pollen_shoooter = hardwareMap.get(DcMotorEx.class,"pollen_shouter");
        nectar_shooter = hardwareMap.get(DcMotorEx.class,"nectar_shoter");

        pollenGate = hardwareMap.get(Servo.class,"pollen_gate");
        nectarGate = hardwareMap.get(Servo.class,"nectar_gate");

        flowerExtracterL = hardwareMap.get (Servo.class,"left_extracter");
        flowerExtracterR = hardwareMap.get (Servo.class,"right_extracter");

        countSwitch = hardwareMap.get(DigitalChannel.class, "count_switch");
        tinylight = hardwareMap.get(Servo.class,"tinylight");


        //Set motor run modes
        pollen_shoooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        //Set Motor  and servo Directions
        rightFront.setDirection(DcMotor.Direction.FORWARD);
        rightBack.setDirection(DcMotor.Direction.FORWARD);
        leftfrunt.setDirection(DcMotor.Direction.REVERSE);
        leftback.setDirection(DcMotor.Direction.REVERSE);

        intake.setDirection(DcMotor.Direction.FORWARD);
        pollen_shoooter.setDirection(DcMotor.Direction.FORWARD);
        nectar_shooter.setDirection(DcMotor.Direction.REVERSE);

        pollenGate.setDirection(Servo.Direction.REVERSE);
        nectarGate.setDirection(Servo.Direction.REVERSE);

        flowerExtracterL.setDirection(Servo.Direction.REVERSE);
        flowerExtracterR.setDirection(Servo.Direction.FORWARD);

        //Set brake or coast modes.
        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE); //BRAKE or FLOAT (Coast)
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftback.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftfrunt.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        pollen_shoooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        nectar_shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        intake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        //Set Digital I/O Modes
        countSwitch.setMode(DigitalChannel.Mode.INPUT);

        pinpointinit();

        //Update Driver Station Status Message after init
        telemetry.addData("Status:", "Initialized");
        telemetry.update();
    }

    /**
     * runOpMode() will be overridden in child OpMode.
     * Basic structure should remain intact (init, wait for start, while(opModeIsActive),
     * Additionally, Emergency conditions should be checked during every cycle
     */
    @Override
    public void runOpMode() {

        initialize();

        // Init loop - optional
        while(opModeInInit()){
           flower_leever(flowerPowerup);
            // Code in here will loop continuously until OpMode is started
        }

        // Wait for the game to start (driver presses PLAY) - May not be needed if using an init Loop
        waitForStart();
        runtime.reset();


        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {

            // code here should never actually execute in parent opmode.
            // This function will be overridden by child opmode classes


            //include emergency stop check in all runOpMode() functions/methods
            //implementation depends on which E-stop function will be used (boolean/void)

            checkEmergencyStop(); // Stops motors and Terminates if buttons are pressed

            telemetry.update();
        }
    }

    /*****************************/
    //Controls should be mapped here to avoid accessing gamepad directly in other functions/methods
    //This also makes it simpler to re-map controls as desired
    //CONTROLLER MAP

    // Thumbsticks
    public double left_sticky_x(){
        return gamepad1.left_stick_x;
    }
    public double left_sticky_y() { return -gamepad1.left_stick_y;}
    public double right_sticky_x() {return gamepad1.right_stick_x;}
    public double right_sticky_y() {return -gamepad1.right_stick_y;}





    // Buttons
    public boolean emergencyButtons(){
        // check for combination of buttons to be pressed before returning true
        return (gamepad1.y && gamepad1.b) || (gamepad2.y && gamepad2.b);

    }

    public boolean IMU_heading_reset_button(){return gamepad1.back;}
    public boolean couterresetbutton(){return gamepad1.left_stick_button|| gamepad2.left_stick_button;}
    public boolean pollenFlywheelButton(){
        return gamepad2.bWasPressed();
    }
    public boolean nectarFlywheelButton(){
        return gamepad2.xWasPressed();
    }
    public boolean pollenShooterSpeedUpButton(){return gamepad2.dpad_up;}
    public boolean nectarShooterSpeedUpButton(){return gamepad2.dpad_right;}
    public boolean pollenShooterSlowDownButton(){return gamepad2.dpad_down;}
    public boolean nectarShooterSlowDownButton(){return gamepad2.dpad_left;}

    public boolean aimbotbutton(){return gamepad1.right_stick_button;}
    public boolean intakeButton(){return gamepad1.right_trigger_pressed;}
    public boolean intakeButtonrevers(){return gamepad1.left_trigger_pressed;}
    public boolean pollenGateButton(){return gamepad2.right_bumper;}
    public boolean nectarGateButton(){return gamepad2.left_bumper;}
    public boolean flower_upbutton(){return gamepad1.dpad_up;}
    public boolean flower_downbutton(){return gamepad1.dpad_down;}

    /****************************/
    // Emergency Stop Functions

    public void checkEmergencyStop(){
        if(emergencyButtons()){
            //stop all motors, servos, etc.

            stopDrive();
            terminateOpModeNow();   // Force exit of OpMode
        }
    }



    /*****************************/
    //Drive Methods

    // Assign left and right drive speed using arguments/parameters rather than hardcoding
    // thumb stick values inside function body. This will allow tank drive to be reused for
    // autonomous programs without additional work
    public void tankdrive(double left, double right){
        leftfrunt.setPower(left);
        leftback.setPower(left);
        rightFront.setPower(right);
        rightBack.setPower(right);
    }

    public void stopDrive(){
            tankdrive(0,0);
    }

    public void mecanumDrive(double Robotspeed,double Driveangle,double rotationspeed, double Angaleofset){
        Driveangle = Math.toRadians(Driveangle - Angaleofset) ;
        Driveangle = Driveangle - Math.toRadians(90) ;

        double vlf =(Robotspeed * Math.cos(Driveangle + (Math.PI / 4)) + rotationspeed);
        double vlb =(Robotspeed * Math.sin(Driveangle + (Math.PI / 4)) + rotationspeed);
        double vrf =(Robotspeed * Math.sin(Driveangle + (Math.PI / 4)) - rotationspeed);
        double vrb =(Robotspeed * Math.cos(Driveangle + (Math.PI / 4)) - rotationspeed);

        leftback.setPower(vlb);
        leftfrunt.setPower(vlf);
        rightBack.setPower(vrb);
        rightFront.setPower(vrf);

        telemetry.addData("drive angel",Math.toDegrees(Driveangle));
    }

   public void manuwalMecanumDerive()
    {

        double thumstikspeed= Math.hypot(left_sticky_y(),left_sticky_x());
        double thumsyikangle= Math.atan2(left_sticky_y(),left_sticky_x());
        thumsyikangle = Math.toDegrees(thumsyikangle);
        double rotashonhi= right_sticky_x();

        mecanumDrive(thumstikspeed,thumsyikangle,rotashonhi,headinghi);

    }

    public void autoaimecanum() {

        double thumstikspeed = Math.hypot(left_sticky_y(), left_sticky_x());
        double thumsyikangle = Math.atan2(left_sticky_y(), left_sticky_x());
        thumsyikangle = Math.toDegrees(thumsyikangle);
        double rotashonhi = speedroll;

        mecanumDrive(thumstikspeed, thumsyikangle, rotashonhi, headinghi);

    }

    public void autoDrive(double direction, double speed, long time){
        mecanumDrive(speed, direction, 0, 0);
        sleep(time);
        stopDrive();
    }




    /*****************************/
    //More Methods (Functions)

    public void RunShoter() {
        double pTargetRPM = ((pollentargetVelocity) / (PPR)) * (60);
        double pRPM = ((pollen_shoooter.getVelocity()) / (PPR)) * (60);

        double nTargetRPM = ((nectartargetVelocity) / (PPR)) * (60);
        double nRPM = ((nectar_shooter.getVelocity()) / (PPR)) * (60);
        if (pollenFlywheelButton()){
            pollenflywheeltoggle=!pollenflywheeltoggle;
        }
        if (nectarFlywheelButton()){
            nectarflywheeltoggle=!nectarflywheeltoggle;
        }


        if (pollenflywheeltoggle) {
            pollen_shoooter.setVelocity(pollentargetVelocity);
        } else {
            pollen_shoooter.setVelocity(0);
        }
        if (nectarflywheeltoggle) {
            nectar_shooter.setVelocity(nectartargetVelocity);
        } else {
            nectar_shooter.setVelocity(0);
        }


        if (pollenShooterSpeedUpButton()) {
            pollentargetVelocity = pollentargetVelocity + 5;
        } else if (pollenShooterSlowDownButton()) {
            pollentargetVelocity = pollentargetVelocity - 5;
        }
        if (nectarShooterSpeedUpButton()) {
            nectartargetVelocity = nectartargetVelocity + 5;
        } else if (nectarShooterSlowDownButton()) {
            nectartargetVelocity = nectartargetVelocity - 5;
        }


        telemetry.addData("p velocity", pollen_shoooter.getVelocity());
        telemetry.addData("p target velocity", pollentargetVelocity);
        telemetry.addData("p RPM", pRPM);
        telemetry.addData("p Target RPM", pTargetRPM);

        telemetry.addData("n velocity", nectar_shooter.getVelocity());
        telemetry.addData("n target velocity", nectartargetVelocity);
        telemetry.addData("n RPM", nRPM);
        telemetry.addData("n Target RPM", nTargetRPM);
    }
    public void launchr(){
        if (pollenGateButton()&& pollenvolcityinrange()){
            pollenGate.setPosition(pollengateop);
        }
        else {
            pollenGate.setPosition(pollengateCl);
        }
        if (nectarGateButton()&& Nectarvolcityinrange()){
            nectarGate.setPosition(nectargateop);
        }
        else {
            nectarGate.setPosition(nectargateCl);
        }
    }
    public boolean pollenvolcityinrange(){
        if ((pollen_shoooter.getVelocity()<pollentargetVelocity+pollentargetmaxdifrents) && (pollen_shoooter.getVelocity()>pollentargetVelocity-pollentargetmaxdifrents)){
            return true;
        }
        else {
            return false;
        }
    }
    public boolean Nectarvolcityinrange(){
        if ((nectar_shooter.getVelocity()<nectartargetVelocity+nectartargetmaxdifrents) && (nectar_shooter.getVelocity()>nectartargetVelocity-nectartargetmaxdifrents)){
            return true;
        }
        else {
            return false;
        }
    }

    public void haptic_vibe(){
        //gamepad2.rumbleBlips(45);
        if ((pollen_shoooter.getVelocity()>6) && (!gamepad2.isRumbling())) {
            gamepad2.runRumbleEffect(effect);
        }
        if ((nectar_shooter.getVelocity()>6) && (!gamepad2.isRumbling())){
            gamepad2.runRumbleEffect(Nectareffect);
            }
        if ((ballcount==1) && (!gamepad1.isRumbling())) {
            gamepad1.rumbleBlips(1);
        }
    }
    public void autoPollenShoooterFlywheel(double speed){
        pollen_shoooter.setVelocity(speed);
    }

    public void setPollenGate(double gate_pose){
        pollenGate.setPosition(gate_pose);
    }

    public void autopollen(long shootTime){
        autoPollenShoooterFlywheel(pollentargetVelocity);
        sleep(5000);
        setPollenGate(pollengateop);
        sleep(shootTime);
        autoPollenShoooterFlywheel(0);
    }


    public void intakeBoss(){
        if(intakeButton()&&ballcount<4){
            intake.setPower(speedintake);
            telemetry.addData("Intake:", speedintake);
        } else if (intakeButtonrevers()) {
            intake.setPower(-reversspeedintske);
            telemetry.addData("Intake:", speedintake);
        }
        else{
            intake.setPower(0);
            telemetry.addData("Intake:", 0);
        }

    }



    public void flower_teleop(){

        if (flower_upbutton()) {
            flowerPowerPose=flowerPowerup;
        }
        else if (flower_downbutton()){
            flowerPowerPose=flowerPowerdown;
        }

        flowerExtracterL.setPosition(flowerPowerPose);
        flowerExtracterR.setPosition(flowerPowerPose);
    }
    public void flower_leever(double flowerPowerwater){
        flowerPowerPose=flowerPowerwater;

        flowerExtracterL.setPosition(flowerPowerPose);
        flowerExtracterR.setPosition(flowerPowerPose);
    }


    public void BallCounter(){
        currentSwitchState = countSwitch.getState();

        if (currentSwitchState && !previousSwitchState && ballCountTimer.milliseconds()>debouncetime) {
            ballcount++; // Object just triggered the switch
            ballCountTimer.reset();
        }
        previousSwitchState = currentSwitchState;

        if (couterresetbutton()){
             ballcount=0;
        }

        telemetry.addData("count",ballcount);
    }


    /*****************************/
    //Odometry Functions
    public void pinpointinit() {
        // Get a reference to the sensor
        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class, "pinpoint");

        // Configure the sensor
        configurePinpoint();

        // Set the location of the robot - this should be the place you are starting the robot from
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH, 0, 0, AngleUnit.DEGREES, 0));
    }
    public void configurePinpoint() {
        /*
         *  Set the odometry pod positions relative to the point that you want the position to be measured from.
         *
         *  The X pod offset refers to how far sideways from the tracking point the X (forward) odometry pod is.
         *  Left of the center is a positive number, right of center is a negative number.
         *
         *  The Y pod offset refers to how far forwards from the tracking point the Y (strafe) odometry pod is.
         *  Forward of center is a positive number, backwards is a negative number.
         */
        pinpoint.setOffsets(-84.0, -168.0, DistanceUnit.MM); //these are tuned for 3110-0002-0001 Product Insight #1

        /*
         * Set the kind of pods used by your robot. If you're using goBILDA odometry pods, select either
         * the goBILDA_SWINGARM_POD, or the goBILDA_4_BAR_POD.
         * If you're using another kind of odometry pod, uncomment setEncoderResolution and input the
         * number of ticks per unit of your odometry pod.  For example:
         *     pinpoint.setEncoderResolution(13.26291192, DistanceUnit.MM);
         */
        pinpoint.setEncoderResolution(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);

        /*
         * Set the direction that each of the two odometry pods count. The X (forward) pod should
         * increase when you move the robot forward. And the Y (strafe) pod should increase when
         * you move the robot to the left.
         */
        pinpoint.setEncoderDirections(GoBildaPinpointDriver.EncoderDirection.FORWARD,
                GoBildaPinpointDriver.EncoderDirection.FORWARD);

        /*
         * Before running the robot, recalibrate the IMU. This needs to happen when the robot is stationary
         * The IMU will automatically calibrate when first powered on, but recalibrating before running
         * the robot is a good idea to ensure that the calibration is "good".
         * resetPosAndIMU will reset the position to 0,0,0 and also recalibrate the IMU.
         * This is recommended before you run your autonomous, as a bad initial calibration can cause
         * an incorrect starting value for x, y, and heading.
         */
        pinpoint.resetPosAndIMU();


        /*****************************/
        //Autonomous Functions

        /*****************************/
        //Encoder Functions
   /*
    public double getLeftVerticalEncoder(){
        return rightFront.getCurrentPosition();
    }
    */


    }

    public void recalibrateIMU(){
        pinpoint.recalibrateIMU();
    }

    public void resetHeadingOffset(){
        headinghiOffset = headinghi;
    }
    public void resetIMU_heading_manual(){
        if(IMU_heading_reset_button()){
            resetHeadingOffset();
        }
    }

    public void movetracking(){
        pinpoint.update();
        pose2D = pinpoint.getPosition();
        robotwhy = pose2D.getY(DistanceUnit.INCH);
        robotx = pose2D.getX(DistanceUnit.INCH);
        headinghi = pose2D.getHeading(AngleUnit.DEGREES) - headinghiOffset;

        telemetry.addData("robotx cordnets", robotx);
        telemetry.addData("robotwhy",robotwhy);
        telemetry.addData("headinghi", headinghi);

    }

    public void Tinylightcoller(double lightcoller){

        tinylight.setPosition(lightcoller);

    }


   public void runTinyLight(){

    if ((nectarflywheeltoggle || pollenflywheeltoggle) == true) {
       Tinylightcoller(blue);
    }
    else if (ballcount==0){
        Tinylightcoller(off);
    }
    else if (ballcount==1) {
        Tinylightcoller(green);}
    else if (ballcount==2) {
        Tinylightcoller(yellow);
    }
    else if (ballcount==3) {
        Tinylightcoller(orange);
    }
    else if (ballcount==4) {
        Tinylightcoller(red);
    }
    else if (ballcount>4) {
        Tinylightcoller(violet);
    }
   }







}