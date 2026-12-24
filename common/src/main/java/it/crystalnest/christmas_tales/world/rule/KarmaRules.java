package it.crystalnest.christmas_tales.world.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Map;
import java.util.Optional;

/**
 * Karma limits and event definitions.
 *
 * @param dailyGain daily gross gain limit.
 * @param cycleGain gross gain limit per lunar cycle.
 * @param dailyEvents default daily count per positive action.
 * @param cycleEvents default count per positive action and cycle.
 * @param positiveDecay positive karma lost per eligible midnight.
 * @param negativeDecay negative karma recovered per eligible midnight.
 * @param hitCooldown ticks between penalties for the same pair.
 * @param defenceWindow ticks of self-defense attribution.
 * @param repeatWindow ticks for repeated kills.
 * @param raidRadius raid participation radius in blocks.
 * @param rescueRadius allay rescue radius in blocks.
 * @param actions scoring rules for supported actions. Omitted actions award no points.
 */
public record KarmaRules(
  double dailyGain,
  double cycleGain,
  int dailyEvents,
  int cycleEvents,
  double positiveDecay,
  double negativeDecay,
  int hitCooldown,
  int defenceWindow,
  int repeatWindow,
  double raidRadius,
  double rescueRadius,
  Map<KarmaAction, Action> actions
) {
  /**
   * Codec for the karma limits and event definitions.
   */
  public static final Codec<KarmaRules> CODEC = RecordCodecBuilder.create(
    instance -> instance.group(
      RuleCodecs.NON_NEGATIVE.fieldOf("daily_gain").forGetter(KarmaRules::dailyGain),
      RuleCodecs.NON_NEGATIVE.fieldOf("cycle_gain").forGetter(KarmaRules::cycleGain),
      RuleCodecs.COUNT.fieldOf("daily_events").forGetter(KarmaRules::dailyEvents),
      RuleCodecs.COUNT.fieldOf("cycle_events").forGetter(KarmaRules::cycleEvents),
      RuleCodecs.NON_NEGATIVE.fieldOf("positive_decay").forGetter(KarmaRules::positiveDecay),
      RuleCodecs.NON_NEGATIVE.fieldOf("negative_decay").forGetter(KarmaRules::negativeDecay),
      RuleCodecs.COUNT.fieldOf("hit_cooldown").forGetter(KarmaRules::hitCooldown),
      RuleCodecs.COUNT.fieldOf("defence_window").forGetter(KarmaRules::defenceWindow),
      RuleCodecs.COUNT.fieldOf("repeat_window").forGetter(KarmaRules::repeatWindow),
      RuleCodecs.POSITIVE.fieldOf("raid_radius").forGetter(KarmaRules::raidRadius),
      Codec.doubleRange(Double.MIN_VALUE, 32).fieldOf("rescue_radius").forGetter(KarmaRules::rescueRadius),
      Codec.unboundedMap(KarmaAction.CODEC, Action.CODEC).fieldOf("actions").forGetter(KarmaRules::actions)
    ).apply(instance, KarmaRules::new)
  );

  /**
   * Score change and optional event limits.
   *
   * @param points signed change before global limits.
   * @param daily daily limit overriding the shared count.
   * @param cycle lunar cycle limit overriding the shared count.
   */
  public record Action(double points, Optional<Integer> daily, Optional<Integer> cycle) {
    /**
     * Codec for the score change and optional event limits.
     */
    public static final Codec<Action> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
        RuleCodecs.SCORE.fieldOf("points").forGetter(Action::points),
        RuleCodecs.COUNT.optionalFieldOf("daily").forGetter(Action::daily),
        RuleCodecs.COUNT.optionalFieldOf("cycle").forGetter(Action::cycle)
      ).apply(instance, Action::new)
    );
  }
}
