package it.crystalnest.christmas_tales.handler;

import it.crystalnest.christmas_tales.gift.Gifts;
import it.crystalnest.christmas_tales.karma.Karma;
import it.crystalnest.christmas_tales.karma.Village;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Server tick handler for the calendar and player profiles.
 */
public final class ServerTickHandler {
  private ServerTickHandler() {}

  /**
   * Processes visits and settles the previous day before registering the new day's participants.
   *
   * @param server server completing its tick.
   */
  public static void handle(MinecraftServer server) {
    ChristmasData data = ChristmasData.get(server);
    long period = Karma.period(server.overworld());
    data.visit(server.overworld());
    data.settle(period, GameplayReloadListener.get(server).karma());
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      data.observe(player.getUUID(), player.getGameProfile().name(), period, Karma.counts(player));
      if (player.tickCount % 10 == 0) {
        Gifts.showLabel(player);
      }
      if (player.tickCount % 20 == 0) {
        Village.checkRaids(player);
      }
      if (player.tickCount % 1200 == 0) {
        data.prune(player.getUUID(), player.level().getGameTime());
      }
    }
  }
}
