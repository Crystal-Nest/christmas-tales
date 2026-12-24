package it.crystalnest.christmas_tales.entity;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.entity.projectile.ThrownCoal;
import it.crystalnest.cobweb.api.registry.CobwebEntry;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * Entity type registry.
 */
public final class EntityTypeRegistry {
  /**
   * Entity types for Christmas Tales.
   */
  private static final CobwebRegister.Entities REGISTER = CobwebRegistry.ofEntityTypes(Constants.MOD_ID);

  /**
   * Adult and juvenile reindeer, including Rudolph.
   */
  public static final CobwebEntry<EntityType<Reindeer>> REINDEER = REGISTER.registerEntityType("reindeer", Reindeer::new, MobCategory.CREATURE, builder -> builder.sized(0.9F, 2.3F).eyeHeight(1.6F).clientTrackingRange(10));

  /**
   * Santa Claus.
   */
  public static final CobwebEntry<EntityType<SantaClaus>> SANTA_CLAUS = REGISTER.registerEntityType("santa_claus", SantaClaus::new, MobCategory.CREATURE, builder -> builder.sized(1.0F, 3.0F).eyeHeight(2.3F).clientTrackingRange(10).noLootTable());

  /**
   * Santa's sleigh.
   */
  public static final CobwebEntry<EntityType<Sleigh>> SLEIGH = REGISTER.registerEntityType("sleigh", Sleigh::new, MobCategory.MISC, builder -> builder.sized(1.9F, 1.55F).noLootTable().clientTrackingRange(12).updateInterval(2));

  /**
   * Krampus.
   */
  public static final CobwebEntry<EntityType<Krampus>> KRAMPUS = REGISTER.registerEntityType("krampus", Krampus::new, MobCategory.CREATURE, builder -> builder.sized(1.0F, 3.0F).eyeHeight(2.3F).clientTrackingRange(10));

  /**
   * Coal thrown by Krampus.
   */
  public static final CobwebEntry<EntityType<ThrownCoal>> THROWN_COAL = REGISTER.registerEntityType("thrown_coal", ThrownCoal::new, MobCategory.MISC, builder -> builder.noLootTable().sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(2));

  private EntityTypeRegistry() {}

  /**
   * Called outside to load the class and register.
   */
  public static void register() {}
}
