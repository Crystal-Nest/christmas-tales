package it.crystalnest.christmas_tales.world.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Persistent player profile managed by {@link ChristmasData}.
 */
final class PlayerProfile {
  /**
   * Expiry times in game ticks, independent of the daylight clock.
   */
  private static final Codec<Map<UUID, Long>> DEADLINES = Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.LONG);

  /**
   * Persistent fields of a single profile.
   */
  static final Codec<PlayerProfile> CODEC = RecordCodecBuilder.create(
    instance -> instance.group(
      Codec.STRING.fieldOf("name").forGetter(profile -> profile.name),
      Codec.doubleRange(-100, 100).fieldOf("score").forGetter(profile -> profile.score),
      Codec.LONG.fieldOf("participation").forGetter(profile -> profile.participation),
      Codec.LONG.fieldOf("decayed").forGetter(profile -> profile.decayed),
      Earnings.CODEC.fieldOf("day").forGetter(profile -> profile.day),
      Earnings.CODEC.fieldOf("cycle").forGetter(profile -> profile.cycle),
      DEADLINES.fieldOf("hits").forGetter(profile -> profile.hits),
      DEADLINES.fieldOf("attacks").forGetter(profile -> profile.attacks),
      DEADLINES.fieldOf("kills").forGetter(profile -> profile.kills),
      Codec.INT.listOf().xmap(Set::copyOf, List::copyOf).fieldOf("raids").forGetter(profile -> profile.raids),
      Codec.BOOL.optionalFieldOf("qualified", false).forGetter(profile -> profile.qualified)
    ).apply(instance, PlayerProfile::new)
  );

  /**
   * Last known player name.
   */
  String name;

  /**
   * Current karma.
   */
  double score;

  /**
   * Latest eligible period.
   */
  long participation;

  /**
   * Last participation period settled.
   */
  long decayed;

  /**
   * Daily budget.
   */
  Earnings day;

  /**
   * Eight-day budget.
   */
  Earnings cycle;

  /**
   * Hit penalty expiry by victim.
   */
  final Map<UUID, Long> hits;

  /**
   * Self-defense expiry by opponent attacked.
   */
  final Map<UUID, Long> attacks;

  /**
   * Repeat penalty expiry by victim.
   */
  final Map<UUID, Long> kills;

  /**
   * Active overworld raids started by this player.
   */
  final Set<Integer> raids;

  /**
   * Permanent eligibility after two participation days within one lunar cycle.
   */
  boolean qualified;

  PlayerProfile() {
    this("", 0, Long.MIN_VALUE, Long.MIN_VALUE, Earnings.EMPTY, Earnings.EMPTY, Map.of(), Map.of(), Map.of(), Set.of(), false);
  }

  /**
   * @param name last known player name.
   * @param score current karma.
   * @param participation latest eligible period.
   * @param decayed last participation period settled.
   * @param day daily budget.
   * @param cycle eight-day budget.
   * @param hits hit penalty expiry by victim.
   * @param attacks self-defense expiry by opponent attacked.
   * @param kills repeat penalty expiry by victim.
   * @param raids active Overworld raids started by this player.
   * @param qualified whether lunar participation has been unlocked.
   */
  private PlayerProfile(String name, double score, long participation, long decayed, Earnings day, Earnings cycle, Map<UUID, Long> hits, Map<UUID, Long> attacks, Map<UUID, Long> kills, Set<Integer> raids, boolean qualified) {
    this.qualified = qualified;
    this.name = name;
    this.score = score;
    this.participation = participation;
    this.decayed = decayed;
    this.day = day;
    this.cycle = cycle;
    this.hits = new HashMap<>(hits);
    this.attacks = new HashMap<>(attacks);
    this.kills = new HashMap<>(kills);
    this.raids = new HashSet<>(raids);
  }
}
