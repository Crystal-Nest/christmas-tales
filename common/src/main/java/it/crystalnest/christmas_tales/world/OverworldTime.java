package it.crystalnest.christmas_tales.world;

import net.minecraft.SharedConstants;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.clock.WorldClocks;

/**
 * Calendar of the Overworld shared across dimensions.
 */
public final class OverworldTime {
  /**
   * Start of sunset in ticks since sunrise.
   */
  public static final long SUNSET = SharedConstants.TICKS_PER_GAME_DAY / 2;

  /**
   * Midnight in ticks since sunrise.
   */
  public static final long MIDNIGHT = SharedConstants.TICKS_PER_GAME_DAY * 3 / 4;

  private OverworldTime() {}

  /**
   * Reads the Overworld clock, including changes from sleeping or time commands.
   *
   * @param level server dimension.
   * @return elapsed calendar ticks.
   */
  public static long get(ServerLevel level) {
    return level.clockManager().getInstance(level.registryAccess().getOrThrow(WorldClocks.OVERWORLD)).totalTicks();
  }

  /**
   * Checks whether the calendar is between sunset and the next sunrise.
   *
   * @param time elapsed calendar ticks.
   * @return whether the night has begun.
   */
  public static boolean isNight(long time) {
    return Math.floorMod(time, SharedConstants.TICKS_PER_GAME_DAY) >= SUNSET;
  }

  /**
   * Returns the first sunrise strictly after the given time.
   *
   * @param time elapsed calendar ticks.
   * @return calendar tick of the next sunrise.
   */
  public static long nextSunrise(long time) {
    return time - Math.floorMod(time, SharedConstants.TICKS_PER_GAME_DAY) + SharedConstants.TICKS_PER_GAME_DAY;
  }

  /**
   * Returns the index of the last midnight.
   *
   * @param time elapsed calendar ticks.
   * @return accounting day, starting at minus one before the first midnight.
   */
  public static long period(long time) {
    return Math.floorDiv(time - MIDNIGHT, SharedConstants.TICKS_PER_GAME_DAY);
  }
}
