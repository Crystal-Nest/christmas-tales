package it.crystalnest.christmas_tales.karma;

import it.crystalnest.christmas_tales.handler.GameplayReloadListener;
import it.crystalnest.christmas_tales.world.OverworldTime;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.UUID;

/**
 * Karma calculations for player actions.
 */
public final class Karma {
  private Karma() {}

  /**
   * Returns the index of the last midnight, including sleep and time commands.
   *
   * @param level server dimension.
   * @return accounting day, starting at minus one before the first midnight.
   */
  public static long period(ServerLevel level) {
    return OverworldTime.period(OverworldTime.get(level));
  }

  /**
   * Tests whether the current game mode participates in scoring.
   *
   * @param player acting player.
   * @return true for survival and adventure.
   */
  public static boolean counts(ServerPlayer player) {
    return !player.isCreative() && !player.isSpectator();
  }

  /**
   * Applies an action after checking the actor's current game mode.
   *
   * @param player acting player.
   * @param action recognized event.
   * @return effective change.
   */
  public static double award(ServerPlayer player, KarmaAction action) {
    if (counts(player)) {
      return award(player.level(), player.getUUID(), action);
    }
    return 0;
  }

  /**
   * Credits a previously verified actor even after disconnection.
   *
   * @param level server dimension.
   * @param id verified player identity.
   * @param action recognized event.
   * @return effective change.
   */
  public static double award(ServerLevel level, UUID id, KarmaAction action) {
    return ChristmasData.get(level.getServer()).award(id, action, period(level), GameplayReloadListener.get(level.getServer()).karma());
  }
}
