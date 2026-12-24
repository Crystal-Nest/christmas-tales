package it.crystalnest.christmas_tales.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import it.crystalnest.christmas_tales.item.ItemRegistry;
import net.minecraft.client.gui.BundleMouseActions;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Injects into {@link BundleMouseActions} to enable selection inside gift boxes.
 */
@Mixin(BundleMouseActions.class)
public abstract class BundleMouseActionsMixin {
  /**
   * Modifies the return value of {@link BundleMouseActions#matches(Slot)}.<br>
   * Enables the vanilla slot actions for gift boxes without adding them to the bundle tag.
   *
   * @param original whether the slot already supports bundle actions.
   * @param slot inventory slot.
   * @return whether the slot supports bundle actions.
   */
  @ModifyReturnValue(method = "matches", at = @At("RETURN"))
  private boolean modifyMatches(boolean original, Slot slot) {
    return original || slot.getItem().is(ItemRegistry.GIFT_BOX.get());
  }
}
