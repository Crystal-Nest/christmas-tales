package it.crystalnest.christmas_tales.recipe;

import it.crystalnest.christmas_tales.gift.Gifts;
import it.crystalnest.christmas_tales.item.ItemRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Crafting recipe for wrapping, dyeing and labeling gifts.
 */
public final class GiftRecipe extends CustomRecipe {
  @Override
  public boolean matches(@NonNull CraftingInput input, @NonNull Level level) {
    return !assemble(input).isEmpty();
  }

  @Override
  public @NonNull ItemStack assemble(CraftingInput input) {
    ItemStack bag = ItemStack.EMPTY;
    ItemStack parcel = ItemStack.EMPTY;
    List<DyeColor> dyes = new ArrayList<>();
    boolean paper = false;
    boolean thread = false;
    for (ItemStack stack : input.items()) {
      if (stack.is(ItemRegistry.GIFT_BOX.get())) {
        bag = stack;
      } else if (stack.is(ItemRegistry.WRAPPED_GIFT.get()) || stack.is(ItemRegistry.UNSIGNED_GIFT.get()) || stack.is(ItemRegistry.SIGNED_GIFT.get())) {
        parcel = stack;
      } else if (stack.is(Items.PAPER)) {
        paper = true;
      } else if (stack.is(Items.STRING)) {
        thread = true;
      } else if (stack.has(DataComponents.DYE)) {
        dyes.add(stack.get(DataComponents.DYE));
      }
    }
    int slots = input.ingredientCount();
    if (!dyes.isEmpty()) {
      BundleContents contents = bag.getOrDefault(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY);
      if (paper && !contents.isEmpty() && slots == dyes.size() + 2) {
        return Gifts.wrap(contents.itemCopyStream().toList(), dyes);
      }
      if (!parcel.isEmpty() && slots == dyes.size() + 1) {
        return DyedItemColor.applyDyes(parcel, dyes);
      }
    } else if (paper && thread && parcel.is(ItemRegistry.WRAPPED_GIFT.get()) && slots == 3) {
      return parcel.transmuteCopy(ItemRegistry.UNSIGNED_GIFT.get(), 1);
    }
    return ItemStack.EMPTY;
  }

  @Override
  public @NonNull RecipeSerializer<GiftRecipe> getSerializer() {
    return RecipeSerializerRegistry.PREPARE_GIFT.get();
  }
}
