package it.crystalnest.christmas_tales.item.component;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.cobweb.api.registry.CobwebEntry;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;

import java.util.UUID;

/**
 * Data component type registry.
 */
public final class DataComponentRegistry {
  /**
   * Data component type register.
   */
  private static final CobwebRegister<DataComponentType<?>> REGISTER = CobwebRegistry.of(Registries.DATA_COMPONENT_TYPE, Constants.MOD_ID);

  /**
   * Gift identity and optional signed card.
   */
  public static final CobwebEntry<DataComponentType<GiftSeal>> GIFT_SEAL = REGISTER.register("gift_seal", () -> DataComponentType.<GiftSeal>builder().persistent(GiftSeal.CODEC).build());

  /**
   * Stable identity of a collected topper.
   */
  public static final CobwebEntry<DataComponentType<UUID>> TOPPER_ID = REGISTER.register("topper_id", () -> DataComponentType.<UUID>builder().persistent(UUIDUtil.CODEC).build());

  private DataComponentRegistry() {}

  /**
   * Called outside to load the class and register.
   */
  public static void register() {}
}
