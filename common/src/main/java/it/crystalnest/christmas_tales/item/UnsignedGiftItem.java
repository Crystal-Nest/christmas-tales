package it.crystalnest.christmas_tales.item;

import it.crystalnest.christmas_tales.network.handler.GiftHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

/**
 * Unplaceable gift with a blank card awaiting a recipient and signature.
 */
public final class UnsignedGiftItem extends Item {
  /**
   * @param properties item settings.
   */
  public UnsignedGiftItem(Properties properties) {
    super(properties.stacksTo(1));
  }

  @Override
  public @NonNull InteractionResult use(@NonNull Level level, @NonNull Player player, @NonNull InteractionHand hand) {
    if (player instanceof ServerPlayer signer && !player.isSpectator()) {
      GiftHandler.open(signer, hand);
    }
    return InteractionResult.SUCCESS;
  }

  @Override
  public boolean canFitInsideContainerItems() {
    return false;
  }
}
