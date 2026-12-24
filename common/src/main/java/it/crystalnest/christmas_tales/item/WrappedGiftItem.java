package it.crystalnest.christmas_tales.item;

import it.crystalnest.christmas_tales.block.BlockRegistry;
import it.crystalnest.christmas_tales.gift.Gifts;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

/**
 * Sealed present that can be placed but cannot be nested inside a bundle.
 */
public final class WrappedGiftItem extends BlockItem {
  /**
   * @param properties item settings.
   */
  public WrappedGiftItem(Properties properties) {
    super(BlockRegistry.GIFT.get(), properties.stacksTo(1));
  }

  @Override
  public boolean isFoil(ItemStack stack) {
    return stack.is(ItemRegistry.SIGNED_GIFT.get()) || super.isFoil(stack);
  }

  @Override
  public boolean canFitInsideContainerItems() {
    return false;
  }

  @Override
  public void onCraftedBy(@NonNull ItemStack stack, @NonNull Player player) {
    super.onCraftedBy(stack, player);
    if (player instanceof ServerPlayer sender) {
      Gifts.claim(stack, sender);
    }
  }
}
