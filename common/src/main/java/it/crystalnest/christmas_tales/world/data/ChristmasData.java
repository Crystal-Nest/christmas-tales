package it.crystalnest.christmas_tales.world.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;
import it.crystalnest.christmas_tales.world.rule.KarmaRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Shared Overworld storage for profiles, subscriptions and lunar visits.
 */
public final class ChristmasData extends SavedData {
  /**
   * Version of the profile layout.
   */
  private static final int VERSION = 1;

  /**
   * Versioned codec for profiles, subscriptions and lunar visits.
   */
  private static final Codec<ChristmasData> CODEC = RecordCodecBuilder.create(
    instance -> instance.group(
      Codec.intRange(VERSION, VERSION).fieldOf("version").forGetter(_ -> VERSION),
      Codec.unboundedMap(UUIDUtil.STRING_CODEC, PlayerProfile.CODEC).fieldOf("players").forGetter(data -> data.players),
      UUIDUtil.CODEC_SET.optionalFieldOf("opened_gifts", Set.of()).forGetter(data -> data.openedGifts),
      Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.CODEC).optionalFieldOf("subscriptions", Map.of()).forGetter(data -> data.subscriptions),
      FullMoon.CODEC.optionalFieldOf("calendar").forGetter(data -> Optional.of(data.calendar))
    ).apply(instance, ChristmasData::new)
  );

  /**
   * World storage key and serialization contract.
   */
  public static final SavedDataType<ChristmasData> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "christmas"), ChristmasData::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

  /**
   * Profiles keyed by account identity across renames and reconnects.
   */
  private final Map<UUID, PlayerProfile> players;

  /**
   * Redeemed identities, including anonymous gifts.
   */
  private final Set<UUID> openedGifts;

  /**
   * Single subscription per player, independent of loaded chunks.
   */
  private final Map<UUID, UUID> subscriptions;

  /**
   * Derived index for topper validation and delivery.
   */
  private final Map<UUID, Set<UUID>> members = new HashMap<>();

  /**
   * Highest midnight processed since this storage instance opened.
   */
  private long boundary = Long.MIN_VALUE;

  /**
   * Current lunar visit and outstanding deliveries.
   */
  private final FullMoon calendar;

  private ChristmasData() {
    this(VERSION, Map.of(), Set.of(), Map.of(), Optional.empty());
  }

  /**
   * @param version validated storage version.
   * @param players restored profiles.
   * @param openedGifts previously redeemed gift identities.
   * @param subscriptions topper identity by player.
   * @param calendar restored lunar calendar, absent before the first visit.
   */
  private ChristmasData(int version, Map<UUID, PlayerProfile> players, Set<UUID> openedGifts, Map<UUID, UUID> subscriptions, Optional<FullMoon> calendar) {
    this.calendar = calendar.orElseGet(FullMoon::new);
    this.subscriptions = new HashMap<>(subscriptions);
    subscriptions.forEach((player, tree) -> members.computeIfAbsent(tree, _ -> new HashSet<>()).add(player));
    this.openedGifts = new HashSet<>(openedGifts);
    this.players = new HashMap<>(players);
  }

  /**
   * Returns the active world's shared data.
   *
   * @param server owning server.
   * @return data stored in the Overworld.
   */
  public static ChristmasData get(MinecraftServer server) {
    return server.overworld().getDataStorage().computeIfAbsent(TYPE);
  }

  /**
   * Returns or creates a profile for a mutation.
   *
   * @param id player identity.
   * @return internal profile.
   */
  private PlayerProfile profile(UUID id) {
    return players.computeIfAbsent(id, _ -> new PlayerProfile());
  }

  /**
   * Records the first redemption before inventory or karma changes.
   *
   * @param serial stable gift identity.
   * @return whether the gift had not been opened previously.
   */
  public boolean openGift(UUID serial) {
    if (openedGifts.add(serial)) {
      setDirty();
      return true;
    }
    return false;
  }

  /**
   * Returns a snapshot of known player names by UUID.
   *
   * @return immutable snapshot of known names by UUID.
   */
  public Map<UUID, String> names() {
    Map<UUID, String> names = new HashMap<>();
    players.forEach((id, player) -> {
      if (!player.name.isEmpty()) {
        names.put(id, player.name);
      }
    });
    return Map.copyOf(names);
  }

  /**
   * Returns the last known name of a player.
   *
   * @param id player identity.
   * @return last known name, or an empty string for an unknown player.
   */
  public String name(UUID id) {
    PlayerProfile player = players.get(id);
    return player == null ? "" : player.name;
  }

  /**
   * Records presence even if the player disconnects before midnight.
   *
   * @param id player identity.
   * @param name current profile name.
   * @param period index of the last midnight.
   * @param eligible whether the game mode counts toward decay.
   */
  public void observe(UUID id, String name, long period, boolean eligible) {
    PlayerProfile player = profile(id);
    if (!name.equals(player.name)) {
      player.name = name;
      setDirty();
    }
    if (eligible && period >= boundary && period > player.participation) {
      player.qualified = participates(id, period);
      player.participation = period;
      setDirty();
    }
  }

  /**
   * Settles each outstanding participation once after the midnight outcomes.
   *
   * @param period current midnight index.
   * @param rules active decay settings.
   */
  public void settle(long period, KarmaRules rules) {
    if (period > boundary) {
      boundary = period;
      for (PlayerProfile player : players.values()) {
        if (player.participation < period && player.participation > player.decayed) {
          player.score = player.score >= 0 ? Math.max(0, player.score - rules.positiveDecay()) : Math.min(0, player.score + rules.negativeDecay());
          player.decayed = player.participation;
          setDirty();
        }
      }
    }
  }

  /**
   * Reads karma without creating a profile.
   *
   * @param id player identity.
   * @return karma or zero for an unknown player.
   */
  public double score(UUID id) {
    PlayerProfile player = players.get(id);
    return player == null ? 0 : player.score;
  }

  /**
   * Sets a bounded score without restoring spent allowances.
   *
   * @param id player identity.
   * @param score requested score.
   * @return bounded score.
   * @throws IllegalArgumentException if the score is not finite.
   */
  public double setScore(UUID id, double score) {
    if (Double.isFinite(score)) {
      PlayerProfile player = profile(id);
      player.score = Math.clamp(score, -100, 100);
      setDirty();
      return player.score;
    }
    throw new IllegalArgumentException("Expected finite karma");
  }

  /**
   * Resets karma, allowances and combat timers while retaining identity and raid participation.
   *
   * @param id player identity.
   */
  public void reset(UUID id) {
    PlayerProfile player = profile(id);
    player.score = 0;
    player.day = Earnings.EMPTY;
    player.cycle = Earnings.EMPTY;
    player.hits.clear();
    player.attacks.clear();
    player.kills.clear();
    setDirty();
  }

  /**
   * Applies an action to an online or offline player. Only effective gains spend allowances.
   *
   * @param id player identity.
   * @param key recognized action.
   * @param period index of the last midnight.
   * @param rules active scoring rules.
   * @return actual signed change after limits.
   */
  public double award(UUID id, KarmaAction key, long period, KarmaRules rules) {
    KarmaRules.Action action = rules.actions().get(key);
    if (action != null && Math.abs(action.points()) > 0) {
      PlayerProfile player = profile(id);
      double before = player.score;
      double delta = action.points();
      if (delta > 0) {
        long cycle = FullMoon.cycle(period);
        double daily = player.day.available(period, key, action.daily().orElse(rules.dailyEvents()), rules.dailyGain());
        double lunar = player.cycle.available(cycle, key, action.cycle().orElse(rules.cycleEvents()), rules.cycleGain());
        delta = Math.min(Math.min(delta, 100 - before), Math.min(daily, lunar));
        if (delta > 0) {
          player.day = player.day.credit(period, key, delta);
          player.cycle = player.cycle.credit(cycle, key, delta);
        }
      }
      if (Math.abs(delta) > 0) {
        return setScore(id, before + delta) - before;
      }
    }
    return 0;
  }

  /**
   * Opens a cooldown for a successful nonlethal hit.
   *
   * @param id attacker.
   * @param victim victim identity.
   * @param now current game tick.
   * @param duration cooldown in ticks.
   * @return whether the hit is outside the previous cooldown.
   */
  public boolean hit(UUID id, UUID victim, long now, int duration) {
    PlayerProfile player = profile(id);
    if (player.hits.getOrDefault(victim, 0L) <= now) {
      player.hits.put(victim, now + duration);
      setDirty();
      return true;
    }
    return false;
  }

  /**
   * Records aggression unless the other player already started the fight.
   *
   * @param id attacker.
   * @param victim player attacked.
   * @param now current game tick.
   * @param duration self-defense window in ticks.
   */
  public void attack(UUID id, UUID victim, long now, int duration) {
    if (profile(victim).attacks.getOrDefault(id, 0L) <= now) {
      profile(id).attacks.put(victim, now + duration);
      setDirty();
    }
  }

  /**
   * Ends a fight and records only unprovoked kills for the repeat penalty.
   *
   * @param id killer.
   * @param victim player killed.
   * @param now current game tick.
   * @param duration repeat window in ticks.
   * @return applicable penalties in order, or an empty list for self-defense.
   */
  public List<KarmaAction> finishFight(UUID id, UUID victim, long now, int duration) {
    PlayerProfile killer = profile(id);
    Long expiry = profile(victim).attacks.remove(id);
    killer.attacks.remove(victim);
    setDirty();
    if (expiry == null || expiry <= now) {
      Long previous = killer.kills.put(victim, now + duration);
      return previous != null && previous > now ? List.of(KarmaAction.UNPROVOKED_KILL, KarmaAction.REPEAT_KILL) : List.of(KarmaAction.UNPROVOKED_KILL);
    }
    return List.of();
  }

  /**
   * Removes expired combat timers.
   *
   * @param id player identity.
   * @param now current game tick.
   */
  public void prune(UUID id, long now) {
    PlayerProfile player = players.get(id);
    if (player != null) {
      boolean changed = player.hits.values().removeIf(expiry -> expiry <= now);
      changed |= player.attacks.values().removeIf(expiry -> expiry <= now);
      changed |= player.kills.values().removeIf(expiry -> expiry <= now);
      if (changed) {
        setDirty();
      }
    }
  }

  /**
   * Returns the ongoing raids started by a player.
   *
   * @param id player identity.
   * @return snapshot of raid identifiers.
   */
  public Set<Integer> raids(UUID id) {
    PlayerProfile player = players.get(id);
    return player == null ? Set.of() : Set.copyOf(player.raids);
  }

  /**
   * Updates raid tracking after a start, resolution or abandonment.
   *
   * @param id player identity.
   * @param raid Overworld raid identifier.
   * @param active whether to track the raid.
   */
  public void trackRaid(UUID id, int raid, boolean active) {
    Set<Integer> raids = profile(id).raids;
    if (active ? raids.add(raid) : raids.remove(raid)) {
      setDirty();
    }
  }

  /**
   * Returns the current subscription even when the topper is in an inventory.
   *
   * @param player player identity.
   * @return topper identity or {@code null} if unregistered.
   */
  @Nullable
  public UUID subscription(UUID player) {
    return subscriptions.get(player);
  }

  /**
   * Returns the registered players including offline members.
   *
   * @param tree topper identity.
   * @return immutable membership snapshot.
   */
  public Set<UUID> members(UUID tree) {
    return Set.copyOf(members.getOrDefault(tree, Set.of()));
  }

  /**
   * Transfers a subscription only if the destination has room.
   *
   * @param player player identity.
   * @param tree destination topper.
   * @param capacity current validated capacity.
   * @return whether the registration changed.
   */
  public boolean join(UUID player, UUID tree, int capacity) {
    UUID previous = subscriptions.get(player);
    if (!tree.equals(previous) && members.getOrDefault(tree, Set.of()).size() < capacity) {
      if (previous != null) {
        leave(player, previous);
      }
      subscriptions.put(player, tree);
      members.computeIfAbsent(tree, _ -> new HashSet<>()).add(player);
      setDirty();
      return true;
    }
    return false;
  }

  /**
   * Removes a subscription only if it still refers to the specified topper.
   *
   * @param player player identity.
   * @param tree expected topper.
   */
  public void leave(UUID player, UUID tree) {
    if (subscriptions.remove(player, tree)) {
      Set<UUID> registered = members.get(tree);
      registered.remove(player);
      if (registered.isEmpty()) {
        members.remove(tree);
      }
      setDirty();
    }
  }

  /**
   * Checks permanent eligibility including the current evening before the attendance update.
   *
   * @param id eligible player.
   * @param period current karma day.
   * @return whether two separate days in one cycle have been played.
   */
  boolean participates(UUID id, long period) {
    PlayerProfile player = players.get(id);
    return player != null && (player.qualified || period > player.participation && FullMoon.cycle(period) == FullMoon.cycle(player.participation));
  }

  /**
   * Processes the lunar visit before karma decay.
   *
   * @param level Overworld.
   */
  public void visit(ServerLevel level) {
    if (calendar.tick(level, this)) {
      setDirty();
    }
  }

  /**
   * Tracks a placed topper and retries its unloaded batch.
   *
   * @param level server dimension.
   * @param tree topper identity.
   * @param pos current position.
   */
  public void trackTopper(ServerLevel level, UUID tree, BlockPos pos) {
    if (level.dimension() == Level.OVERWORLD && calendar.track(level, tree, pos)) {
      setDirty();
    }
  }

  /**
   * Removes a dismantled topper from the delivery directory while retaining its subscriptions.
   *
   * @param tree topper identity.
   * @param pos previous position.
   */
  public void forgetTopper(UUID tree, BlockPos pos) {
    if (calendar.forget(tree, pos)) {
      setDirty();
    }
  }
}
