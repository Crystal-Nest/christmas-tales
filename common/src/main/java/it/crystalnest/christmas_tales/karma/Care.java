package it.crystalnest.christmas_tales.karma;

import it.crystalnest.christmas_tales.entity.Reindeer;
import it.crystalnest.christmas_tales.entity.SantaClaus;
import it.crystalnest.christmas_tales.world.rule.KarmaAction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.projectile.Projectile;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.UUID;

/**
 * Karma attribution for healing and growth.
 */
public final class Care {
  /**
   * Tag prefix for players responsible for damage since the last full recovery.
   */
  private static final String HURT_PREFIX = "christmas_tales_hurt_";

  /**
   * Tag prefix for the last player to accelerate growth.
   */
  private static final String FED_PREFIX = "christmas_tales_fed_";

  /**
   * Tag prefix for the source of regeneration.
   */
  private static final String REGEN_PREFIX = "christmas_tales_regen_";

  private Care() {}

  /**
   * Records the source of damage, including self-inflicted damage.
   *
   * @param player player who caused damage.
   * @param target injured party.
   */
  public static void injured(ServerPlayer player, LivingEntity target) {
    if (action(target) != null && target.getHealth() < target.getMaxHealth()) {
      target.addTag(HURT_PREFIX + player.getUUID());
    }
  }

  /**
   * Drops all outstanding damage exclusions at full health.
   *
   * @param target healed entity.
   */
  public static void recovered(LivingEntity target) {
    if (!target.level().isClientSide() && target.getHealth() >= target.getMaxHealth() && !target.entityTags().isEmpty()) {
      clear(target, HURT_PREFIX);
    }
  }

  /**
   * Takes the health and age snapshot before an interaction.
   *
   * @param player acting player.
   * @param entity interaction target.
   * @return captured pre-interaction data for a supported entity or {@code null}.
   */
  public static @Nullable Snapshot before(ServerPlayer player, Entity entity) {
    if (Karma.counts(player) && entity instanceof LivingEntity living && player != living && living.isAlive()) {
      return new Snapshot(living, player.getUUID(), living.getHealth(), living instanceof Animal animal ? animal.getAge() : 0, allowed(living, player.getUUID()));
    }
    return null;
  }

  /**
   * Determines whether the current injuries permit credit to the acting player.
   *
   * @param living beneficiary.
   * @param player player UUID.
   * @return whether the player may receive credit.
   */
  private static boolean allowed(LivingEntity living, UUID player) {
    return !living.entityTags().contains(HURT_PREFIX + player) && !living.entityTags().contains(HURT_PREFIX + living.getUUID());
  }

  /**
   * Records a regeneration source once, even though its effect can tick many times.
   *
   * @param target effect recipient.
   * @param source player, potion, cloud or other effect origin.
   */
  public static void regeneration(LivingEntity target, @Nullable Entity source) {
    if (target.level() instanceof ServerLevel) {
      clear(target, REGEN_PREFIX);
      Entity owner = switch (source) {
        case AreaEffectCloud cloud -> cloud.getOwner();
        case Projectile projectile -> projectile.getOwner();
        case null -> null;
        default -> source;
      };
      if (owner instanceof ServerPlayer player && target != player && Karma.counts(player) && action(target) != null && allowed(target, player.getUUID())) {
        target.addTag(REGEN_PREFIX + player.getUUID());
      }
    }
  }

  /**
   * Captures attribution before the first effective regeneration tick.
   *
   * @param target beneficiary.
   * @return snapshot or {@code null} if there is no eligible healer.
   */
  public static @Nullable Snapshot regenerationTick(LivingEntity target) {
    if (target.getHealth() < target.getMaxHealth() && target.isAlive()) {
      UUID player = tagged(target, REGEN_PREFIX);
      if (player != null) {
        return new Snapshot(target, player, target.getHealth(), 0, allowed(target, player));
      }
    }
    return null;
  }

  /**
   * Awards the last player who fed the animal, only on the transition into adulthood.
   *
   * @param mob mob changing age.
   */
  public static void adulthood(AgeableMob mob) {
    if (mob instanceof Animal animal && !animal.isBaby() && animal.level() instanceof ServerLevel level) {
      UUID player = tagged(mob, FED_PREFIX);
      if (player != null) {
        clear(mob, FED_PREFIX);
        Karma.award(level, player, KarmaAction.RAISE_BABY);
      }
    }
  }

  /**
   * Removes old tags of a single kind.
   *
   * @param target entity holding the tags.
   * @param prefix tag family.
   */
  private static void clear(LivingEntity target, String prefix) {
    for (String tag : new ArrayList<>(target.entityTags())) {
      if (tag.startsWith(prefix)) {
        target.removeTag(tag);
      }
    }
  }

  /**
   * Extracts the stored player identity.
   *
   * @param target tagged entity.
   * @param prefix tag family.
   * @return player UUID or {@code null} if missing or invalid.
   */
  private static @Nullable UUID tagged(LivingEntity target, String prefix) {
    for (String tag : target.entityTags()) {
      if (tag.startsWith(prefix)) {
        try {
          return UUID.fromString(tag.substring(prefix.length()));
        } catch (IllegalArgumentException ignored) {
          // Ignore malformed command tags.
        }
      }
    }
    return null;
  }

  /**
   * Chooses the single most specific action supported by a living entity.
   *
   * @param target beneficiary.
   * @return action key or {@code null} for unsupported interactions.
   */
  private static @Nullable KarmaAction action(LivingEntity target) {
    return switch (target) {
      case SantaClaus _ -> KarmaAction.HEAL_SANTA;
      case Reindeer deer -> deer.isRudolph() ? KarmaAction.HEAL_RUDOLPH : KarmaAction.HEAL_REINDEER;
      case Villager _ -> KarmaAction.HEAL_VILLAGER;
      case IronGolem _ -> KarmaAction.REPAIR_GOLEM;
      case ServerPlayer _ -> KarmaAction.HEAL_PLAYER;
      case OwnableEntity pet when pet.getOwnerReference() != null -> KarmaAction.HEAL_PET;
      default -> null;
    };
  }

  /**
   * Health and growth state before an interaction or effect.
   *
   * @param target beneficiary.
   * @param player actor UUID.
   * @param health starting health.
   * @param age starting age.
   * @param eligible whether the actor was permitted to heal this target.
   */
  public record Snapshot(LivingEntity target, UUID player, float health, int age, boolean eligible) {
    /**
     * Consumes regeneration attribution only when this tick actually restores health.
     */
    public void finishRegeneration() {
      if (target.getHealth() > health) {
        clear(target, REGEN_PREFIX);
        finish(true);
      }
    }

    /**
     * Credits effective healing once and remembers a genuine age boost.
     *
     * @param potion whether the interaction was a potion effect.
     */
    public void finish(boolean potion) {
      if (target.level() instanceof ServerLevel level) {
        if (eligible && target.getHealth() > health && (potion || !(target instanceof ServerPlayer)) && (!potion || !(target instanceof IronGolem))) {
          KarmaAction action = action(target);
          if (action != null) {
            Karma.award(level, player, action);
          }
        }
        if (age < 0 && target instanceof Animal animal && animal.getAge() > age) {
          clear(animal, FED_PREFIX);
          animal.addTag(FED_PREFIX + player);
          adulthood(animal);
        }
      }
    }
  }
}
