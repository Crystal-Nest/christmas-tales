package it.crystalnest.christmas_tales.block.entity;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.block.BlockRegistry;
import it.crystalnest.cobweb.api.registry.CobwebEntry;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.Set;

/**
 * Block entity type registry.
 */
public final class BlockEntityRegistry {
  /**
   * Block entity type register.
   */
  private static final CobwebRegister<BlockEntityType<?>> REGISTER = CobwebRegistry.of(Registries.BLOCK_ENTITY_TYPE, Constants.MOD_ID);

  /**
   * Gift block entity type.
   */
  public static final CobwebEntry<BlockEntityType<GiftBlockEntity>> GIFT = REGISTER.register("gift", () -> new BlockEntityType<>(GiftBlockEntity::new, Set.of(BlockRegistry.GIFT.get())));

  /**
   * Topper identity storage.
   */
  public static final CobwebEntry<BlockEntityType<TreeTopperBlockEntity>> TOPPER = REGISTER.register("tree_topper", () -> new BlockEntityType<>(TreeTopperBlockEntity::new, Set.of(BlockRegistry.TOPPER.get())));

  private BlockEntityRegistry() {}

  /**
   * Called outside to load the class and register.
   */
  public static void register() {}
}
