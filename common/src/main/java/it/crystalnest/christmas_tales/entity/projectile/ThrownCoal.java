package it.crystalnest.christmas_tales.entity.projectile;

import it.crystalnest.christmas_tales.entity.EntityTypeRegistry;
import it.crystalnest.christmas_tales.entity.Krampus;
import it.crystalnest.christmas_tales.sound.SoundRegistry;
import it.crystalnest.christmas_tales.world.rule.EncounterRules;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/**
 * Coal with a fixed victim and damage profile independent of the thrower's lifetime.
 */
public final class ThrownCoal extends ThrowableItemProjectile {
  /**
   * Intended player, or {@code null} for unbound projectiles.
   */
  private @Nullable UUID victim;

  /**
   * Damage at release.
   */
  private float damage;

  /**
   * Fire duration on a successful hit in ticks.
   */
  private int igniteTicks;

  /**
   * Whether the impact produces soul flames.
   */
  private boolean soulFire;

  /**
   * @param type registered projectile type.
   * @param level world containing the projectile.
   */
  public ThrownCoal(EntityType<? extends ThrownCoal> type, Level level) {
    super(type, level);
  }

  /**
   * @param owner manifestation launching the projectile.
   * @param target intended player.
   * @param damage damage after scaling.
   * @param power abilities of the manifestation.
   */
  public ThrownCoal(Krampus owner, ServerPlayer target, float damage, EncounterRules.Power power) {
    super(EntityTypeRegistry.THROWN_COAL.get(), owner, owner.level(), new ItemStack(Items.COAL));
    victim = target.getUUID();
    this.damage = damage;
    igniteTicks = power.igniteTicks();
    soulFire = power.soulFire();
    if (igniteTicks > 0) {
      igniteForTicks(100);
    }
  }

  @Override
  protected @NonNull Item getDefaultItem() {
    return Items.COAL;
  }

  @Override
  protected void addAdditionalSaveData(@NonNull ValueOutput output) {
    super.addAdditionalSaveData(output);
    if (victim != null) {
      output.store("Victim", UUIDUtil.CODEC, victim);
      output.putFloat("Damage", damage);
      output.putInt("IgniteTicks", igniteTicks);
      output.putBoolean("SoulFire", soulFire);
    }
  }

  @Override
  protected void readAdditionalSaveData(@NonNull ValueInput input) {
    super.readAdditionalSaveData(input);
    victim = input.read("Victim", UUIDUtil.CODEC).orElse(null);
    damage = input.getFloatOr("Damage", 0);
    igniteTicks = input.getIntOr("IgniteTicks", 0);
    soulFire = input.getBooleanOr("SoulFire", false);
  }

  @Override
  protected void onHitEntity(@NonNull EntityHitResult hit) {
    super.onHitEntity(hit);
    if (hit.getEntity() instanceof ServerPlayer player && player.getUUID().equals(victim) && player.isAlive() && !player.isCreative() && !player.isSpectator()) {
      DamageSource source = damageSources().mobProjectile(this, getOwner() instanceof Krampus krampus ? krampus : null);
      if (player.hurtServer(player.level(), source, damage)) {
        Krampus.ignite(player, igniteTicks, soulFire);
      }
    }
  }

  @Override
  protected void onHit(@NonNull HitResult hit) {
    super.onHit(hit);
    if (level() instanceof ServerLevel level) {
      playSound(SoundRegistry.COAL_HIT, 1, 1);
      level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(getItem())), getX(), getY(), getZ(), 8, 0, 0, 0, 0.05);
      discard();
    }
  }
}
