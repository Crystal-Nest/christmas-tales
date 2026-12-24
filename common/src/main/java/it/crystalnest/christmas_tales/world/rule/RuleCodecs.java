package it.crystalnest.christmas_tales.world.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/**
 * Numeric constraints shared by the gameplay resources.
 */
final class RuleCodecs {
  /**
   * Signed karma thresholds, including fractional values.
   */
  static final Codec<Double> KARMA = Codec.doubleRange(-100, 100);

  /**
   * Finite scores, including penalties.
   */
  static final Codec<Double> SCORE = Codec.doubleRange(-Double.MAX_VALUE, Double.MAX_VALUE);

  /**
   * Nonnegative limits and damage amounts.
   */
  static final Codec<Double> NON_NEGATIVE = Codec.doubleRange(0, Double.MAX_VALUE);

  /**
   * Strictly positive attributes and distances.
   */
  static final Codec<Double> POSITIVE = Codec.doubleRange(Double.MIN_VALUE, Double.MAX_VALUE);

  /**
   * Closed unit interval for probabilities and resistance.
   */
  static final Codec<Double> PROBABILITY = Codec.doubleRange(0, 1);

  /**
   * Unsigned counters and time windows.
   */
  static final Codec<Integer> COUNT = integer(0, Integer.MAX_VALUE);

  /**
   * Positive weights, quantities and durations.
   */
  static final Codec<Integer> POSITIVE_COUNT = integer(1, Integer.MAX_VALUE);

  private RuleCodecs() {}

  /**
   * Rejects fractional or overflowing numbers before the integer conversion.
   *
   * @param min inclusive minimum.
   * @param max inclusive maximum.
   * @return bounded integer codec.
   */
  static Codec<Integer> integer(int min, int max) {
    return Codec.of(
      Codec.INT,
      Codec.doubleRange(min, max).comapFlatMap(
        value -> {
          if (Double.compare(value, Math.rint(value)) == 0) {
            return DataResult.success(value.intValue());
          }
          return DataResult.error(() -> "Expected an integer, got " + value);
        },
        Integer::doubleValue
      )
    );
  }
}
