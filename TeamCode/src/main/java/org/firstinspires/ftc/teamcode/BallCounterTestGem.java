/* Copyright (c) 2024 FIRST. All rights reserved.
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

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.util.ElapsedTime;

/*
 * This OpMode demonstrates how to use a digital channel.
 *
 * The OpMode assumes that the digital channel is configured with a name of "digitalTouch".
 *
 * Use Android Studio to Copy this Class, and Paste it into your team's code folder with a new name.
 * Remove or comment out the @Disabled line to add this OpMode to the Driver Station OpMode list.
 */
@TeleOp(name = "ball count test - REDACTED", group = "Sensor")
@Disabled
public class BallCounterTestGem extends LinearOpMode {
    DigitalChannel countSwitch;  // Digital channel Object
    int ballCount = 0;
    public ElapsedTime ballCountTimer = new ElapsedTime();
    double debouncetime = 35;  // ms //150  //100 //50


    @Override
    public void runOpMode() {
        // get a reference to our touchSensor object.
        countSwitch = hardwareMap.get(DigitalChannel.class, "count_switch");

        countSwitch.setMode(DigitalChannel.Mode.INPUT);

        boolean currentSwitchState = countSwitch.getState(); // or !limitSwitch.getState() depending on wiring (NO/NC)
        boolean previousSwitchState = false;

//        DigitalEdgeDetector ballCounterSwitch = new DigitalEdgeDetector(countSwitch);

        //DigitalEdgeDetector ballCounterSwitch = new DigitalEdgeDetector(countSwitch); //

//        telemetry.setMsTransmissionInterval(10);            //set telemetry transmission interval to less than default (250) [ms]

        telemetry.addData("Ball Count Tester", "Press start to continue...");
        telemetry.update();

        // wait for the start button to be pressed.
        waitForStart();
        ballCountTimer.reset();

        // while the OpMode is active, loop and read the digital channel.
        // Note we use opModeIsActive() as our loop condition because it is an interruptible method.
        while (opModeIsActive()) {
            currentSwitchState = countSwitch.getState();

            if (currentSwitchState && !previousSwitchState && ballCountTimer.milliseconds()>debouncetime) {
                ballCount++; // Object just triggered the switch
                ballCountTimer.reset();
            }
            previousSwitchState = currentSwitchState;



            // button is pressed if value returned is LOW or false.
            // send the info back to driver station using telemetry function.
            if(countSwitch.getState() == false){
                telemetry.addData("Button", "PRESSED");
            } else {
                telemetry.addData("Button", "NOT PRESSED");
            }


//            if (ballCounterSwitch.wasPressed()){
//                ballCount = ballCount + 1;
//            }
//            if (gamepad1.yWasPressed()){
//                ballCount -= 1;
//            }

            telemetry.addData("count",ballCount);

//            ballCounterSwitch.update();    // Update state for edge detection
            telemetry.update();
        }
    }


}
