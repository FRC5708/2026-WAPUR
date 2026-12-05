// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.ctre.phoenix6.hardware.CANrange;
// import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.hardware.TalonFXS;
// import com.revrobotics.spark.SparkLowLevel.MotorType;
// import com.revrobotics.spark.SparkMax;
import edu.wpi.first.epilogue.Logged;
import edu.wpi.first.math.controller.PIDController;
// import edu.wpi.first.units.DistanceUnit;
import edu.wpi.first.units.Units;
import edu.wpi.first.wpilibj.DigitalInput;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import java.util.function.IntSupplier;

@Logged
public class ElevatorSubsystem extends SubsystemBase {
  public TalonFXS elevatorMotor1 = new TalonFXS(Constants.Elevator.elevatorMotorID1);
  public TalonFXS elevatorMotor2 = new TalonFXS(Constants.Elevator.elevatorMotorID2);
  // private RelativeEncoder encoder1 = elevatorMotor1.getEncoder();
  // private RelativeEncoder encoder2 = elevatorMotor2.getEncoder();
  private static final double ramprate = .04;
  private final CANrange heightSensor = new CANrange(11);

  private PIDController m_pid = new PIDController(1.375, 0.05, 0.0);

  private double targetPos = 0.0;
  private boolean manualMode;
  private int i = 0;
  private IntSupplier supplier;
  // private int desiredPoint = 0;
  // private double driveSpeed = 0.5;

  DigitalInput upperBound = new DigitalInput(1);
  DigitalInput lowerBound = new DigitalInput(0);

  public ElevatorSubsystem() {
    i = 0;
    m_pid.setTolerance(0.3);
    // resetEncoder();
    elevatorStop();
    manualMode = false;
  }

  public ElevatorSubsystem(IntSupplier supplier) {
    this.supplier = supplier;
    i = 0;
    m_pid.setTolerance(0.3);
    // resetEncoder();
    elevatorStop();
    manualMode = false;
  }

  @Override
  public void periodic() {
    // This method will be called once per scheduler run
  }

  private void setSpeed(double speed) {
    // System.out.println("Setting speed");
    // Ramp logic, can't change speed by more .05 or 5% power per tick
    double currentSpeed = elevatorMotor1.get();
    double speedDifference = speed - currentSpeed;
    if (speedDifference > ramprate) {
      speed = currentSpeed + ramprate;
    } else if (speedDifference < -ramprate) {
      speed = currentSpeed + -ramprate;
    }

    // Clamp logic, can't go above .7 or 70% power or go below -.4 or -40% making it unable to break
    // the elevator
    if (speed > .7) {
      speed = .7;
    } else if (speed < -.4) {
      speed = -.4;
    }

    // limits, cant go up if its touching the upper limit switch, can't go down if its touching
    // lower limit switch.
    // if (upperBound.get()) {
    //   if (speed < 0) {
    //     speed = 0;
    //   }
    // }
    // System.out.println(lowerBound.get() ? "true" : "false");
    if (lowerBound.get()) {
      if (speed > 0) {
        speed = 0;
      }
    }
    if (getPosition() > Constants.Elevator.highest.in(Units.Meter)) {
      if (speed < 0) {
        speed = 0;
      }
    }

    // This is how we set the speed after the Ramp & Clamp logic
    elevatorMotor1.set(speed);
    elevatorMotor2.set(-speed);
  }

  public void elevatorUp(double speed) {
    if (manualMode) {
      if (!coralBlockingElevator()) {
        // if (!upperBound.get()) {// if not touching upper bound
        // System.out.println("elevator down");
        setSpeed(speed);
        // }
      } else {
        System.out.println("Elevator Blocked By Coral");
      }
    } else {
      targetPos += Constants.Elevator.distanceChange.in(Units.Meter);
      if (targetPos < Constants.Elevator.lowest.in(Units.Meter)) {
        targetPos = Constants.Elevator.lowest.in(Units.Meter);
      }
      if (targetPos > Constants.Elevator.highest.in(Units.Meter)) {
        targetPos = Constants.Elevator.highest.in(Units.Meter);
      }
    }
  }

  private boolean coralBlockingElevator() {
    // return input.get();
    return false;
  }

  public void elevatorUpFast(double speed) {
    if (!coralBlockingElevator()) {
      setSpeed(speed);
    } else {
      System.out.println("Elevator Blocked By Coral");
    }
  }

  public void elevatorDown(double speed) {
    if (manualMode) {
      if (!coralBlockingElevator()) {
        // System.out.println("elevator down");
        setSpeed(speed);
      } else {
        System.out.println("Elevator Blocked By Coral");
      }
    } else {
      targetPos -= Constants.Elevator.distanceChange.in(Units.Meter);
      if (targetPos < Constants.Elevator.lowest.in(Units.Meter)) {
        targetPos = Constants.Elevator.lowest.in(Units.Meter);
      }
      if (targetPos > Constants.Elevator.highest.in(Units.Meter)) {
        targetPos = Constants.Elevator.highest.in(Units.Meter);
      }
    }
  }

  public void elevatorHold() {
    // System.out.println("blehhhhhhhh");
    setSpeed(-0.03);
  }

  public void elevatorStop() {
    setSpeed(0);
  }

  public boolean checkPhotoeye() {
    SmartDashboard.putNumber("Height", getPosition());
    // SmartDashboard.putNumber("encoder position Motor 2", getPositionEncoder2());
    SmartDashboard.putBoolean("Photoeye", coralBlockingElevator());
    return coralBlockingElevator();
  }

  public void moveToL0() {
    targetPos = Constants.Elevator.lowest.in(Units.Meter);
  }

  public void moveToL1() {
    targetPos = Constants.Elevator.L1.in(Units.Meter);
  }

  public void moveToL2() {
    targetPos = Constants.Elevator.L2.in(Units.Meter);
  }

  public void moveToL3() {
    targetPos = Constants.Elevator.L3.in(Units.Meter);
  }

  public void moveToL4() {
    targetPos = Constants.Elevator.L4.in(Units.Meter);
  }

  // encoder and PID are same number
  // public void resetEncoder() {
  //   encoder1.setPosition(0.2);
  //   encoder2.setPosition(0.2);
  // }

  public double getPosition() {
    return heightSensor.getDistance().getValue().in(Units.Meter)
        - Constants.Elevator.distanceSensorHeight.in(Units.Meter);
    // return encoder1.getPosition();
  }

  // public double getPositionEncoder2() {
  //   return encoder2.getPosition();
  // }

  public void updateSetpoint(int setpoint) {
    switch (setpoint) {
      case 1:
        this.moveToL1();
        break;
      case 2:
        this.moveToL2();
        break;
      case 3:
        this.moveToL3();
        break;
      case 4:
        this.moveToL4();
        break;
      default:
        this.moveToL0();
        break;
    }
  }

  public void travelToSetpoint() {
    updateSetpoint(supplier.getAsInt());

    i += 1;
    boolean coralBlockingElevator = coralBlockingElevator();
    double speed = m_pid.calculate(getPosition(), targetPos);
    SmartDashboard.putBoolean("Manual Mode", manualMode);
    SmartDashboard.putNumber("Counter", i);
    SmartDashboard.putBoolean("Photoeye", coralBlockingElevator);
    SmartDashboard.putNumber("Height", getPosition());
    // SmartDashboard.putNumber("encoder position Motor 2", getPositionEncoder2());
    if (!manualMode) {
      // System.out.println("in non manual mode");
      if (!coralBlockingElevator) {
        // if (!upperBound.get()) { // not touching upper bound
        setSpeed(-speed);
        // }
      }
    } else {
      elevatorHold();
      // elevatorStop();
    }
    SmartDashboard.putNumber("Elevator Speed", speed);
    SmartDashboard.putNumber("PID position", getPosition());
    SmartDashboard.putNumber("Target", targetPos);
  }

  public void manualModeToggle() {
    manualMode = !manualMode;
    targetPos = getPosition();
    SmartDashboard.putBoolean("Manual Mode", manualMode);
  }

  public double calculatePID() {
    return m_pid.calculate(getPosition());
  }
}
