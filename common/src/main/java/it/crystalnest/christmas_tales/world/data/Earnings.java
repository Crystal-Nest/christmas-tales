package it.crystalnest.christmas_tales.world.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;

import java.util.EnumMap;
import java.util.Map;

/**
 * Gross gains and successful awards in one accounting window.
 *
 * @param period midnight or lunar cycle index.
 * @param gain total positive karma awarded.
 * @param counts successful awards per action.
 */
record Earnings(long period, double gain, Map<KarmaAction, Integer> counts) {
  /**
   * Unused budget before the first award.
   */
  static final Earnings EMPTY = new Earnings(Long.MIN_VALUE, 0, Map.of());

  /**
   * Persistent accounting window.
   */
  static final Codec<Earnings> CODEC = RecordCodecBuilder.create(
    instance -> instance.group(
      Codec.LONG.fieldOf("period").forGetter(Earnings::period),
      Codec.DOUBLE.fieldOf("gain").forGetter(Earnings::gain),
      Codec.unboundedMap(KarmaAction.CODEC, Codec.INT).fieldOf("counts").forGetter(Earnings::counts)
    ).apply(instance, Earnings::new)
  );

  /**
   * Returns the available gross gain without reopening an earlier window on clock rewind.
   *
   * @param index current period.
   * @param action action to evaluate.
   * @param events maximum successful occurrences.
   * @param cap gross gain limit.
   * @return remaining allowance or zero when either limit has been reached.
   */
  double available(long index, KarmaAction action, int events, double cap) {
    if (index > period) {
      return events > 0 ? cap : 0;
    }
    return counts.getOrDefault(action, 0) < events ? Math.max(0, cap - gain) : 0;
  }

  /**
   * Records a successful award, advancing the window only when time moves forward.
   *
   * @param index current period.
   * @param action credited action.
   * @param points effective positive change.
   * @return updated accounting window.
   */
  Earnings credit(long index, KarmaAction action, double points) {
    if (index <= period) {
      Map<KarmaAction, Integer> updated = new EnumMap<>(KarmaAction.class);
      updated.putAll(counts);
      updated.merge(action, 1, Integer::sum);
      return new Earnings(period, gain + points, Map.copyOf(updated));
    }
    return new Earnings(index, points, Map.of(action, 1));
  }
}
