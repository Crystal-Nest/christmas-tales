package it.crystalnest.christmas_tales.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.GlowParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;
import org.jspecify.annotations.NonNull;

/**
 * Provider for red delivery sparks with vanilla glow rendering.
 */
public final class GiftSparkleProvider extends GlowParticle.ElectricSparkProvider {

  /**
   * @param sprites sprites loaded for the delivery effect.
   */
  public GiftSparkleProvider(SpriteSet sprites) {
    super(sprites);
  }

  @Override
  public @NonNull GlowParticle createParticle(@NonNull SimpleParticleType options, @NonNull ClientLevel level, double x, double y, double z, double xAux, double yAux, double zAux, @NonNull RandomSource random) {
    GlowParticle spark = (GlowParticle) super.createParticle(options, level, x, y, z, xAux, yAux, zAux, random);
    spark.setColor(1.0F, 0.18F, 0.32F);
    spark.setLifetime(12 + random.nextInt(9));
    return spark;
  }
}
