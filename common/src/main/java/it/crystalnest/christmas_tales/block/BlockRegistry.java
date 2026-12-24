package it.crystalnest.christmas_tales.block;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.cobweb.api.registry.CobwebEntry;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.material.PushReaction;

/**
 * Block registry.
 */
public final class BlockRegistry {
  /**
   * Block register.
   */
  private static final CobwebRegister.Blocks REGISTER = CobwebRegistry.ofBlocks(Constants.MOD_ID);

  /**
   * Sound set for placed gifts.
   */
  private static final ResourceKey<BlockSoundSet> PAPER = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "gift"));

  /**
   * Shared block for wrapped and signed gifts.
   */
  public static final CobwebEntry<GiftBlock> GIFT = REGISTER.registerBlock("gift", properties -> new GiftBlock(properties.noOcclusion().instabreak().sound(PAPER).pushReaction(PushReaction.IMMOVEABLE).noLootTable()));

  /**
   * Higher pitched metal sounds for the topper.
   */
  private static final ResourceKey<BlockSoundSet> TOPPER_SOUND = ResourceKey.create(Registries.BLOCK_SOUND_SET, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "tree_topper"));

  /**
   * Tree registration point.
   */
  public static final CobwebEntry<TreeTopperBlock> TOPPER = REGISTER.registerBlock(
    "tree_topper",
    properties -> new TreeTopperBlock(properties.noOcclusion().instabreak().sound(TOPPER_SOUND).lightLevel(state -> state.getValue(TreeTopperBlock.ACTIVE) ? 15 : 4).pushReaction(PushReaction.IMMOVEABLE).noLootTable())
  );

  private BlockRegistry() {}

  /**
   * Called outside to load the class and register.
   */
  public static void register() {}
}
