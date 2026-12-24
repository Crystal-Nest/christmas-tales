package it.crystalnest.christmas_tales.client.gui;

import it.crystalnest.christmas_tales.item.ItemRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.BundleMouseActions;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;

/**
 * Bundle scrolling and selection for gift boxes.
 */
public final class GiftBoxMouseActions extends BundleMouseActions {
  /**
   * @param minecraft current client.
   */
  private GiftBoxMouseActions(Minecraft minecraft) {
    super(minecraft);
  }

  /**
   * Installs the gift box actions after the container resets its mouse handlers.
   *
   * @param screen initialized screen.
   */
  public static void register(Screen screen) {
    if (screen instanceof AbstractContainerScreen<?> container) {
      container.addItemSlotMouseAction(new GiftBoxMouseActions(Minecraft.getInstance()));
    }
  }

  @Override
  public boolean matches(Slot slot) {
    return slot.getItem().is(ItemRegistry.GIFT_BOX.get());
  }
}
