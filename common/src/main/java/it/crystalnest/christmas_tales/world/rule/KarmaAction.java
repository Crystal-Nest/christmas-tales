package it.crystalnest.christmas_tales.world.rule;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import org.jspecify.annotations.NonNull;

/**
 * Configurable karma actions.
 */
public enum KarmaAction implements StringRepresentable {
  /**
   * Curing a zombie villager.
   */
  CURE_ZOMBIE_VILLAGER("cure_zombie_villager"),

  /**
   * Winning a raid.
   */
  HERO_OF_THE_VILLAGE("hero_of_the_village"),

  /**
   * Promoting a villager.
   */
  PROMOTE_VILLAGER("promote_villager"),

  /**
   * Repairing an iron golem.
   */
  REPAIR_GOLEM("repair_golem"),

  /**
   * Healing a villager.
   */
  HEAL_VILLAGER("heal_villager"),

  /**
   * Freeing an allay.
   */
  FREE_ALLAY("free_allay"),

  /**
   * Taming an animal.
   */
  TAME("tame"),

  /**
   * Breeding animals.
   */
  BREED("breed"),

  /**
   * Healing a pet.
   */
  HEAL_PET("heal_pet"),

  /**
   * Helping a baby animal grow.
   */
  RAISE_BABY("raise_baby"),

  /**
   * Healing another player.
   */
  HEAL_PLAYER("heal_player"),

  /**
   * Giving a gift to another player.
   */
  GIVE_GIFT("give_gift"),

  /**
   * Killing a pillager.
   */
  KILL_PILLAGER("kill_pillager"),

  /**
   * Killing an evoker.
   */
  KILL_EVOKER("kill_evoker"),

  /**
   * Killing a ravager.
   */
  KILL_RAVAGER("kill_ravager"),

  /**
   * Killing the Wither.
   */
  KILL_WITHER("kill_wither"),

  /**
   * Killing the Ender Dragon.
   */
  KILL_DRAGON("kill_dragon"),

  /**
   * Healing an elf.
   */
  HEAL_ELF("heal_elf"),

  /**
   * Healing a reindeer.
   */
  HEAL_REINDEER("heal_reindeer"),

  /**
   * Healing Rudolph.
   */
  HEAL_RUDOLPH("heal_rudolph"),

  /**
   * Healing Santa.
   */
  HEAL_SANTA("heal_santa"),

  /**
   * Killing Krampus.
   */
  KILL_KRAMPUS("kill_krampus"),

  /**
   * Hitting a villager.
   */
  HIT_VILLAGER("hit_villager"),

  /**
   * Killing a villager.
   */
  KILL_VILLAGER("kill_villager"),

  /**
   * Killing a baby villager.
   */
  KILL_VILLAGER_CHILD("kill_villager_child"),

  /**
   * Killing a wandering trader.
   */
  KILL_WANDERING_TRADER("kill_wandering_trader"),

  /**
   * Killing a village iron golem.
   */
  KILL_VILLAGE_GOLEM("kill_village_golem"),

  /**
   * Killing an allay.
   */
  KILL_ALLAY("kill_allay"),

  /**
   * Abandoning a raid.
   */
  ABANDON_RAID("abandon_raid"),

  /**
   * Starting a fire in a village.
   */
  VILLAGE_FIRE("village_fire"),

  /**
   * Killing an adult animal.
   */
  KILL_ANIMAL("kill_animal"),

  /**
   * Killing a baby animal.
   */
  KILL_BABY("kill_baby"),

  /**
   * Killing one's own pet.
   */
  KILL_OWN_PET("kill_own_pet"),

  /**
   * Killing another player's pet.
   */
  KILL_OTHER_PET("kill_other_pet"),

  /**
   * Setting an animal on fire.
   */
  ANIMAL_FIRE("animal_fire"),

  /**
   * Killing another player without provocation.
   */
  UNPROVOKED_KILL("unprovoked_kill"),

  /**
   * Repeatedly killing the same player.
   */
  REPEAT_KILL("repeat_kill"),

  /**
   * Hitting an elf.
   */
  HIT_ELF("hit_elf"),

  /**
   * Killing an elf.
   */
  KILL_ELF("kill_elf"),

  /**
   * Killing a reindeer.
   */
  KILL_REINDEER("kill_reindeer"),

  /**
   * Killing Rudolph.
   */
  KILL_RUDOLPH("kill_rudolph"),

  /**
   * Hitting Santa.
   */
  HIT_SANTA("hit_santa"),

  /**
   * Killing Santa.
   */
  KILL_SANTA("kill_santa"),

  /**
   * Opening another player's gift.
   */
  OPEN_OTHERS_GIFT("open_others_gift");

  /**
   * Codec for the supported karma actions.
   */
  public static final Codec<KarmaAction> CODEC = StringRepresentable.fromEnum(KarmaAction::values);

  /**
   * Stable identifier in the karma rules.
   */
  private final String name;

  /**
   * @param name serialized action name.
   */
  KarmaAction(String name) {
    this.name = name;
  }

  @Override
  public @NonNull String getSerializedName() {
    return name;
  }
}
