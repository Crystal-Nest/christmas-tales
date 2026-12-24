package it.crystalnest.christmas_tales.client.animation;

import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.level.levelgen.RandomSupport;

/**
 * Shared seated pose for the visible rider and both rein grips.
 */
public final class SeatedPose {

  /**
   * Duration of the single gesture in the seated export.
   */
  private static final long FLICK_MS = Math.round(SantaClausAnimations.FLICK.lengthInSeconds() * 1000);

  /**
   * Duration of one complete seated rest cycle.
   */
  private static final long REST_MS = Math.round(SantaClausAnimations.SEATED.lengthInSeconds() * 1000);

  /**
   * Root of the seated export.
   */
  private final ModelPart rig;

  /**
   * Shoulder with a different rotation center in the flick export.
   */
  private final ModelPart arm;

  /**
   * Resting animation.
   */
  private final KeyframeAnimation rest;

  /**
   * Single right-hand gesture.
   */
  private final KeyframeAnimation flick;

  /**
   * @param rig seated model root.
   */
  public SeatedPose(ModelPart rig) {
    this.rig = rig;
    arm = rig.getChild("santa").getChild("body").getChild("group").getChild("right_arm");
    rest = SantaClausAnimations.SEATED.bake(rig);
    flick = SantaClausAnimations.FLICK.bake(rig);
  }

  /**
   * Picks one through four complete loops independently per interval.
   * Using the rider seed keeps both rigs in sync even when only one is visible.
   *
   * @param seed per-rider seed.
   * @param interval zero-based index of the upcoming gesture.
   * @return number of rest loops.
   */
  public static int loops(long seed, int interval) {
    return 1 + (int) (new RandomSupport.Seed128bit(seed + interval, 0).mixed().seedLo() & 3);
  }

  /**
   * Applies the pose at the rider's interpolated age.
   *
   * @param age client ticks.
   * @param flying whether to include the rein gesture.
   * @param seed rider seed shared between the visible pose and the grip sampler.
   */
  public void apply(float age, boolean flying, long seed) {
    rig.getAllParts().forEach(ModelPart::resetPose);
    long elapsed = (long) (age * 50);
    int interval = 0;
    long idle = flying ? REST_MS * loops(seed, interval) : Long.MAX_VALUE;
    while (flying && elapsed >= idle + FLICK_MS) {
      elapsed -= idle + FLICK_MS;
      idle = REST_MS * loops(seed, ++interval);
    }
    if (elapsed >= idle) {
      // The second export moves the shoulder down three pixels without moving the resting glove.
      arm.y += 3;
      arm.getChild("right_sleeve").y -= 3;
      flick.apply(elapsed - idle, 1);
    } else {
      rest.apply(elapsed % REST_MS, 1);
    }
  }
}
