package it.crystalnest.christmas_tales.karma;

import it.crystalnest.christmas_tales.entity.Krampus;
import it.crystalnest.christmas_tales.entity.Reindeer;
import it.crystalnest.christmas_tales.entity.SantaClaus;
import it.crystalnest.christmas_tales.handler.GameplayReloadListener;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;
import it.crystalnest.christmas_tales.world.rule.KarmaRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.TraderLlama;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jspecify.annotations.Nullable;

/**
 * Karma attribution for damage, retaliation and kills.
 */
public final class Combat {
  /**
   * Persistent origin tag for enemies created by a raid wave.
   */
  public static final String RAID_SPAWN = "christmas_tales_raid_spawn";

  private Combat() {}

  /**
   * Records a real nonlethal hit. The first attacker stays the aggressor during a fight.
   *
   * @param victim living victim.
   * @param source damage origin.
   */
  public static void hit(LivingEntity victim, DamageSource source) {
    if (victim.isAlive() && source.getEntity() instanceof ServerPlayer player && Karma.counts(player)) {
      Care.injured(player, victim);
      ChristmasData data = ChristmasData.get(player.level().getServer());
      KarmaRules settings = GameplayReloadListener.get(player.level().getServer()).karma();
      long now = player.level().getGameTime();
      if (victim instanceof ServerPlayer other && other != player) {
        data.attack(player.getUUID(), other.getUUID(), now, settings.defenceWindow());
      } else if ((victim instanceof Villager || victim instanceof SantaClaus) && data.hit(player.getUUID(), victim.getUUID(), now, settings.hitCooldown())) {
        Karma.award(player, victim instanceof SantaClaus ? KarmaAction.HIT_SANTA : KarmaAction.HIT_VILLAGER);
      }
    }
  }

  /**
   * Scores one killing blow, ignoring environmental deaths unrelated to a player.
   *
   * @param player player credited by vanilla.
   * @param victim defeated entity.
   * @param source final damage.
   */
  public static void killed(ServerPlayer player, Entity victim, DamageSource source) {
    boolean fire = source.is(DamageTypeTags.IS_FIRE);
    boolean attributable = source.getEntity() == player || fire && source.getEntity() == null && !(victim instanceof Krampus);
    if (Karma.counts(player) && player != victim && attributable && victim instanceof LivingEntity living) {
      if (living instanceof ServerPlayer other) {
        playerKill(player, other);
      } else {
        KarmaAction action = killType(player, living);
        if (action != null) {
          Karma.award(player, action);
          if (fire || victim.isOnFire() || fireAspect(player, source)) {
            switch (action) {
              case KILL_VILLAGER, KILL_VILLAGER_CHILD, KILL_WANDERING_TRADER, KILL_VILLAGE_GOLEM, KILL_ALLAY -> Karma.award(player, KarmaAction.VILLAGE_FIRE);
              case KILL_ANIMAL, KILL_BABY, KILL_OWN_PET, KILL_OTHER_PET, KILL_REINDEER, KILL_RUDOLPH -> Karma.award(player, KarmaAction.ANIMAL_FIRE);
            }
          }
        }
      }
    }
  }

  /**
   * Includes the lethal first strike before vanilla finishes applying combustion.
   *
   * @param player attacking player.
   * @param source damage source.
   * @return whether the weapon has Fire Aspect.
   */
  private static boolean fireAspect(ServerPlayer player, DamageSource source) {
    ItemStack item = source.getWeaponItem();
    return item != null && !item.isEmpty() && EnchantmentHelper.getItemEnchantmentLevel(player.registryAccess().getOrThrow(Enchantments.FIRE_ASPECT), item) > 0;
  }

  /**
   * Keeps legitimate retaliation neutral and applies the repeat penalty once per additional kill.
   *
   * @param killer credited player.
   * @param other victim.
   */
  private static void playerKill(ServerPlayer killer, ServerPlayer other) {
    long now = killer.level().getGameTime();
    int window = GameplayReloadListener.get(killer.level().getServer()).karma().repeatWindow();
    ChristmasData data = ChristmasData.get(killer.level().getServer());
    for (KarmaAction penalty : data.finishFight(killer.getUUID(), other.getUUID(), now, window)) {
      Karma.award(killer, penalty);
    }
  }

  /**
   * Chooses the single most specific base action for a non-player kill.
   *
   * @param player killer.
   * @param victim defeated mob.
   * @return action key, or {@code null} for a neutral kill.
   */
  private static @Nullable KarmaAction killType(ServerPlayer player, LivingEntity victim) {
    if (victim instanceof Villager) {
      return victim.isBaby() ? KarmaAction.KILL_VILLAGER_CHILD : KarmaAction.KILL_VILLAGER;
    }
    if (victim instanceof IronGolem golem && !golem.isPlayerCreated()) {
      return KarmaAction.KILL_VILLAGE_GOLEM;
    }
    if (victim.is(EntityTypes.WANDERING_TRADER)) {
      return KarmaAction.KILL_WANDERING_TRADER;
    }
    if (victim.is(EntityTypes.ALLAY)) {
      return KarmaAction.KILL_ALLAY;
    }
    if (victim.entityTags().contains(RAID_SPAWN)) {
      return null;
    }
    if (victim.is(EntityTypes.PILLAGER)) {
      return KarmaAction.KILL_PILLAGER;
    }
    if (victim.is(EntityTypes.EVOKER)) {
      return KarmaAction.KILL_EVOKER;
    }
    if (victim.is(EntityTypes.RAVAGER)) {
      return KarmaAction.KILL_RAVAGER;
    }
    if (victim.is(EntityTypes.WITHER)) {
      return KarmaAction.KILL_WITHER;
    }
    if (victim.is(EntityTypes.ENDER_DRAGON)) {
      return KarmaAction.KILL_DRAGON;
    }
    return switch (victim) {
      case Krampus _ -> KarmaAction.KILL_KRAMPUS;
      case SantaClaus _ -> KarmaAction.KILL_SANTA;
      case Reindeer deer when deer.isRudolph() -> KarmaAction.KILL_RUDOLPH;
      case Animal animal -> animalKill(player, animal);
      default -> null;
    };
  }

  /**
   * Distinguishes pets even while their owners are offline.
   *
   * @param player responsible player.
   * @param animal killed animal.
   * @return action key.
   */
  private static KarmaAction animalKill(ServerPlayer player, Animal animal) {
    if (animal instanceof OwnableEntity pet && pet.getOwnerReference() != null) {
      return pet.getOwnerReference().matches(player) ? KarmaAction.KILL_OWN_PET : KarmaAction.KILL_OTHER_PET;
    }
    if (animal instanceof TraderLlama) {
      return KarmaAction.KILL_OTHER_PET;
    }
    if (animal.isBaby()) {
      return KarmaAction.KILL_BABY;
    }
    return animal instanceof Reindeer ? KarmaAction.KILL_REINDEER : KarmaAction.KILL_ANIMAL;
  }
}
