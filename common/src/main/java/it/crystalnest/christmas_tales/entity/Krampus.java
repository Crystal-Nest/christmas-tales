package it.crystalnest.christmas_tales.entity;

import it.crystalnest.christmas_tales.entity.ai.goal.HuntGoal;
import it.crystalnest.christmas_tales.entity.projectile.ThrownCoal;
import it.crystalnest.christmas_tales.handler.GameplayReloadListener;
import it.crystalnest.christmas_tales.sound.SoundRegistry;
import it.crystalnest.christmas_tales.world.OverworldTime;
import it.crystalnest.christmas_tales.world.rule.EncounterRules;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * Krampus, either roaming freely or bound to one player's full moon encounter.
 */
public final class Krampus extends PathfinderMob {
  /**
   * Entity event for the close attack.
   */
  public static final byte MELEE = -81;

  /**
   * Entity event for the coal throw.
   */
  public static final byte RANGED = -82;

  /**
   * Duration of the close attack in ticks.
   */
  public static final int MELEE_DURATION = 35;

  /**
   * Duration of the throw animation in ticks.
   */
  public static final int RANGED_DURATION = 45;

  /**
   * Next tick at which ambient sounds are permitted.
   */
  private int quietUntil;

  /**
   * Client clock for the melee attack.
   */
  public final AnimationState meleeAnimationState = new AnimationState();

  /**
   * Client clock for the ranged attack.
   */
  public final AnimationState rangedAnimationState = new AnimationState();

  /**
   * Client clock for the repeating walk animation.
   */
  public final AnimationState walkAnimationState = new AnimationState();

  /**
   * Intended player or {@code null} for a roaming Krampus.
   */
  private @Nullable UUID victim;

  /**
   * Coal damage including the multiplier at manifestation.
   */
  private float coalDamage;

  /**
   * End of the encounter in calendar ticks.
   */
  private long sunrise;

  /**
   * Abilities of this manifestation.
   */
  private EncounterRules.@Nullable Power power;

  /**
   * First client tick of the current attack clip.
   */
  private int attackStart;

  /**
   * Death counter at binding. An immediate respawn must not start another pursuit.
   */
  private int deaths;

  /**
   * Start of an absence in world ticks, or -1 while the target is present.
   */
  private long absentSince = -1;

  /**
   * First game tick when a newly manifested Krampus can wake the sleeper and start pursuit.
   */
  private long wakeAt = -1;

  /**
   * Most recent sighting in world ticks. Unloading the chunk does not reset a search.
   */
  private long lastSeen;

  /**
   * @param type entity type.
   * @param level world containing the entity.
   */
  public Krampus(EntityType<Krampus> type, Level level) {
    super(type, level);
    setPersistenceRequired();
  }

  /**
   * Creates the base attributes, scaled separately per encounter.
   *
   * @return attributes for Krampus.
   */
  public static AttributeSupplier.Builder createAttributes() {
    return createMobAttributes().add(Attributes.MAX_HEALTH, 250).add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.FOLLOW_RANGE, 48).add(Attributes.ATTACK_DAMAGE, 15).add(Attributes.KNOCKBACK_RESISTANCE, 0);
  }

  @Override
  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(1, new HuntGoal(this));
    goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.7) {
      @Override
      public boolean canUse() {
        return victim == null && super.canUse();
      }
    });
  }

  /**
   * Binds the manifestation and leaves the target in bed for the first half second.
   *
   * @param player intended target.
   * @param karma score at the roll.
   * @return the active manifestation or {@code null} if insertion failed.
   */
  public @Nullable Krampus appear(ServerPlayer player, double karma) {
    ServerLevel level = player.level();
    bind(level, player, karma);
    if (level.addFreshEntity(this)) {
      playSound(SoundRegistry.KRAMPUS_APPEAR, 1, 1);
      smoke(level);
      if (player.isSleeping()) {
        wakeAt = level.getGameTime() + 10;
      }
      return this;
    }
    return null;
  }

  /**
   * Applies the dusk snapshot once and fixes the encounter deadline.
   *
   * @param level encounter world.
   * @param player target player.
   * @param karma recorded score.
   */
  private void bind(ServerLevel level, ServerPlayer player, double karma) {
    victim = player.getUUID();
    deaths = player.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS));
    lastSeen = level.getGameTime();
    sunrise = OverworldTime.nextSunrise(OverworldTime.get(level));
    EncounterRules.Krampus rules = GameplayReloadListener.get(level.getServer()).encounters().krampus();
    power = rules.power(karma);
    coalDamage = (float) (rules.coalDamage() * power.multiplier());
    getAttribute(Attributes.MAX_HEALTH).setBaseValue(rules.health() * power.multiplier());
    getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(rules.meleeDamage() * power.multiplier());
    getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(power.knockback());
    setHealth(getMaxHealth());
  }

  /**
   * Checks the bound player without letting a new attacker steal the encounter.
   *
   * @param player candidate.
   * @return whether this manifestation was sent to the player.
   */
  public boolean pursues(ServerPlayer player) {
    return player.getUUID().equals(victim);
  }

  @Override
  public float getSecondsToDisableBlocking() {
    return 2.5F;
  }

  @Override
  public boolean fireImmune() {
    return power != null && power.fireproof() || super.fireImmune();
  }

  @Override
  protected void addAdditionalSaveData(@NonNull ValueOutput output) {
    super.addAdditionalSaveData(output);
    if (victim != null && power != null) {
      output.store("TargetPlayer", UUIDUtil.CODEC, victim);
      output.store("Power", EncounterRules.Power.CODEC, power);
      output.putFloat("CoalDamage", coalDamage);
      output.putLong("WakeAt", wakeAt);
      output.putLong("LeaveAt", sunrise);
      output.putInt("TargetDeaths", deaths);
      output.putLong("AbsentSince", absentSince);
      output.putLong("LastSeenAt", lastSeen);
    }
  }

  @Override
  protected void readAdditionalSaveData(@NonNull ValueInput input) {
    super.readAdditionalSaveData(input);
    victim = input.read("TargetPlayer", UUIDUtil.CODEC).orElse(null);
    if (victim != null) {
      power = input.read("Power", EncounterRules.Power.CODEC).orElse(null);
      coalDamage = input.getFloatOr("CoalDamage", 0);
      wakeAt = input.getLongOr("WakeAt", -1);
      sunrise = input.getLongOr("LeaveAt", 0);
      deaths = input.getIntOr("TargetDeaths", -1);
      absentSince = input.getLongOr("AbsentSince", -1);
      lastSeen = input.getLongOr("LastSeenAt", level().getGameTime());
    }
  }

  /**
   * Shows the start or end of an encounter without a separate notification.
   *
   * @param level encounter world.
   */
  private void smoke(ServerLevel level) {
    level.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY(0.5), getZ(), 40, 0.5, 0.8, 0.5, 0.06);
  }

  /**
   * Withdraws without loot.
   *
   * @param level encounter world.
   */
  private void retreat(ServerLevel level) {
    setTarget(null);
    playSound(SoundRegistry.KRAMPUS_DISAPPEAR, 1, 1);
    smoke(level);
    discard();
  }

  /**
   * Tracks the intended player until death, daybreak or a sustained loss of contact.
   *
   * @param level encounter world.
   */
  private void hunt(ServerLevel level) {
    ServerPlayer player = level.getServer().getPlayerList().getPlayer(victim);
    EncounterRules.Krampus rules = GameplayReloadListener.get(level.getServer()).encounters().krampus();
    long now = level.getGameTime();
    boolean died = player != null && (!player.isAlive() || deaths >= 0 && player.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS)) > deaths);
    boolean expired = absentSince >= 0 && now - absentSince >= rules.losePlayer() || now - lastSeen > rules.loseSight();
    if (power == null || OverworldTime.get(level) >= sunrise || died || expired || player != null && (player.isCreative() || player.isSpectator())) {
      retreat(level);
    } else if (player != null && player.level() == level && !player.isSpectator() && !player.hasDisconnected()) {
      absentSince = -1;
      boolean visible = distanceToSqr(player) < 48 * 48 && hasLineOfSight(player);
      if (visible) {
        lastSeen = now;
      }
      focusTarget(player, now);
      if (power.fireproof() && tickCount % 8 == 0) {
        level.sendParticles(power.soulFire() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.SMOKE, getX(), getY(0.6), getZ(), 3, 0.45, 0.55, 0.45, 0.02);
      }
    } else {
      setTarget(null);
      getNavigation().stop();
      if (absentSince < 0) {
        absentSince = now;
      }
    }
  }

  /**
   * Watches the sleeping player until the ambush delay expires, then resumes targeting.
   *
   * @param player intended target.
   * @param now current game tick.
   */
  private void focusTarget(ServerPlayer player, long now) {
    if (now >= wakeAt) {
      if (player.isSleeping() && (wakeAt >= 0 || distanceToSqr(player) < 144)) {
        player.stopSleepInBed(true, true);
      }
      wakeAt = -1;
      if (getTarget() != player) {
        setTarget(player);
      }
    } else {
      getLookControl().setLookAt(player, 40, 40);
    }
  }

  /**
   * Hits the bound player using the current attack attribute.
   *
   * @param player target within melee reach.
   */
  public void strike(ServerPlayer player) {
    if (power != null && pursues(player)) {
      playSound(SoundRegistry.KRAMPUS_MELEE, 1, 1);
      if (player.hurtServer(player.level(), damageSources().mobAttack(this), (float) getAttributeValue(Attributes.ATTACK_DAMAGE))) {
        ignite(player, power.igniteTicks(), power.soulFire());
      }
    }
  }

  /**
   * Applies fire after an unblocked hit and adds soul flames at maximum power.
   *
   * @param player injured player.
   * @param duration fire duration in ticks.
   * @param soulFire whether to show soul flames.
   */
  public static void ignite(ServerPlayer player, int duration, boolean soulFire) {
    if (duration > 0 && player.isAlive()) {
      if (soulFire) {
        player.level().sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY(0.5), player.getZ(), 24, 0.3, 0.65, 0.3, 0.04);
      }
      player.igniteForTicks(duration);
    }
  }

  /**
   * Locates the throwing hand at release, stopping short of intervening blocks.
   *
   * @return launch position.
   */
  private Vec3 throwingHand() {
    Vec3 forward = Vec3.directionFromRotation(0, yBodyRot);
    // Hand at 1.20 seconds in the throw animation, measured through the animated parent transforms.
    Vec3 hand = position().add(forward.z * 0.74, 2.53, -forward.x * 0.74).add(forward.scale(1.46));
    Vec3 eye = getEyePosition();
    Vec3 hit = level().clip(new ClipContext(eye, hand, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
    return hit.distanceToSqr(hand) < 1E-6 ? hand : hit.lerp(eye, 0.035);
  }

  /**
   * Releases coal from the animated hand with compensation for gravity.
   *
   * @param player intended victim.
   */
  public void throwCoal(ServerPlayer player) {
    if (power != null && pursues(player)) {
      ThrownCoal coal = new ThrownCoal(this, player, coalDamage, power);
      coal.setPos(throwingHand());
      Vec3 delta = player.position().add(0, player.getBbHeight() * 0.55, 0).subtract(coal.position());
      coal.shoot(delta.x, delta.y + delta.horizontalDistanceSqr() * 0.009, delta.z, 1.38F, 0.75F);
      if (level().addFreshEntity(coal)) {
        playSound(SoundRegistry.COAL_LAUNCH, 1, 1);
      }
    }
  }

  /**
   * Starts the attack clip on tracking clients and suppresses ambient growls during it.
   *
   * @param event melee or ranged animation event.
   */
  public void beginAttack(byte event) {
    quietUntil = tickCount + (event == MELEE ? MELEE_DURATION : RANGED_DURATION);
    level().broadcastEntityEvent(this, event);
  }

  @Override
  public void handleEntityEvent(byte event) {
    if (event == MELEE || event == RANGED) {
      attackStart = tickCount;
      meleeAnimationState.stop();
      rangedAnimationState.stop();
      (event == MELEE ? meleeAnimationState : rangedAnimationState).start(tickCount);
    } else {
      super.handleEntityEvent(event);
    }
  }

  @Override
  public void tick() {
    if (victim != null && isAlive() && level() instanceof ServerLevel level) {
      hunt(level);
    }
    if (!isRemoved()) {
      super.tick();
      if (level().isClientSide()) {
        if (tickCount - attackStart >= MELEE_DURATION) {
          meleeAnimationState.stop();
        }
        if (tickCount - attackStart >= RANGED_DURATION) {
          rangedAnimationState.stop();
        }
        walkAnimationState.animateWhen(!isPassenger() && isAlive() && onGround() && walkAnimation.speed() > 0.02F, tickCount);
      }
    }
  }

  @Override
  protected @Nullable SoundEvent getAmbientSound() {
    return tickCount > 100 && tickCount >= quietUntil ? SoundRegistry.KRAMPUS_AMBIENT : null;
  }

  @Override
  public int getAmbientSoundInterval() {
    return 320;
  }

  @Override
  protected SoundEvent getHurtSound(@NonNull DamageSource source) {
    return SoundRegistry.KRAMPUS_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return SoundRegistry.KRAMPUS_DEATH;
  }
}
