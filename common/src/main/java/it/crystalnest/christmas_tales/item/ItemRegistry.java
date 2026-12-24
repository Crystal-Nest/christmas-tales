package it.crystalnest.christmas_tales.item;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.block.BlockRegistry;
import it.crystalnest.christmas_tales.entity.EntityTypeRegistry;
import it.crystalnest.cobweb.api.registry.CobwebEntry;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.BundleContents;

/**
 * Item registry.
 */
public final class ItemRegistry {
  /**
   * Item register.
   */
  private static final CobwebRegister.Items REGISTER = CobwebRegistry.ofItems(Constants.MOD_ID);

  /**
   * Gift box.
   */
  public static final CobwebEntry<BundleItem> GIFT_BOX = REGISTER.registerItem("gift_box", properties -> new BundleItem(properties.stacksTo(1).component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY)));

  /**
   * Placeable anonymous gift.
   */
  public static final CobwebEntry<WrappedGiftItem> WRAPPED_GIFT = REGISTER.registerItem("wrapped_gift", WrappedGiftItem::new);

  /**
   * Gift with a writable card.
   */
  public static final CobwebEntry<UnsignedGiftItem> UNSIGNED_GIFT = REGISTER.registerItem("unsigned_gift", UnsignedGiftItem::new);

  /**
   * Placeable gift with a signed card.
   */
  public static final CobwebEntry<WrappedGiftItem> SIGNED_GIFT = REGISTER.registerItem("signed_gift", WrappedGiftItem::new);

  /**
   * Portable Christmas tree topper.
   */
  public static final CobwebEntry<BlockItem> TOPPER = REGISTER.registerBlockItem("tree_topper", BlockRegistry.TOPPER, new Item.Properties().stacksTo(1));

  /**
   * Spawn egg for ordinary reindeer.
   */
  public static final CobwebEntry<SpawnEggItem> REINDEER_SPAWN_EGG = REGISTER.registerItem("reindeer_spawn_egg", properties -> new SpawnEggItem(properties.spawns(EntityTypeRegistry.REINDEER.get()).dispensed(DispenseBehaviorIds.SPAWN_EGG)));

  /**
   * Raw venison.
   */
  public static final CobwebEntry<Item> VENISON = REGISTER.registerItem("venison", properties -> new Item(properties.food(new FoodProperties(3, 1.8F, false))));

  /**
   * Cooked venison.
   */
  public static final CobwebEntry<Item> COOKED_VENISON = REGISTER.registerItem("cooked_venison", properties -> new Item(properties.food(new FoodProperties(8, 12.8F, false))));

  private ItemRegistry() {}

  /**
   * Called outside to load the class and register.
   */
  public static void register() {}
}
