package it.crystalnest.christmas_tales.world.rule;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

import java.util.function.DoubleUnaryOperator;

/**
 * Probability curves for normalized progress.
 */
public enum Interpolation implements StringRepresentable {
  /**
   * Uniform growth throughout the interval.
   */
  LINEAR("linear", t -> t),

  /**
   * Cubic transition with zero slope at both ends.
   */
  SMOOTHSTEP("smoothstep", t -> t * t * (3 - 2 * t)),

  /**
   * Slower initial growth favoring the lower band.
   */
  QUADRATIC("quadratic", t -> t * t),

  /**
   * Faster initial growth that slows towards the upper bound.
   */
  INVERSE_QUADRATIC("inverse_quadratic", t -> t * (2 - t)),

  /**
   * Half cosine transition with zero slope at both ends.
   */
  COSINE("cosine", t -> (1 - Math.cos(Math.PI * t)) / 2);

  /**
   * Data pack names of the supported curves.
   */
  public static final Codec<Interpolation> CODEC = StringRepresentable.fromEnum(Interpolation::values);

  /**
   * Serialized curve name.
   */
  private final String name;

  /**
   * Probability function on the unit interval.
   */
  private final DoubleUnaryOperator curve;

  /**
   * @param name serialized curve name.
   * @param curve probability function.
   */
  Interpolation(String name, DoubleUnaryOperator curve) {
    this.name = name;
    this.curve = curve;
  }

  @Override
  public @NonNull String getSerializedName() {
    return name;
  }

  /**
   * Computes the probability for a position within the interval.
   *
   * @param progress normalized position from zero to one inclusive.
   * @return probability from zero to one inclusive.
   */
  public double interpolate(double progress) {
    return curve.applyAsDouble(progress);
  }
}
