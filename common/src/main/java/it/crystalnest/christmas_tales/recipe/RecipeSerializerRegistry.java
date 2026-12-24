package it.crystalnest.christmas_tales.recipe;

import com.mojang.serialization.MapCodec;
import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.cobweb.api.registry.CobwebEntry;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * Recipe serializer registry.
 */
public final class RecipeSerializerRegistry {
  /**
   * Recipe serializer register.
   */
  private static final CobwebRegister<RecipeSerializer<?>> REGISTER = CobwebRegistry.of(Registries.RECIPE_SERIALIZER, Constants.MOD_ID);

  /**
   * Gift recipe serializer.
   */
  public static final CobwebEntry<RecipeSerializer<GiftRecipe>> PREPARE_GIFT = REGISTER.register("prepare_gift", () -> new RecipeSerializer<>(MapCodec.unit(GiftRecipe::new), StreamCodec.unit(new GiftRecipe())));

  private RecipeSerializerRegistry() {}

  /**
   * Called outside to load the class and register.
   */
  public static void register() {}
}
