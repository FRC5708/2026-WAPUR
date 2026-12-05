// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.auton;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Shooter;

public class ShootDaBest extends Command {
  private final Shooter m_shooter;
  //private final boolean shouldShoot;
  private double m_startTime;

  // private final boolean speed;
  /** Creates a new runBallLoader. */
  public ShootDaBest(Shooter shooter) {
    m_shooter = shooter;
    //shouldShoot = bleh;
    // speed = isOutake ? Constants.outtakeSpeed : -Constants.intakeSpeed;
    // Use addRequirements() here to declare subsystem dependencies.

    addRequirements(m_shooter);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {
    m_startTime = System.currentTimeMillis();
  }

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    // m_shooter.run(false);
    m_shooter.runCustomSpeed(0.8);
    //System.out.println("hi");
    //m_shooter.setRunAutonShooter(shouldShoot);
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    m_shooter.runCustomSpeed(0);
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return System.currentTimeMillis() - m_startTime > 5000;
  }
}
