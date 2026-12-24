package it.crystalnest.christmas_tales.entity;

import it.crystalnest.christmas_tales.sound.SoundRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Santa Claus on foot or riding a vehicle.
 */
public final class SantaClaus extends PathfinderMob {

  /**
   * Client-side walking animation clock.
   */
  public final AnimationState walkAnimationState = new AnimationState();

  /**
   * @param type entity type used to create Santa Claus.
   * @param level level containing the entity.
   */
  public SantaClaus(EntityType<? extends SantaClaus> type, Level level) {
    super(type, level);
    setPersistenceRequired();
  }

  /**
   * Creates the attributes of Santa Claus.
   *
   * @return attributes required to spawn and interact with Santa Claus.
   */
  public static AttributeSupplier.Builder createAttributes() {
    return createMobAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.25);
  }

  /**
   * Allows Santa to float and wander on foot.
   */
  @Override
  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.7));
  }

  /**
   * Advances the entity and selects idle or walk playback from actual client-side movement.
   */
  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide()) {
      walkAnimationState.animateWhen(!isPassenger() && isAlive() && onGround() && walkAnimation.speed() > 0.02F, tickCount);
    }
  }

  @Override
  public boolean isPickable() {
    return !(getVehicle() instanceof Sleigh) && super.isPickable();
  }

  @Override
  public boolean isPushable() {
    return !(getVehicle() instanceof Sleigh) && super.isPushable();
  }

  @Override
  public boolean hurtServer(@NonNull ServerLevel level, @NonNull DamageSource source, float damage) {
    return !(getVehicle() instanceof Sleigh) && super.hurtServer(level, source, damage);
  }

  @Override
  protected @Nullable SoundEvent getAmbientSound() {
    return getVehicle() instanceof Sleigh ? null : SoundRegistry.SANTA_LAUGH;
  }

  @Override
  public int getAmbientSoundInterval() {
    return 320;
  }
}
