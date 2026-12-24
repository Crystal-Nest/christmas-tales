package it.crystalnest.christmas_tales.world.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.crystalnest.christmas_tales.entity.Sleigh;
import it.crystalnest.christmas_tales.handler.GameplayReloadListener;
import it.crystalnest.christmas_tales.karma.Karma;
import it.crystalnest.christmas_tales.tree.Delivery;
import it.crystalnest.christmas_tales.world.OverworldTime;
import it.crystalnest.christmas_tales.world.rule.EncounterRules;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Overworld calendar for one lunar cycle, including orders awaiting loaded trees.
 */
final class FullMoon {
  /**
   * Days between two full moons.
   */
  private static final int CYCLE = 8;

  /**
   * Delay between the midpoint of a flight and placement under nearby trees.
   */
  private static final int AFTER_PASS = 40;

  /**
   * Persistent visits and orders keyed by player and topper identities.
   */
  static final Codec<FullMoon> CODEC = RecordCodecBuilder.create(
    instance -> instance.group(
      Codec.LONG.fieldOf("day").forGetter(calendar -> calendar.day),
      Codec.LONG.fieldOf("hour").forGetter(calendar -> calendar.hour),
      Codec.unboundedMap(UUIDUtil.STRING_CODEC, Visit.CODEC).fieldOf("visits").forGetter(calendar -> calendar.visits),
      Codec.unboundedMap(UUIDUtil.STRING_CODEC, BlockPos.CODEC).fieldOf("trees").forGetter(calendar -> calendar.trees),
      Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.unboundedMap(UUIDUtil.STRING_CODEC, Delivery.Order.CODEC)).fieldOf("pending").forGetter(calendar -> calendar.pending)
    ).apply(instance, FullMoon::new)
  );

  /**
   * Last opened full moon, retained through clock rewinds.
   */
  private long day;

  /**
   * Latest hour reached during the visit, or -1 after sunrise.
   */
  private long hour;

  /**
   * Individual outcomes for the current night.
   */
  private final Map<UUID, Visit> visits;

  /**
   * Last known positions of placed Overworld toppers.
   */
  private final Map<UUID, BlockPos> trees;

  /**
   * Submitted orders grouped by unloaded topper.
   */
  private final Map<UUID, Map<UUID, Delivery.Order>> pending = new HashMap<>();

  FullMoon() {
    this(-1, -1, Map.of(), Map.of(), Map.of());
  }

  /**
   * @param day last full moon.
   * @param hour last observed hour.
   * @param visits individual outcomes.
   * @param trees placed toppers.
   * @param pending orders awaiting loaded trees.
   */
  private FullMoon(long day, long hour, Map<UUID, Visit> visits, Map<UUID, BlockPos> trees, Map<UUID, Map<UUID, Delivery.Order>> pending) {
    this.day = day;
    this.hour = hour;
    this.visits = new HashMap<>(visits);
    this.trees = new HashMap<>(trees);
    pending.forEach((tree, orders) -> this.pending.put(tree, new HashMap<>(orders)));
  }

  /**
   * Groups karma days between consecutive full moon midnights.
   *
   * @param period midnight-based accounting day.
   * @return cycle index.
   */
  static long cycle(long period) {
    return Math.floorDiv(period, CYCLE);
  }

  /**
   * Records a topper and retries its batch without loading surrounding chunks.
   *
   * @param level Overworld.
   * @param tree topper identity.
   * @param pos current position.
   * @return whether the directory or batch changed.
   */
  boolean track(ServerLevel level, UUID tree, BlockPos pos) {
    boolean changed = !pos.equals(trees.put(tree, pos.immutable()));
    Map<UUID, Delivery.Order> orders = pending.get(tree);
    if (orders != null && (OverworldTime.get(level) >= (day + CYCLE) * SharedConstants.TICKS_PER_GAME_DAY + OverworldTime.SUNSET || Delivery.send(level, pos, tree, orders) >= 0)) {
      pending.remove(tree);
      return true;
    }
    return changed;
  }

  /**
   * Drops the batch when its physical destination disappears.
   *
   * @param tree topper identity.
   * @param pos removed position.
   * @return whether the tracked position matched.
   */
  boolean forget(UUID tree, BlockPos pos) {
    if (trees.remove(tree, pos)) {
      pending.remove(tree);
      return true;
    }
    return false;
  }

  /**
   * Advances the active night or settles a jump to the next morning.
   *
   * @param level Overworld.
   * @param data player profiles and subscriptions.
   * @return whether the calendar changed.
   */
  boolean tick(ServerLevel level, ChristmasData data) {
    long time = OverworldTime.get(level);
    long today = Math.floorDiv(time, SharedConstants.TICKS_PER_GAME_DAY);
    long current = Math.floorMod(time, SharedConstants.TICKS_PER_GAME_DAY);
    if (today > 0 && today % CYCLE == 0 && current >= OverworldTime.SUNSET && today >= day) {
      if (today > day) {
        visits.clear();
        pending.clear();
        day = today;
        hour = current;
      }
      if (hour >= 0 && current >= hour) {
        hour = current;
        process(level, data, false);
        return true;
      }
    } else if (today > day && day >= 0) {
      if (hour >= 0) {
        if (today == day + 1 && current < OverworldTime.SUNSET) {
          process(level, data, true);
        }
        visits.clear();
        hour = -1;
        return true;
      }
      if (today > day + CYCLE && !pending.isEmpty()) {
        pending.clear();
        return true;
      }
    }
    return false;
  }

  /**
   * Resolves attendance before scheduling flights and submitting batches.
   *
   * @param level Overworld.
   * @param data player profiles and subscriptions.
   * @param morning whether sunrise bypasses any outstanding flights.
   */
  private void process(ServerLevel level, ChristmasData data, boolean morning) {
    EncounterRules rules = GameplayReloadListener.get(level.getServer()).encounters();
    long period = Karma.period(level);
    List<ServerPlayer> viewers = new ArrayList<>();
    for (ServerPlayer player : level.players()) {
      if (Karma.counts(player) && player.isAlive() && !player.isRemoved() && !player.hasDisconnected()) {
        UUID id = player.getUUID();
        if (!morning && hour < OverworldTime.MIDNIGHT && data.participates(id, period)) {
          visits.computeIfAbsent(id, key -> Visit.draw(level, data.score(key), rules.krampus()));
        }
        Visit visit = visits.get(id);
        if (visit != null) {
          visit.attend(player, hour, morning, rules);
          if (!morning && visit.santa() && visit.anchor.isEmpty()) {
            viewers.add(player);
          }
        }
      }
    }
    int radius = rules.santa().groupRadius();
    double range = (double) radius * radius;
    while (!viewers.isEmpty()) {
      ServerPlayer anchor = viewers.getFirst();
      List<ServerPlayer> group = viewers.stream().filter(player -> player.position().subtract(anchor.position()).horizontalDistanceSqr() <= range).toList();
      schedule(level, group, rules.santa(), range);
      viewers.removeAll(group);
    }
    submit(level, data, morning, range);
  }

  /**
   * Shares one departure and local delivery deadline across nearby viewers.
   *
   * @param level Overworld.
   * @param group eligible viewers in this cluster.
   * @param rules flight timing.
   * @param range squared horizontal grouping radius.
   */
  private void schedule(ServerLevel level, List<ServerPlayer> group, EncounterRules.Santa rules, double range) {
    ServerPlayer leader = group.getFirst();
    long now = level.getGameTime();
    long departure = group.stream().mapToLong(player -> visits.get(player.getUUID()).departure).filter(time -> time >= 0).min().orElseGet(() -> now + level.getRandom().nextIntBetweenInclusive(0, rules.passDelay()));
    long delivery = now + rules.passDelay() + rules.passDuration() / 2 + AFTER_PASS;
    Optional<Vec3> anchor = Optional.empty();
    for (Visit other : visits.values()) {
      if (other.anchor.isPresent() && other.anchor.get().subtract(leader.position()).horizontalDistanceSqr() <= range) {
        departure = other.departure;
        anchor = other.anchor;
        delivery = other.delivery;
        break;
      }
    }
    if (anchor.isEmpty() && departure <= now) {
      anchor = Optional.of(leader.position());
      delivery = Sleigh.launch(leader, group) == null ? now : now + rules.passDuration() / 2 + AFTER_PASS;
    }
    for (ServerPlayer player : group) {
      Visit visit = visits.get(player.getUUID());
      if (visit.departure < 0 || anchor.isPresent()) {
        visit.delivery = delivery;
      }
      visit.departure = departure;
      visit.anchor = anchor;
    }
  }

  /**
   * Submits each eligible order once, using current membership and nearby viewers.
   *
   * @param level Overworld.
   * @param data player subscriptions.
   * @param morning whether the night ended.
   * @param range squared observation radius.
   */
  private void submit(ServerLevel level, ChristmasData data, boolean morning, double range) {
    Map<UUID, Boolean> ready = new HashMap<>();
    visits.forEach((id, visit) -> {
      if (visit.santa() && !visit.resolved) {
        UUID tree = data.subscription(id);
        if (tree == null || !trees.containsKey(tree)) {
          visit.resolved = true;
        } else if (ready.computeIfAbsent(tree, key -> morning || visiblePassComplete(level, trees.get(key), range))) {
          pending.computeIfAbsent(tree, _ -> new HashMap<>()).put(id, visit.order);
          visit.resolved = true;
        }
      }
    });
    ready.forEach((tree, send) -> {
      if (send && Delivery.send(level, trees.get(tree), tree, pending.get(tree)) >= 0) {
        pending.remove(tree);
      }
    });
  }

  /**
   * Checks only scheduled viewers currently near the tree.
   *
   * @param level Overworld.
   * @param pos topper position.
   * @param range squared observation radius.
   * @return whether no local flight still delays the gift.
   */
  private boolean visiblePassComplete(ServerLevel level, BlockPos pos, double range) {
    Vec3 center = Vec3.atCenterOf(pos);
    for (ServerPlayer player : level.players()) {
      Visit visit = visits.get(player.getUUID());
      if (visit != null && visit.delivery > level.getGameTime() && player.position().subtract(center).horizontalDistanceSqr() <= range) {
        return false;
      }
    }
    return true;
  }
}
