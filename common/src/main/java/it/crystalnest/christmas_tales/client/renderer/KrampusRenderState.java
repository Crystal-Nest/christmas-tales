package it.crystalnest.christmas_tales.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Client animation state of Krampus.
 */
public final class KrampusRenderState extends LivingEntityRenderState {

  /**
   * Client clock for the melee attack.
   */
  public final AnimationState meleeAnimationState = new AnimationState();

  /**
   * Client clock for the ranged attack.
   */
  public final AnimationState rangedAnimationState = new AnimationState();

  /**
   * Snapshot of the client-side walk animation clock.
   */
  public final AnimationState walkAnimationState = new AnimationState();
}
