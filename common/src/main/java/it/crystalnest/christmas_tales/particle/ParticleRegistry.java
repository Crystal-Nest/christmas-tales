package it.crystalnest.christmas_tales.particle;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.cobweb.api.registry.CobwebEntry;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

/**
 * Particle registry.
 */
public final class ParticleRegistry {

  /**
   * Particle types for Christmas Tales.
   */
  private static final CobwebRegister<ParticleType<?>> REGISTER = CobwebRegistry.of(Registries.PARTICLE_TYPE, Constants.MOD_ID);

  /**
   * Red spark above a newly delivered present.
   */
  public static final CobwebEntry<SimpleParticleType> GIFT_SPARKLE = REGISTER.register("gift_sparkle", () -> new SimpleParticleType(false) {});

  private ParticleRegistry() {}

  /**
   * Called outside to load the class and register.
   */
  public static void register() {}
}
