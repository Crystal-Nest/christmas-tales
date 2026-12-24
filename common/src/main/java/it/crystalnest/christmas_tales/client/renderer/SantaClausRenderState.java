package it.crystalnest.christmas_tales.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.AnimationState;

/**
 * Santa Claus animation and vehicle state.
 */
public final class SantaClausRenderState extends LivingEntityRenderState {

  /**
   * Snapshot of the client-side walk animation clock.
   */
  public final AnimationState walkAnimationState = new AnimationState();

  /**
   * Whether Santa Claus is currently riding another entity.
   */
  public boolean seated;

  /**
   * Whether the seated pose includes rein gestures.
   */
  public boolean flying;

  /**
   * Rider-specific sequence shared with the sleigh renderer.
   */
  public long gestureSeed;
}
