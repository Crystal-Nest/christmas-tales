package it.crystalnest.christmas_tales.world.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.crystalnest.christmas_tales.tree.Delivery;
import it.crystalnest.christmas_tales.world.KrampusEncounter;
import it.crystalnest.christmas_tales.world.OverworldTime;
import it.crystalnest.christmas_tales.world.rule.EncounterRules;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

/**
 * One player's persistent outcome for a single full moon.
 */
final class Visit {
  /**
   * Minimum time in bed before an ambush.
   */
  private static final int SLEEP_DELAY = 20;

  /**
   * Outcome, attendance and flight schedule retained across reconnects.
   */
  static final Codec<Visit> CODEC = RecordCodecBuilder.create(
    instance -> instance.group(
      Delivery.Order.CODEC.fieldOf("order").forGetter(visit -> visit.order),
      Codec.LONG.fieldOf("ambush").forGetter(visit -> visit.ambush),
      Codec.BOOL.fieldOf("confirmed").forGetter(visit -> visit.confirmed),
      Codec.BOOL.fieldOf("resolved").forGetter(visit -> visit.resolved),
      Codec.LONG.fieldOf("retry").forGetter(visit -> visit.retry),
      Codec.LONG.fieldOf("departure").forGetter(visit -> visit.departure),
      Codec.LONG.fieldOf("delivery").forGetter(visit -> visit.delivery),
      Vec3.CODEC.optionalFieldOf("anchor").forGetter(visit -> visit.anchor)
    ).apply(instance, Visit::new)
  );

  /**
   * Karma and random seed at the first eligible tick.
   */
  final Delivery.Order order;

  /**
   * Calendar hour of the ordinary Krampus encounter, or -1 for Santa.
   */
  private final long ambush;

  /**
   * Participation confirmed at midnight, during grace or on waking.
   */
  private boolean confirmed;

  /**
   * Completed manifestation or submitted gift order.
   */
  boolean resolved;

  /**
   * Earliest game tick for another spawn attempt.
   */
  private long retry;

  /**
   * Scheduled game tick of departure, or -1 before scheduling.
   */
  long departure;

  /**
   * Earliest game tick for nearby deliveries.
   */
  long delivery;

  /**
   * Horizontal reference of the group after its launch attempt.
   */
  Optional<Vec3> anchor;

  /**
   * @param order draw snapshot.
   * @param ambush Krampus hour or -1 for Santa.
   * @param confirmed midnight attendance.
   * @param resolved completed outcome.
   * @param retry next permitted spawn attempt.
   * @param departure scheduled flight time.
   * @param delivery local delivery deadline.
   * @param anchor previous launch location.
   */
  private Visit(Delivery.Order order, long ambush, boolean confirmed, boolean resolved, long retry, long departure, long delivery, Optional<Vec3> anchor) {
    this.order = order;
    this.ambush = ambush;
    this.confirmed = confirmed;
    this.resolved = resolved;
    this.retry = retry;
    this.departure = departure;
    this.delivery = delivery;
    this.anchor = anchor;
  }

  /**
   * Draws a single outcome before midnight decay.
   *
   * @param level Overworld.
   * @param score current karma.
   * @param rules encounter probabilities and delays.
   * @return new visit.
   */
  static Visit draw(ServerLevel level, double score, EncounterRules.Krampus rules) {
    var random = level.getRandom();
    long ambush = random.nextDouble() < rules.chance().probability(score) ? OverworldTime.MIDNIGHT + random.nextIntBetweenInclusive(0, rules.delay()) : -1;
    return new Visit(new Delivery.Order(score, random.nextLong()), ambush, false, false, 0, -1, 0, Optional.empty());
  }

  /**
   * Confirms attendance and attempts a bedside or ordinary manifestation.
   *
   * @param player eligible participant.
   * @param hour last observed hour of the night.
   * @param morning whether the night ended.
   * @param rules current timing rules.
   */
  void attend(ServerPlayer player, long hour, boolean morning, EncounterRules rules) {
    if ((morning || hour >= OverworldTime.MIDNIGHT) && hour <= OverworldTime.MIDNIGHT + rules.midnightGrace()) {
      confirmed = true;
    }
    long now = player.level().getGameTime();
    if (ambush >= 0 && !morning && !resolved && now >= retry && (confirmed || hour < OverworldTime.MIDNIGHT) && readyForAmbush(player, hour)) {
      resolved = KrampusEncounter.manifest(player, order.score()) != null;
      retry = now + rules.krampus().retryInterval();
    }
  }

  /**
   * Checks the sleep delay in bed or the scheduled encounter time while awake.
   *
   * @param player participant in this visit.
   * @param hour current time of day in ticks.
   * @return whether Krampus can appear now.
   */
  private boolean readyForAmbush(ServerPlayer player, long hour) {
    return player.isSleeping() ? player.getSleepTimer() >= SLEEP_DELAY : hour >= ambush;
  }

  /**
   * Checks whether this participant qualifies for a flight and a gift.
   *
   * @return whether Santa was drawn and attendance confirmed.
   */
  boolean santa() {
    return confirmed && ambush < 0;
  }
}
