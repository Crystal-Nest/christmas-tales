package it.crystalnest.christmas_tales.world.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.RandomSource;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Gift intervals.
 *
 * @param interpolation shared interpolation for overlapping intervals.
 * @param bands ordered intervals covering zero through 100.
 */
public record GiftBands(Interpolation interpolation, List<Band> bands) {
  /**
   * Reserved name of the vanilla loot table for negative karma.
   */
  public static final String NAUGHTY = "naughty";

  /**
   * Allowed characters in a gift band name.
   */
  private static final Pattern BAND_NAME = Pattern.compile("[a-z0-9_]+");

  /**
   * Codec for the gift intervals.
   */
  public static final Codec<GiftBands> CODEC = RecordCodecBuilder.<GiftBands>create(
    instance -> instance.group(
      Interpolation.CODEC.fieldOf("interpolation").forGetter(GiftBands::interpolation),
      Band.CODEC.listOf().fieldOf("bands").forGetter(GiftBands::bands)
    ).apply(instance, GiftBands::new)
  ).validate(GiftBands::validate);

  /**
   * Checks coverage, ordering and overlap of the gift intervals.
   *
   * @return the validated definition or its rejection reason.
   */
  private DataResult<GiftBands> validate() {
    if (bands.isEmpty() || bands.getFirst().min() > 0 || bands.getFirst().max() <= 0 || Double.compare(bands.getLast().max(), 100) != 0) {
      return DataResult.error(() -> "Gift bands must cover zero through 100");
    }
    for (int i = 1; i < bands.size(); i++) {
      Band previous = bands.get(i - 1);
      Band current = bands.get(i);
      if (current.min() < 0 || current.min() <= previous.min() || current.max() <= previous.max() || current.min() > previous.max()) {
        return DataResult.error(() -> "Unordered or disjoint band " + current.name());
      }
      if (i >= 2 && current.min() < bands.get(i - 2).max()) {
        return DataResult.error(() -> "Triple overlap at " + current.name());
      }
    }
    return DataResult.success(this);
  }

  /**
   * Selects the gift band for a karma score. Negative scores share the first overlap with {@link #NAUGHTY}.<br>
   * A shared endpoint without an overlap belongs to the higher band.
   *
   * @param karma player score at the time of the roll.
   * @param random source for overlapping bands.
   * @return selected catalog name or {@link #NAUGHTY}.
   */
  public String select(double karma, RandomSource random) {
    if (karma < 0) {
      Band first = bands.getFirst();
      return karma > first.min() && random.nextDouble() < interpolation.interpolate(1 - karma / first.min()) ? first.name() : NAUGHTY;
    }
    for (int i = 1; i < bands.size(); i++) {
      Band lower = bands.get(i - 1);
      Band upper = bands.get(i);
      if (karma < upper.min()) {
        return lower.name();
      }
      if (karma < lower.max()) {
        double progress = (karma - upper.min()) / (lower.max() - upper.min());
        return random.nextDouble() < interpolation.interpolate(progress) ? upper.name() : lower.name();
      }
    }
    return bands.getLast().name();
  }

  /**
   * Karma interval for a gift catalog.
   *
   * @param name catalog name without path or extension.
   * @param min lower bound.
   * @param max upper bound.
   */
  public record Band(String name, double min, double max) {
    /**
     * Codec for the karma interval for a gift catalog.
     */
    public static final Codec<Band> CODEC = RecordCodecBuilder.<Band>create(
      instance -> instance.group(
        Codec.STRING.fieldOf("name").forGetter(Band::name),
        Codec.doubleRange(-100, 100).fieldOf("min").forGetter(Band::min),
        Codec.doubleRange(0, 100).fieldOf("max").forGetter(Band::max)
      ).apply(instance, Band::new)
    ).validate(Band::validate);

    /**
     * Validates the interval bounds.
     *
     * @return the validated definition or its rejection reason.
     */
    private DataResult<Band> validate() {
      if (NAUGHTY.equals(name) || !BAND_NAME.matcher(name).matches() || min >= max) {
        return DataResult.error(() -> "Invalid band " + name);
      }
      return DataResult.success(this);
    }
  }
}
