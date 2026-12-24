package it.crystalnest.christmas_tales.entity;

import it.crystalnest.christmas_tales.handler.GameplayReloadListener;
import it.crystalnest.christmas_tales.sound.SoundRegistry;
import it.crystalnest.christmas_tales.world.OverworldTime;
import it.crystalnest.christmas_tales.world.rule.EncounterRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Santa's sleigh and its temporary flying team.
 */
public final class Sleigh extends Entity {

  /**
   * Shared frequency multiplier derived from horizontal route speed at launch.
   */
  private static final EntityDataAccessor<Float> CADENCE = SynchedEntityData.defineId(Sleigh.class, EntityDataSerializers.FLOAT);

  /**
   * Temporary passengers in their original mount order.
   */
  private List<Entity> crew = List.of();

  /**
   * The matching client interpolation for a two-tick network update interval.
   */
  private final InterpolationHandler interpolation = new InterpolationHandler(this, 2);

  /**
   * Route held only during a live server pass.
   */
  private @Nullable Route route;

  /**
   * Calendar boundary for a pass that started at night.
   */
  private long sunrise = Long.MAX_VALUE;

  /**
   * Original audience for the midpoint laugh, independent of flight altitude.
   */
  private List<UUID> audience = List.of();

  /**
   * @param type registered sleigh type.
   * @param level world containing the vehicle.
   */
  public Sleigh(EntityType<Sleigh> type, Level level) {
    super(type, level);
    noPhysics = true;
    setNoGravity(true);
    setInvulnerable(true);
  }

  /**
   * Creates the complete formation in one operation and plays bells only to the assigned listeners.
   *
   * @param anchor group anchor.
   * @param listeners eligible group members.
   * @return the active vehicle, or {@code null} if there is no safe loaded route.
   */
  public static @Nullable Sleigh launch(ServerPlayer anchor, Collection<ServerPlayer> listeners) {
    ServerLevel level = anchor.level();
    Route path = Route.choose(anchor, GameplayReloadListener.get(level.getServer()).encounters().santa());
    if (path != null) {
      Sleigh sleigh = new Sleigh(EntityTypeRegistry.SLEIGH.get(), level);
      sleigh.route = path;
      double speed = path.movement().horizontalDistance() / path.duration();
      sleigh.entityData.set(CADENCE, (float) Math.clamp(1.1 + speed * 1.6, 1.25, 1.9));
      long now = OverworldTime.get(level);
      if (OverworldTime.isNight(now)) {
        sleigh.sunrise = OverworldTime.nextSunrise(now);
      }
      sleigh.snapTo(path.start(), path.yaw(), 0);
      for (SleighSeat seat : SleighSeat.ORDER) {
        sleigh.harness(seat);
      }
      sleigh.crew = List.copyOf(sleigh.getPassengers());
      if (sleigh.hasTeam() && level.tryAddFreshEntityWithPassengers(sleigh)) {
        sleigh.keepMoving(level);
        sleigh.audience = listeners.stream().map(Entity::getUUID).toList();
        for (ServerPlayer listener : listeners) {
          play(listener, SoundRegistry.SLEIGH_BELLS, 0.4F);
        }
        return sleigh;
      }
      sleigh.discard();
    }
    return null;
  }

  /**
   * Plays a flyover sound at the listener's location regardless of flight altitude.
   *
   * @param listener audience member.
   * @param sound flyover sound.
   * @param volume playback volume.
   */
  private static void play(ServerPlayer listener, SoundEvent sound, float volume) {
    Vec3 point = listener.position();
    listener.connection.send(new ClientboundSoundPacket(Holder.direct(sound), SoundSource.AMBIENT, point.x, point.y, point.z, volume, 1, listener.getRandom().nextLong()));
  }

  /**
   * Adds a temporary actor with encounter-only permissions.
   *
   * @param seat next seat in the formation.
   */
  private void harness(SleighSeat seat) {
    EntityType<? extends Mob> type = seat == SleighSeat.DRIVER ? EntityTypeRegistry.SANTA_CLAUS.get() : EntityTypeRegistry.REINDEER.get();
    Mob actor = type.create(level(), EntitySpawnReason.EVENT);
    if (actor != null) {
      if (actor instanceof Reindeer deer) {
        deer.setRudolph(seat == SleighSeat.LEADER);
      }
      actor.setNoAi(true);
      actor.setInvulnerable(true);
      actor.setNoGravity(true);
      actor.setPersistenceRequired();
      actor.noPhysics = true;
      actor.setSilent(true);
      actor.snapTo(position(), getYRot(), 0);
      if (actor.startRiding(this, false, false)) {
        positionRider(actor);
      }
    }
  }

  /**
   * Checks whether a live pass has all of its passengers.
   *
   * @return whether the full team is mounted.
   */
  public boolean hasTeam() {
    return entityData.get(CADENCE) > 0 && getPassengers().size() == SleighSeat.ORDER.size() && getFirstPassenger() instanceof SantaClaus;
  }

  /**
   * Returns the local animation time shared by a flying reindeer and its reins.
   *
   * @param passenger team member.
   * @param partialTick interpolation factor.
   * @return elapsed milliseconds, or {@code -1} outside the formation.
   */
  public long flightMillis(Reindeer passenger, float partialTick) {
    int index = getPassengers().indexOf(passenger);
    if (index > 0 && hasTeam()) {
      return Math.round(50 * SleighSeat.ORDER.get(index).animationAge(flightAge(partialTick)));
    }
    return -1;
  }

  @Override
  public @NonNull Vec3 getPassengerRidingPosition(@NonNull Entity passenger) {
    int index = getPassengers().indexOf(passenger);
    if (index >= 0 && index < SleighSeat.ORDER.size()) {
      return position().add(SleighSeat.ORDER.get(index).position(flightAge(0)).yRot((float) Math.toRadians(-getYRot())));
    }
    return super.getPassengerRidingPosition(passenger);
  }

  @Override
  protected void positionRider(@NonNull Entity passenger, @NonNull MoveFunction moveFunction) {
    Vec3 point = getPassengerRidingPosition(passenger);
    moveFunction.accept(passenger, point.x, point.y, point.z);
    passenger.setYRot(getYRot());
    passenger.setYBodyRot(getYRot());
    passenger.setYHeadRot(getYRot());
    passenger.setXRot(0);
  }

  @Override
  protected boolean canAddPassenger(@NonNull Entity passenger) {
    return route != null && crew.isEmpty() && (getPassengers().isEmpty() ? passenger instanceof SantaClaus : passenger instanceof Reindeer);
  }

  /**
   * Discards detached crew immediately so an interrupted pass cannot leave a savable invulnerable mob.
   *
   * @param passenger dismounted entity.
   */
  @Override
  protected void removePassenger(@NonNull Entity passenger) {
    super.removePassenger(passenger);
    if (crew.contains(passenger) && !passenger.isRemoved()) {
      passenger.discard();
    }
  }

  /**
   * Renews a short-lived vanilla ticket around the vehicle, including the next chunk across a boundary.
   * The ticket expires within 40 ticks of departure even if the flight is interrupted.
   *
   * @param level world hosting the flight.
   */
  private void keepMoving(ServerLevel level) {
    level.getChunkSource().addTicketWithRadius(TicketType.ENDER_PEARL, chunkPosition(), 3);
  }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide()) {
      interpolation.interpolate();
    } else if (route != null) {
      Vec3 next = route.at(tickCount);
      if (level() instanceof ServerLevel server && OverworldTime.get(server) < sunrise && tickCount < route.duration() && level().hasChunkAt(BlockPos.containing(next)) && hasTeam() && crew.equals(getPassengers())) {
        setPos(next);
        if (tickCount % 10 == 0) {
          keepMoving(server);
        }
        if (tickCount == route.duration() / 2) {
          for (UUID id : audience) {
            ServerPlayer listener = server.getServer().getPlayerList().getPlayer(id);
            if (listener != null && listener.level() == server) {
              play(listener, SoundRegistry.SANTA_FLYBY, 0.64F);
            }
          }
        }
      } else {
        discard();
      }
    }
  }

  /**
   * Stops the flyover audio if the team leaves before the end of the route.
   *
   * @param reason reason for removal.
   */
  @Override
  public void onRemoval(@NonNull RemovalReason reason) {
    super.onRemoval(reason);
    if (level() instanceof ServerLevel server && route != null && tickCount < route.duration()) {
      for (UUID id : audience) {
        ServerPlayer listener = server.getServer().getPlayerList().getPlayer(id);
        if (listener != null) {
          listener.connection.send(new ClientboundStopSoundPacket(SoundRegistry.SLEIGH_BELLS.location(), SoundSource.AMBIENT));
          listener.connection.send(new ClientboundStopSoundPacket(SoundRegistry.SANTA_FLYBY.location(), SoundSource.AMBIENT));
        }
      }
    }
    crew = List.of();
  }

  /**
   * Excludes transient passes from chunk saves while leaving the vehicle type mountable.
   *
   * @return whether the standalone sleigh can be saved.
   */
  @Override
  public boolean shouldBeSaved() {
    return route == null && super.shouldBeSaved();
  }

  @Override
  public @NonNull InterpolationHandler getInterpolation() {
    return interpolation;
  }

  @Override
  public boolean hurtServer(@NonNull ServerLevel level, @NonNull DamageSource source, float damage) {
    return false;
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.@NonNull Builder entityData) {
    entityData.define(CADENCE, 0F);
  }

  /**
   * Scales time before applying seat offsets to preserve the shape of the wave.
   *
   * @param partialTick partial game tick.
   * @return formation age in reference animation ticks.
   */
  private double flightAge(float partialTick) {
    return (tickCount + (double) partialTick) * entityData.get(CADENCE);
  }

  @Override
  protected void readAdditionalSaveData(@NonNull ValueInput input) {}

  @Override
  protected void addAdditionalSaveData(@NonNull ValueOutput output) {}

  /**
   * A straight pass perpendicular to the anchor's facing, with gentle vertical motion.
   *
   * @param start starting coordinates.
   * @param movement total displacement.
   * @param yaw formation facing in degrees.
   * @param duration ticks from first to last point.
   */
  private record Route(Vec3 start, Vec3 movement, float yaw, int duration) {

    /**
     * Samples terrain without loading new chunks. Shortens the pass on low view distances.
     *
     * @param player anchor player.
     * @param tuning current encounter settings.
     * @return first loaded pass or {@code null} if the area is too small.
     */
    static @Nullable Route choose(ServerPlayer player, EncounterRules.Santa tuning) {
      ServerLevel level = player.level();
      Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
      Vec3 direction = new Vec3(-look.z, 0, look.x);
      float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
      Vec3 center = player.position().add(look.scale(level.getRandom().nextIntBetweenInclusive(tuning.minOffset(), tuning.maxOffset())));
      for (int half = 93; half >= 22; half -= 10) {
        Vec3 start = center.subtract(direction.scale(half));
        int highest = player.getBlockY();
        boolean loaded = true;
        for (int i = 0; i <= 2 * half + 16 && loaded; i += 4) {
          BlockPos sample = BlockPos.containing(start.add(direction.scale(i)));
          loaded = level.hasChunkAt(sample);
          if (loaded) {
            highest = Math.max(highest, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, sample.getX(), sample.getZ()));
          }
        }
        if (loaded) {
          double y = (double) highest + level.getRandom().nextIntBetweenInclusive(tuning.minAltitude(), tuning.maxAltitude());
          return new Route(new Vec3(start.x, y, start.z), direction.scale(2.0 * half), yaw, tuning.passDuration());
        }
      }
      return null;
    }

    /**
     * Computes the route position without accumulating simulation drift.
     *
     * @param age elapsed ticks.
     * @return exact vehicle origin.
     */
    Vec3 at(int age) {
      return start.add(movement.scale(age / (double) duration)).add(0, Math.sin(age * Math.PI / 60) * 0.35, 0);
    }
  }
}
