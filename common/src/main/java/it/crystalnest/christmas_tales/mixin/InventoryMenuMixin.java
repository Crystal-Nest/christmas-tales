package it.crystalnest.christmas_tales.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.crystalnest.christmas_tales.gift.Gifts;
import it.crystalnest.christmas_tales.item.ItemRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Injects into {@link InventoryMenu} to record the original sender before a quick transfer.
 */
@Mixin(InventoryMenu.class)
public abstract class InventoryMenuMixin {
  /**
   * Wraps the call to {@link InventoryMenu#moveItemStackTo(ItemStack, int, int, boolean)} inside the method {@link InventoryMenu#quickMoveStack(Player, int)}.<br>
   * Claims a wrapped gift before the transfer copies it, leaving the crafting result unchanged if the inventory is full.
   *
   * @param instance inventory menu.
   * @param stack crafting result.
   * @param startSlot first destination slot.
   * @param endSlot exclusive end of the destination range.
   * @param backwards whether to search backwards.
   * @param original original transfer.
   * @param player crafting player.
   * @param slotIndex source slot.
   * @return whether the transfer succeeded.
   */
  @WrapOperation(method = "quickMoveStack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/InventoryMenu;moveItemStackTo(Lnet/minecraft/world/item/ItemStack;IIZ)Z", ordinal = 0))
  private boolean wrapMoveItemStackTo(InventoryMenu instance, ItemStack stack, int startSlot, int endSlot, boolean backwards, Operation<Boolean> original, Player player, int slotIndex) {
    if (slotIndex == 0 && player instanceof ServerPlayer sender && stack.is(ItemRegistry.WRAPPED_GIFT.get())) {
      ItemStack copy = stack.copy();
      Gifts.claim(copy, sender);
      boolean moved = original.call(instance, copy, startSlot, endSlot, backwards);
      if (moved) {
        stack.setCount(copy.getCount());
      }
      return moved;
    }
    return original.call(instance, stack, startSlot, endSlot, backwards);
  }
}
