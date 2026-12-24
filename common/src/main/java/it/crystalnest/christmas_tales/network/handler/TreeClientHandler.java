package it.crystalnest.christmas_tales.network.handler;

import it.crystalnest.christmas_tales.client.screen.TreeScreen;
import it.crystalnest.christmas_tales.network.packet.TreePacket;
import net.minecraft.client.Minecraft;

/**
 * Client handler for Christmas tree snapshots.
 */
public final class TreeClientHandler {
  private TreeClientHandler() {}

  /**
   * Opens the Christmas tree screen.
   *
   * @param packet tree snapshot.
   */
  public static void handle(TreePacket packet) {
    Minecraft.getInstance().gui.setScreen(new TreeScreen(packet));
  }
}
