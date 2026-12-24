package it.crystalnest.christmas_tales.network.handler;

import it.crystalnest.christmas_tales.client.screen.GiftCardScreen;
import it.crystalnest.christmas_tales.client.screen.RecipientScreen;
import it.crystalnest.christmas_tales.network.packet.GiftResultPacket;
import it.crystalnest.christmas_tales.network.packet.GiftSession;
import it.crystalnest.christmas_tales.network.packet.Recipient;
import it.crystalnest.christmas_tales.network.packet.RecipientsPacket;
import net.minecraft.client.Minecraft;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Client handler for gift recipients and signing results.
 */
public final class GiftClientHandler {
  /**
   * Profiles received for the current interaction.
   */
  private static final List<Recipient> profiles = new ArrayList<>();

  /**
   * Interaction awaiting more profiles.
   */
  @Nullable
  private static GiftSession session;

  private GiftClientHandler() {}

  /**
   * Releases unfinished batches on disconnect or replacement.
   */
  public static void clear() {
    session = null;
    profiles.clear();
  }

  /**
   * Opens the picker only after receiving every group for the same interaction.
   *
   * @param packet next recipient group.
   */
  public static void handle(RecipientsPacket packet) {
    if (packet.index() == 0) {
      clear();
      session = packet.session();
    }
    if (packet.session().equals(session)) {
      if (packet.index() == profiles.size() / RecipientsPacket.LIMIT && (packet.last() || packet.entries().size() == RecipientsPacket.LIMIT)) {
        profiles.addAll(packet.entries());
        if (packet.last()) {
          Minecraft.getInstance().gui.setScreen(new RecipientScreen(packet.session(), profiles));
          clear();
        }
      } else {
        clear();
      }
    }
  }

  /**
   * Routes confirmation to the active card editor.
   *
   * @param packet server response.
   */
  public static void handle(GiftResultPacket packet) {
    if (Minecraft.getInstance().gui.screen() instanceof GiftCardScreen screen) {
      screen.finish(packet);
    }
  }
}
