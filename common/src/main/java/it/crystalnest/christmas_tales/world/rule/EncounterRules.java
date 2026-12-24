package it.crystalnest.christmas_tales.world.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.List;

/**
 * Full moon timing and encounter parameters.
 *
 * @param midnightGrace eligibility window after midnight in ticks.
 * @param santa flyover settings.
 * @param krampus manifestation and combat settings.
 */
public record EncounterRules(int midnightGrace, Santa santa, Krampus krampus) {
  /**
   * Codec for the full moon timing and encounter parameters.
   */
  public static final Codec<EncounterRules> CODEC = RecordCodecBuilder.create(
    instance -> instance.group(
      RuleCodecs.integer(0, 5999).fieldOf("midnight_grace").forGetter(EncounterRules::midnightGrace),
      Santa.CODEC.fieldOf("santa").forGetter(EncounterRules::santa),
      Krampus.CODEC.fieldOf("krampus").forGetter(EncounterRules::krampus)
    ).apply(instance, EncounterRules::new)
  );

  /**
   * Santa flyover timing and route.
   *
   * @param passDelay maximum flight delay in ticks.
   * @param groupRadius horizontal grouping radius in blocks.
   * @param passDuration flight duration in ticks.
   * @param minAltitude lowest altitude above terrain.
   * @param maxAltitude highest altitude above terrain.
   * @param minOffset smallest horizontal offset.
   * @param maxOffset largest horizontal offset.
   */
  public record Santa(int passDelay, int groupRadius, int passDuration, int minAltitude, int maxAltitude, int minOffset, int maxOffset) {
    /**
     * Codec for the Santa flyover timing and route.
     */
    public static final Codec<Santa> CODEC = RecordCodecBuilder.<Santa>create(
      instance -> instance.group(
        RuleCodecs.integer(0, 5999).fieldOf("pass_delay").forGetter(Santa::passDelay),
        RuleCodecs.POSITIVE_COUNT.fieldOf("group_radius").forGetter(Santa::groupRadius),
        RuleCodecs.POSITIVE_COUNT.fieldOf("pass_duration").forGetter(Santa::passDuration),
        RuleCodecs.POSITIVE_COUNT.fieldOf("min_altitude").forGetter(Santa::minAltitude),
        RuleCodecs.integer(1, Integer.MAX_VALUE - 1).fieldOf("max_altitude").forGetter(Santa::maxAltitude),
        RuleCodecs.COUNT.fieldOf("min_offset").forGetter(Santa::minOffset),
        RuleCodecs.integer(0, Integer.MAX_VALUE - 1).fieldOf("max_offset").forGetter(Santa::maxOffset)
      ).apply(instance, Santa::new)
    ).validate(Santa::validate);

    /**
     * Validates the altitude and offset ranges.
     *
     * @return the validated definition or its rejection reason.
     */
    private DataResult<Santa> validate() {
      if (minAltitude > maxAltitude || minOffset > maxOffset) {
        return DataResult.error(() -> "Reversed altitude or offset range");
      }
      return DataResult.success(this);
    }
  }

  /**
   * Krampus manifestation and combat settings.
   *
   * @param delay maximum manifestation delay in ticks.
   * @param chance replacement probability curve.
   * @param health base maximum health.
   * @param meleeDamage base melee damage.
   * @param coalDamage base projectile damage.
   * @param power power tiers ordered by decreasing karma.
   * @param loseSight ticks without sight before retreat.
   * @param losePlayer ticks without the target before retreat.
   * @param retryInterval ticks between spawn attempts.
   */
  public record Krampus(int delay, Chance chance, double health, double meleeDamage, double coalDamage, List<Power> power, int loseSight, int losePlayer, int retryInterval) {
    /**
     * Codec for the Krampus manifestation and combat settings.
     */
    public static final Codec<Krampus> CODEC = RecordCodecBuilder.<Krampus>create(
      instance -> instance.group(
        RuleCodecs.integer(0, 5999).fieldOf("delay").forGetter(Krampus::delay),
        Chance.CODEC.fieldOf("chance").forGetter(Krampus::chance),
        RuleCodecs.POSITIVE.fieldOf("health").forGetter(Krampus::health),
        RuleCodecs.NON_NEGATIVE.fieldOf("melee_damage").forGetter(Krampus::meleeDamage),
        RuleCodecs.NON_NEGATIVE.fieldOf("coal_damage").forGetter(Krampus::coalDamage),
        Power.CODEC.listOf().fieldOf("power").forGetter(Krampus::power),
        RuleCodecs.POSITIVE_COUNT.fieldOf("lose_sight").forGetter(Krampus::loseSight),
        RuleCodecs.POSITIVE_COUNT.fieldOf("lose_player").forGetter(Krampus::losePlayer),
        RuleCodecs.POSITIVE_COUNT.fieldOf("retry_interval").forGetter(Krampus::retryInterval)
      ).apply(instance, Krampus::new)
    ).validate(Krampus::validate);

    /**
     * Selects the strongest tier reached at the given karma.
     *
     * @param karma player score at the time of the roll.
     * @return the last matching tier in descending threshold order.
     */
    public Power power(double karma) {
      for (Power tier : power.reversed()) {
        if (tier.exclusive() ? karma < tier.at() : karma <= tier.at()) {
          return tier;
        }
      }
      return power.getFirst();
    }

    /**
     * Checks the initial power tier and descending karma thresholds.
     *
     * @return the validated definition or its rejection reason.
     */
    private DataResult<Krampus> validate() {
      if (power.isEmpty() || Double.compare(power.getFirst().at(), 100) != 0 || power.getFirst().exclusive()) {
        return DataResult.error(() -> "Power thresholds must start at 100 inclusive");
      }
      for (int i = 1; i < power.size(); i++) {
        if (power.get(i).at() >= power.get(i - 1).at()) {
          return DataResult.error(() -> "Power thresholds must decrease");
        }
      }
      return DataResult.success(this);
    }
  }

  /**
   * Probability of Krampus replacing Santa for a player.
   *
   * @param zeroAt karma at or above which replacement is impossible.
   * @param certainAt karma at or below which replacement is certain.
   * @param interpolation curve between the thresholds.
   */
  public record Chance(double zeroAt, double certainAt, Interpolation interpolation) {
    /**
     * Codec for the probability of Krampus replacing Santa for a player.
     */
    public static final Codec<Chance> CODEC = RecordCodecBuilder.<Chance>create(
      instance -> instance.group(
        RuleCodecs.KARMA.fieldOf("zero_at").forGetter(Chance::zeroAt),
        RuleCodecs.KARMA.fieldOf("certain_at").forGetter(Chance::certainAt),
        Interpolation.CODEC.fieldOf("interpolation").forGetter(Chance::interpolation)
      ).apply(instance, Chance::new)
    ).validate(Chance::validate);

    /**
     * Checks that certainty occurs at a lower karma score than zero probability.
     *
     * @return the validated definition or its rejection reason.
     */
    private DataResult<Chance> validate() {
      if (certainAt >= zeroAt) {
        return DataResult.error(() -> "certain_at must be lower than zero_at");
      }
      return DataResult.success(this);
    }

    /**
     * Returns the replacement probability, clamping scores outside the transition interval.
     *
     * @param karma player score at the time of the roll.
     * @return probability from zero to one inclusive.
     */
    public double probability(double karma) {
      return interpolation.interpolate(Math.clamp((zeroAt - karma) / (zeroAt - certainAt), 0, 1));
    }
  }

  /**
   * Krampus attributes at a signed karma threshold.
   *
   * @param at upper karma bound for this tier.
   * @param exclusive whether karma must be strictly below the threshold.
   * @param multiplier health and damage multiplier.
   * @param fireproof whether the manifestation ignores fire.
   * @param knockback knockback resistance.
   * @param igniteTicks fire duration in ticks.
   * @param soulFire whether to request soul fire.
   */
  public record Power(double at, boolean exclusive, double multiplier, boolean fireproof, double knockback, int igniteTicks, boolean soulFire) {
    /**
     * Codec for the Krampus attributes at a signed karma threshold.
     */
    public static final Codec<Power> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
        RuleCodecs.KARMA.fieldOf("at").forGetter(Power::at),
        Codec.BOOL.fieldOf("exclusive").forGetter(Power::exclusive),
        RuleCodecs.POSITIVE.fieldOf("multiplier").forGetter(Power::multiplier),
        Codec.BOOL.fieldOf("fireproof").forGetter(Power::fireproof),
        RuleCodecs.PROBABILITY.fieldOf("knockback").forGetter(Power::knockback),
        RuleCodecs.COUNT.fieldOf("ignite_ticks").forGetter(Power::igniteTicks),
        Codec.BOOL.fieldOf("soul_fire").forGetter(Power::soulFire)
      ).apply(instance, Power::new)
    );
  }
}
