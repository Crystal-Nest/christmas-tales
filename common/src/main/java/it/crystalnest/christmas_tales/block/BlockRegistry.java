package it.crystalnest.christmas_tales.block;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.sound.SoundRegistry;
import it.crystalnest.cobweb.api.registry.CobwebEntry;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.world.level.block.SoundType;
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
   * Sound type for placed gifts.
   */
  private static final SoundType PAPER = new SoundType(1, 1.25F, SoundRegistry.GIFT_BREAK, SoundType.WOOL.getStepSound(), SoundRegistry.GIFT_PLACE, SoundType.WOOL.getHitSound(), SoundType.WOOL.getFallSound());

  /**
   * Shared block for wrapped and signed gifts.
   */
  public static final CobwebEntry<GiftBlock> GIFT = REGISTER.registerBlock("gift", properties -> new GiftBlock(properties.noOcclusion().instabreak().sound(PAPER).pushReaction(PushReaction.IMMOVEABLE).noLootTable()));

  /**
   * Higher pitched metal sounds for the topper.
   */
  private static final SoundType TOPPER_SOUND = new SoundType(
    SoundType.METAL.getVolume(),
    SoundType.METAL.getPitch() * 1.18F,
    SoundType.METAL.getBreakSound(),
    SoundType.METAL.getStepSound(),
    SoundType.METAL.getPlaceSound(),
    SoundType.METAL.getHitSound(),
    SoundType.METAL.getFallSound()
  );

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
