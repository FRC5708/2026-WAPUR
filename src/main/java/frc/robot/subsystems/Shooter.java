// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

// import com.ctre.phoenix6.hardware.TalonFX;
import com.revrobotics.spark.SparkLowLevel.MotorType; 
import com.revrobotics.spark.SparkMax;
import edu.wpi.first.epilogue.Logged;
import edu.wpi.first.wpilibj.smartdashboard.SmartDashboard;
import edu.wpi.first.wpilibj2.command.SubsystemBase;
import frc.robot.Constants;
import java.util.function.DoubleSupplier;

@Logged
public class Shooter extends SubsystemBase {
  /** Creates a new ShootBall. */
  private final SparkMax shooter = new SparkMax(42, MotorType.kBrushless);

  private final SparkMax indexer = new SparkMax(44, MotorType.kBrushless);

  private boolean shouldIndex = false;
  private final int timeToWait = ((1 * 1000) / 20); // the three is in seconds
  private int time = 0; // goes up once every 20 ms

  private DoubleSupplier speedSupplier;
  // private boolean runAutonShooter = false;
  // private boolean runAutonShooterPrevious = false;
  // private double autonShooterSpeed = 0.8;

  public Shooter(DoubleSupplier supplier) {
    speedSupplier = supplier;
  }

  public void periodic() {
    // double percentPower = ((speedSupplier.getAsDouble() - 0.4) / 0.4) * 75 + 25;
    double percentPower = speedSupplier.getAsDouble() * 100; 
    SmartDashboard.putString("Pickleball Speed", percentPower + "% Power");

    // if (!runAutonShooter && (runAutonShooter != runAutonShooterPrevious)) {
    //   runCustomSpeed(0);
    // }
    // else {
    //   if (runAutonShooter) {
    //     runCustomSpeed(autonShooterSpeed);
    //   }
    // }
    // runAutonShooterPrevious = runAutonShooter;
  }

  public void run(boolean stop) {
    if (stop) {
      shooter.set(0);
      indexer.set(0);
      shouldIndex = false;
      time = 0;
    } else {
      shooter.set(speedSupplier.getAsDouble());

      if (shouldIndex) {
        indexer.set(Constants.Shooter.inIndexSpeed);
      } else {
        time++;
        if (time >= timeToWait) {
          shouldIndex = true;
        }
      }
    }
  }

  public void runCustomSpeed(double speed) {
    shooter.set(speed);

    if (shouldIndex) {
      indexer.set(Constants.Shooter.inIndexSpeed);
    } else {
      time++;
      if (time >= timeToWait) {
        shouldIndex = true;
      }
    }

    if (speed == 0) {
      indexer.set(0);
      shouldIndex = false;
      time = 0;
    }
  }

  public void runIndex(boolean stop) {
    if (stop) {
      indexer.set(0);
    } else {
      indexer.set(Constants.Shooter.outIndexSpeed);
    }
  }

  // public void setRunAutonShooter(boolean a) { runAutonShooter = a;}
}
