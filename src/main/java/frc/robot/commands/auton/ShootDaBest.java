// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.commands.auton;

import edu.wpi.first.wpilibj2.command.Command;
import frc.robot.subsystems.Shooter;

public class ShootDaBest extends Command {
  private final Shooter m_shooter;
  private final boolean shouldShoot;

  // private final boolean speed;
  /** Creates a new runBallLoader. */
  public ShootDaBest(Shooter shooter, boolean bleh) {
    m_shooter = shooter;
    shouldShoot = bleh;
    // speed = isOutake ? Constants.outtakeSpeed : -Constants.intakeSpeed;
    // Use addRequirements() here to declare subsystem dependencies.

    addRequirements(m_shooter);
  }

  // Called when the command is initially scheduled.
  @Override
  public void initialize() {}

  // Called every time the scheduler runs while the command is scheduled.
  @Override
  public void execute() {
    // m_shooter.run(false);
    // m_shooter.runCustomSpeed(shootspeed);
    m_shooter.setRunAutonShooter(shouldShoot);
  }

  // Called once the command ends or is interrupted.
  @Override
  public void end(boolean interrupted) {
    // m_shooter.runCustomSpeed(shootspeed);
  }

  // Returns true when the command should end.
  @Override
  public boolean isFinished() {
    return true;
  }
}
