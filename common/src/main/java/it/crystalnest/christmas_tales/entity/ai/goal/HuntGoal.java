package it.crystalnest.christmas_tales.entity.ai.goal;

import it.crystalnest.christmas_tales.entity.Krampus;
import it.crystalnest.christmas_tales.sound.SoundRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.goal.Goal;

import java.util.EnumSet;

/**
 * Pursuit and mutually exclusive melee and ranged attacks against the bound player.
 */
public final class HuntGoal extends Goal {
  /**
   * Manifestation controlling target validity.
   */
  private final Krampus mob;

  /**
   * Next permitted server attack tick.
   */
  private int ready = 18;

  /**
   * Earliest tick for a new throw after pursuing the victim.
   */
  private int nextThrow = 40;

  /**
   * Ticks spent outside melee range without closing the gap.
   */
  private int stalled;

  /**
   * Previous distance sample for the pursuit.
   */
  private double lastDistance = Double.MAX_VALUE;

  /**
   * Next damage or release frame.
   */
  private int release;

  /**
   * Pending attack event or zero between attacks.
   */
  private byte attack;

  /**
   * @param mob hunting manifestation.
   */
  public HuntGoal(Krampus mob) {
    this.mob = mob;
    setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
  }

  @Override
  public boolean canUse() {
    return mob.getTarget() instanceof ServerPlayer player && mob.pursues(player);
  }

  @Override
  public boolean requiresUpdateEveryTick() {
    return true;
  }

  @Override
  public void stop() {
    attack = 0;
    stalled = 0;
    lastDistance = Double.MAX_VALUE;
    mob.getNavigation().stop();
  }

  @Override
  public void tick() {
    if (mob.getTarget() instanceof ServerPlayer player && mob.pursues(player) && player.isAlive() && !player.isCreative() && !player.isSpectator() && !player.hasDisconnected() && player.level() == mob.level()) {
      pursue(player, mob.hasLineOfSight(player));
    } else {
      stop();
    }
  }

  /**
   * Closes the gap on foot and reserves throws for distant or stalled pursuits.
   *
   * @param player target player.
   * @param visible whether the player is currently in sight.
   */
  private void pursue(ServerPlayer player, boolean visible) {
    double distance = mob.distanceToSqr(player);
    mob.getLookControl().setLookAt(player, 40, 40);
    boolean close = visible && distance <= 6.25;
    stalled = close || distance < lastDistance - 0.05 ? 0 : stalled + 1;
    lastDistance = distance;
    if (attack == 0 && visible && mob.tickCount >= ready) {
      if (close) {
        attack = Krampus.MELEE;
        release = mob.tickCount + 15;
        ready = mob.tickCount + Krampus.MELEE_DURATION;
        nextThrow = Math.max(nextThrow, mob.tickCount + 60);
      } else if (mob.tickCount >= nextThrow && distance <= 24 * 24 && (distance >= 100 || stalled >= 20)) {
        attack = Krampus.RANGED;
        release = mob.tickCount + 24;
        ready = mob.tickCount + Krampus.RANGED_DURATION;
        nextThrow = mob.tickCount + 100;
        mob.playSound(SoundRegistry.KRAMPUS_THROW, 1, 1);
      }
      if (attack != 0) {
        mob.beginAttack(attack);
      }
    }
    if (attack == Krampus.RANGED && visible) {
      float bearing = (float) Math.toDegrees(Math.atan2(mob.getZ() - player.getZ(), mob.getX() - player.getX())) + 90F;
      float facing = mob.tickCount >= release ? bearing : Mth.approachDegrees(mob.yBodyRot, bearing, 25F);
      mob.setYRot(facing);
      mob.setYBodyRot(facing);
      mob.setYHeadRot(bearing);
    }
    if (attack == Krampus.RANGED || close && distance <= 3.24) {
      mob.getNavigation().stop();
    } else if (mob.tickCount % 6 == 0 && distance < 48 * 48) {
      mob.getNavigation().moveTo(player, 1.0);
    }
    if (attack != 0 && mob.tickCount >= release) {
      if (visible && attack == Krampus.MELEE && distance <= 9) {
        mob.strike(player);
      } else if (visible && attack == Krampus.RANGED) {
        mob.throwCoal(player);
      }
      attack = 0;
    }
  }
}
