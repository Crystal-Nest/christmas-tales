package it.crystalnest.christmas_tales.entity;

import it.crystalnest.christmas_tales.sound.SoundRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Reindeer with a persistent red nose variant.
 */
public final class Reindeer extends Animal {

  /**
   * Saved red nose variant.
   */
  private static final String RUDOLPH_KEY = "Rudolph";

  /**
   * Red nose flag shared with tracking clients.
   */
  private static final EntityDataAccessor<Boolean> RUDOLPH = SynchedEntityData.defineId(Reindeer.class, EntityDataSerializers.BOOLEAN);

  /**
   * Client clock for the repeating idle animation.
   */
  private final AnimationState idle = new AnimationState();

  /**
   * Client gait transition counter, from zero while walking to five at a sustained run.
   */
  private int runTicks;

  /**
   * @param type entity type used to create a reindeer.
   * @param level level containing the entity.
   */
  public Reindeer(EntityType<? extends Reindeer> type, Level level) {
    super(type, level);
  }

  @Override
  protected void defineSynchedData(SynchedEntityData.@NonNull Builder data) {
    super.defineSynchedData(data);
    data.define(RUDOLPH, false);
  }

  /**
   * Returns whether this reindeer is the red-nosed variant.
   *
   * @return the synchronized variant flag.
   */
  public boolean isRudolph() {
    return getEntityData().get(RUDOLPH);
  }

  /**
   * Selects the red-nosed variant independently of the harness.
   *
   * @param rudolph whether this reindeer is Rudolph.
   */
  public void setRudolph(boolean rudolph) {
    getEntityData().set(RUDOLPH, rudolph);
  }

  @Override
  protected void addAdditionalSaveData(@NonNull ValueOutput output) {
    super.addAdditionalSaveData(output);
    output.putBoolean(RUDOLPH_KEY, isRudolph());
  }

  @Override
  protected void readAdditionalSaveData(@NonNull ValueInput input) {
    super.readAdditionalSaveData(input);
    setRudolph(input.getBooleanOr(RUDOLPH_KEY, false));
  }

  @Override
  protected @NonNull Component getTypeName() {
    return isRudolph() ? Component.translatable("entity.christmas_tales.rudolph") : super.getTypeName();
  }

  @Override
  protected void dropFromLootTable(@NonNull ServerLevel level, @NonNull DamageSource source, boolean playerKilled) {
    if (!isRudolph()) {
      super.dropFromLootTable(level, source, playerKilled);
    }
  }

  /**
   * Creates the base attributes of a reindeer.
   *
   * @return attributes required to spawn and interact with a reindeer.
   */
  public static AttributeSupplier.Builder createAttributes() {
    return createAnimalAttributes().add(Attributes.MAX_HEALTH, 20.0).add(Attributes.MOVEMENT_SPEED, 0.25);
  }

  /**
   * Prioritizes survival and breeding over wandering.
   */
  @Override
  protected void registerGoals() {
    goalSelector.addGoal(0, new FloatGoal(this));
    goalSelector.addGoal(1, new PanicGoal(this, 1.35));
    goalSelector.addGoal(2, new BreedGoal(this, 1.0));
    goalSelector.addGoal(3, new TemptGoal(this, 1.2, this::isFood, false));
    goalSelector.addGoal(4, new FollowParentGoal(this, 1.25));
    goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8));
    goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6.0F));
    goalSelector.addGoal(7, new RandomLookAroundGoal(this));
  }

  /**
   * Allows normal animal ground as well as solid snow in bright conditions.
   *
   * @param type spawning type.
   * @param level world being populated.
   * @param reason reason for spawning.
   * @param pos intended feet position.
   * @param random world random source.
   * @return whether the site can host a reindeer.
   */
  public static boolean canSpawn(EntityType<Reindeer> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
    return Animal.checkAnimalSpawnRules(type, level, reason, pos, random) || level.getBlockState(pos.below()).is(Blocks.SNOW_BLOCK) && isBrightEnoughToSpawn(level, pos);
  }

  /**
   * Heals a hurt reindeer first. Additional carrots follow normal growth and breeding rules.
   */
  @Override
  public @NonNull InteractionResult mobInteract(Player player, @NonNull InteractionHand hand) {
    ItemStack stack = player.getItemInHand(hand);
    if (stack.is(Items.CARROT) && getHealth() < getMaxHealth()) {
      if (!level().isClientSide()) {
        usePlayerItem(player, hand, stack);
        heal(4);
        playEatingSound();
      }
      return InteractionResult.SUCCESS;
    }
    return super.mobInteract(player, hand);
  }

  @Override
  public boolean isFood(@NonNull ItemStack stack) {
    return !isRudolph() && stack.is(Items.CARROT);
  }

  @Override
  public @Nullable Reindeer getBreedOffspring(@NonNull ServerLevel level, @NonNull AgeableMob partner) {
    if (!isRudolph() && partner instanceof Reindeer deer && !deer.isRudolph()) {
      return EntityTypeRegistry.REINDEER.get().create(level, EntitySpawnReason.BREEDING);
    }
    return null;
  }

  @Override
  protected void playStepSound(@NonNull BlockPos pos, @NonNull BlockState state) {
    playSound(SoundRegistry.REINDEER_STEP, 0.15F, isBaby() ? 1.3F : 1.0F);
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
  public void tick() {
    super.tick();
    if (level().isClientSide()) {
      boolean grounded = onGround() || runTicks > 0 && !isInWater() && fallDistance < 1;
      boolean sprinting = isAlive() && grounded && walkAnimation.speed() > (isRunning() ? 0.43F : 0.55F);
      runTicks = sprinting ? Math.min(5, runTicks + 1) : Math.max(0, runTicks - 1);
      idle.animateWhen(isAlive() && !isRunning() && (!grounded || walkAnimation.speed() <= 0.02F), tickCount);
    }
  }

  /**
   * Returns whether the current gait uses the running stride.
   *
   * @return whether the client is playing the running gait.
   */
  public boolean isRunning() {
    return runTicks > 0;
  }

  /**
   * Samples the current idle animation.
   *
   * @param age interpolated age in ticks.
   * @return elapsed milliseconds or {@code -1} during movement or death.
   */
  public long idleMillis(float age) {
    return idle.isStarted() && isAlive() ? idle.getTimeInMillis(age) : -1;
  }

  @Override
  protected @Nullable SoundEvent getAmbientSound() {
    if (getVehicle() instanceof Sleigh) {
      return null;
    }
    return isBaby() ? SoundRegistry.FAWN_AMBIENT : SoundRegistry.REINDEER_AMBIENT;
  }

  @Override
  public int getAmbientSoundInterval() {
    return 400;
  }

  @Override
  protected SoundEvent getHurtSound(@NonNull DamageSource source) {
    return isBaby() ? SoundRegistry.FAWN_HURT : SoundRegistry.REINDEER_HURT;
  }

  @Override
  protected SoundEvent getDeathSound() {
    return isBaby() ? SoundRegistry.FAWN_DEATH : SoundRegistry.REINDEER_DEATH;
  }

  /**
   * Keeps the recorded calf voice at its original pitch.
   */
  @Override
  public float getVoicePitch() {
    return isBaby() ? 1.0F : super.getVoicePitch();
  }
}
