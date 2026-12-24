package it.crystalnest.christmas_tales.network.handler;

import it.crystalnest.christmas_tales.gift.Gifts;
import it.crystalnest.christmas_tales.item.ItemRegistry;
import it.crystalnest.christmas_tales.item.component.DataComponentRegistry;
import it.crystalnest.christmas_tales.item.component.GiftSeal;
import it.crystalnest.christmas_tales.karma.Karma;
import it.crystalnest.christmas_tales.network.packet.GiftResultPacket;
import it.crystalnest.christmas_tales.network.packet.GiftSession;
import it.crystalnest.christmas_tales.network.packet.Recipient;
import it.crystalnest.christmas_tales.network.packet.RecipientsPacket;
import it.crystalnest.christmas_tales.network.packet.SignGiftPacket;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;

/**
 * Server handler for gift signing.
 */
public final class GiftHandler {
  /**
   * Pending signing session per player.
   */
  private static final Map<ServerPlayer, Pending> pending = new WeakHashMap<>();

  private GiftHandler() {}

  /**
   * Sends a snapshot of known recipients for a draft in the player's hand.
   *
   * @param player signing player.
   * @param hand hand holding the gift.
   */
  public static void open(ServerPlayer player, InteractionHand hand) {
    ItemStack item = player.getItemInHand(hand);
    pending.remove(player);
    if (item.is(ItemRegistry.UNSIGNED_GIFT.get()) && player.isAlive() && !player.isSpectator()) {
      List<Recipient> recipients = ChristmasData.get(player.level().getServer()).names().entrySet().stream()
        .filter(entry -> !entry.getKey().equals(player.getUUID()))
        .map(entry -> new Recipient(entry.getKey(), entry.getValue()))
        .toList();
      if (recipients.isEmpty()) {
        player.sendSystemMessage(Component.translatable("gift.christmas_tales.nobody"));
      } else {
        GiftSession session = new GiftSession(UUID.randomUUID(), Gifts.claim(item, player).serial(), hand == InteractionHand.OFF_HAND);
        pending.put(player, new Pending(session, item));
        for (int start = 0; start < recipients.size(); start += RecipientsPacket.LIMIT) {
          int end = Math.min(start + RecipientsPacket.LIMIT, recipients.size());
          RecipientsPacket packet = new RecipientsPacket(session, start / RecipientsPacket.LIMIT, end == recipients.size(), recipients.subList(start, end));
          player.connection.send(new ClientboundCustomPayloadPacket(packet));
        }
      }
    }
  }

  /**
   * Consumes the matching interaction and replies only to its owner.
   *
   * @param player authenticated sender.
   * @param packet requested signature.
   */
  public static void handle(ServerPlayer player, SignGiftPacket packet) {
    Pending request = pending.get(player);
    if (request != null && request.session().equals(packet.session())) {
      pending.remove(player);
      boolean success = sign(player, packet, request.item());
      player.connection.send(new ClientboundCustomPayloadPacket(new GiftResultPacket(packet.session(), success)));
    }
  }

  /**
   * Rechecks the original stack, identity and recipient before changing the held item.
   *
   * @param player signing player.
   * @param packet requested signature.
   * @param original stack presented at the start of the interaction.
   * @return whether the server replaced the draft with a signed gift.
   */
  private static boolean sign(ServerPlayer player, SignGiftPacket packet, ItemStack original) {
    InteractionHand hand = packet.session().offhand() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
    ItemStack item = player.getItemInHand(hand);
    if (player.isAlive() && !player.isSpectator() && item == original && item.is(ItemRegistry.UNSIGNED_GIFT.get()) && !player.getUUID().equals(packet.recipient())) {
      GiftSeal seal = item.get(DataComponentRegistry.GIFT_SEAL.get());
      String message = packet.message();
      if (seal != null && seal.serial().equals(packet.session().serial()) && message.length() <= GiftSeal.Card.LIMIT && message.codePoints().noneMatch(Character::isISOControl)) {
        String name = ChristmasData.get(player.level().getServer()).name(packet.recipient());
        if (!name.isBlank()) {
          GiftSeal sender = new GiftSeal(seal.serial(), Optional.of(player.getUUID()), Karma.counts(player), Optional.empty());
          GiftSeal.Card card = new GiftSeal.Card(player.getGameProfile().name(), packet.recipient(), name, message);
          player.setItemInHand(hand, Gifts.sign(item, sender, card));
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Signing session and original held stack.
   *
   * @param session expected interaction.
   * @param item original draft.
   */
  private record Pending(GiftSession session, ItemStack item) {}
}
