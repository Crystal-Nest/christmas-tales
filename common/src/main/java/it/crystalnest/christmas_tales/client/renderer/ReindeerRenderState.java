package it.crystalnest.christmas_tales.client.renderer;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

/**
 * Appearance and animation state of a reindeer.
 */
public final class ReindeerRenderState extends LivingEntityRenderState {

  /**
   * Whether the adult has an emissive nose.
   */
  public boolean rudolph;

  /**
   * Whether the adult wears the harness of Santa's team.
   */
  public boolean harnessed;

  /**
   * Local time in the flight cycle in milliseconds, or {@code -1} outside the formation.
   */
  public long flightMillis = -1;

  /**
   * Elapsed idle time in milliseconds or {@code -1} during locomotion or death.
   */
  public long restMillis = -1;

  /**
   * Whether the running gait is active.
   */
  public boolean running;
}
