package it.crystalnest.christmas_tales.gift;

import it.crystalnest.christmas_tales.block.GiftBlock;
import it.crystalnest.christmas_tales.block.entity.GiftBlockEntity;
import it.crystalnest.christmas_tales.item.ItemRegistry;
import it.crystalnest.christmas_tales.item.component.DataComponentRegistry;
import it.crystalnest.christmas_tales.item.component.GiftSeal;
import it.crystalnest.christmas_tales.karma.Karma;
import it.crystalnest.christmas_tales.sound.SoundRegistry;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Gift preparation, attribution and opening utilities.
 */
public final class Gifts {
  private Gifts() {}

  /**
   * Builds the localized label, keeping player names literal.
   *
   * @param seal signed gift identity.
   * @param card public card.
   * @param opened whether to use the chat header.
   * @return formatted header.
   */
  private static Component header(GiftSeal seal, GiftSeal.Card card, boolean opened) {
    return Component.translatable(
      opened ? "gift.christmas_tales.header" : "gift.christmas_tales.label",
      (seal.sender().isEmpty() ? Component.translatable("entity.christmas_tales.santa_claus") : Component.literal(card.author())).withStyle(ChatFormatting.ITALIC),
      (card.name().isEmpty() ? Component.translatable("gift.christmas_tales.traveler") : Component.literal(card.name())).withStyle(ChatFormatting.ITALIC)
    );
  }

  /**
   * Localizes Santa's greeting while preserving player text verbatim.
   *
   * @param seal signed gift identity.
   * @param card signed message.
   * @return the greeting or an empty result for a blank player card.
   */
  private static Optional<Component> message(GiftSeal seal, GiftSeal.Card card) {
    if (seal.sender().isEmpty()) {
      return Optional.of(Component.translatable("gift.christmas_tales.greeting"));
    }
    return card.message().isBlank() ? Optional.empty() : Optional.of(Component.literal(card.message()));
  }

  /**
   * Wraps the supplied contents in dyed paper.
   *
   * @param contents items copied from the filled box.
   * @param dyes paper colors to mix.
   * @return wrapped gift with concealed contents.
   */
  public static ItemStack wrap(List<ItemStack> contents, List<DyeColor> dyes) {
    ItemStack item = new ItemStack(ItemRegistry.WRAPPED_GIFT.get());
    item.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(contents));
    item.set(DataComponents.DYED_COLOR, DyedItemColor.applyDyes((DyedItemColor) null, dyes));
    item.set(DataComponents.TOOLTIP_DISPLAY, TooltipDisplay.DEFAULT.withHidden(DataComponents.CONTAINER, true).withHidden(DataComponents.DYED_COLOR, true));
    return item;
  }

  /**
   * Attributes a newly crafted gift once, leaving existing seals intact when recoloring.
   *
   * @param item recipe result or previously unclaimed draft.
   * @param sender player claiming the gift.
   * @return existing or newly assigned seal.
   */
  public static GiftSeal claim(ItemStack item, ServerPlayer sender) {
    GiftSeal seal = item.get(DataComponentRegistry.GIFT_SEAL.get());
    if (seal == null) {
      seal = new GiftSeal(UUID.randomUUID(), Optional.of(sender.getUUID()), Karma.counts(sender), Optional.empty());
      item.set(DataComponentRegistry.GIFT_SEAL.get(), seal);
    }
    return seal;
  }

  /**
   * Applies an immutable signature after the server validates the draft.
   *
   * @param draft unsigned stack.
   * @param identity identity of the signed gift.
   * @param card card to display.
   * @return signed copy retaining the original contents and paper.
   */
  public static ItemStack sign(ItemStack draft, GiftSeal identity, GiftSeal.Card card) {
    ItemStack signed = draft.transmuteCopy(ItemRegistry.SIGNED_GIFT.get(), 1);
    GiftSeal seal = new GiftSeal(identity.serial(), identity.sender(), identity.credit(), Optional.of(card));
    signed.set(DataComponentRegistry.GIFT_SEAL.get(), seal);
    List<Component> label = new ArrayList<>();
    label.add(header(seal, card, false));
    message(seal, card).ifPresent(label::add);
    signed.set(DataComponents.LORE, new ItemLore(label));
    return signed;
  }

  /**
   * Returns the opaque wrapping color.
   *
   * @param stack gift stack.
   * @return paper color or opaque white.
   */
  public static int paper(ItemStack stack) {
    return DyedItemColor.getOrDefault(stack, -1);
  }

  /**
   * Shows only the public label of a signed gift under the crosshair.
   *
   * @param player observer.
   */
  public static void showLabel(ServerPlayer player) {
    if (
      !player.isSpectator() &&
      player.pick(player.blockInteractionRange(), 1, false) instanceof BlockHitResult hit &&
      hit.getType() == HitResult.Type.BLOCK &&
      player.level().getBlockState(hit.getBlockPos()).getValueOrElse(GiftBlock.SIGNED, false) &&
      player.level().getBlockEntity(hit.getBlockPos()) instanceof GiftBlockEntity storage &&
      storage.seal() instanceof GiftSeal seal
    ) {
      seal.card().ifPresent(card -> player.sendOverlayMessage(header(seal, card, false)));
    }
  }

  /**
   * Unwraps the gift and applies karma on the first redemption of its serial.
   *
   * @param player player taking the contents.
   * @param gift sealed stack removed from the world.
   */
  public static void open(ServerPlayer player, ItemStack gift) {
    GiftSeal seal = gift.get(DataComponentRegistry.GIFT_SEAL.get());
    ItemContainerContents contents = gift.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
    if (contents.nonEmptyItemCopyStream().findAny().isPresent() && (seal == null || ChristmasData.get(player.level().getServer()).openGift(seal.serial()))) {
      player.level().playSound(null, player.blockPosition(), SoundRegistry.GIFT_OPEN, SoundSource.PLAYERS, 1, 1);
      if (seal != null) {
        if (Karma.counts(player) && seal.sender().filter(player.getUUID()::equals).isEmpty()) {
          if (seal.credit()) {
            seal.sender().ifPresent(sender -> Karma.award(player.level(), sender, KarmaAction.GIVE_GIFT));
          }
          if (seal.card().isPresent() && !seal.card().get().recipient().equals(player.getUUID())) {
            Karma.award(player, KarmaAction.OPEN_OTHERS_GIFT);
          }
        }
        seal.card().ifPresent(card -> {
          player.sendSystemMessage(header(seal, card, true));
          message(seal, card).ifPresent(player::sendSystemMessage);
        });
      }
      contents.nonEmptyItemCopyStream().forEach(stack -> player.getInventory().placeItemBackInInventory(stack, Prediction.SERVER_ONLY));
    }
  }
}
