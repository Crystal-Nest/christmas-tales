package it.crystalnest.christmas_tales.sound;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.cobweb.api.registry.CobwebRegister;
import it.crystalnest.cobweb.api.registry.CobwebRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

/**
 * Sound event registry.
 */
public final class SoundRegistry {
  /**
   * Sound event register.
   */
  private static final CobwebRegister<SoundEvent> REGISTER = CobwebRegistry.of(Registries.SOUND_EVENT, Constants.MOD_ID);

  /**
   * Gift opening sound.
   */
  public static final SoundEvent GIFT_OPEN = register("gift_open");

  /**
   * Gift placement sound.
   */
  public static final SoundEvent GIFT_PLACE = register("gift_place");

  /**
   * Gift breaking sound.
   */
  public static final SoundEvent GIFT_BREAK = register("gift_break");

  /**
   * Topper activation chime.
   */
  public static final SoundEvent TOPPER_ON = register("topper_on");

  /**
   * Topper deactivation sound.
   */
  public static final SoundEvent TOPPER_OFF = register("topper_off");

  /**
   * Reindeer footsteps.
   */
  public static final SoundEvent REINDEER_STEP = register("reindeer_step");

  /**
   * Adult reindeer call.
   */
  public static final SoundEvent REINDEER_AMBIENT = register("reindeer_ambient");

  /**
   * Adult reindeer hurt sound.
   */
  public static final SoundEvent REINDEER_HURT = register("reindeer_hurt");

  /**
   * Adult reindeer death sound.
   */
  public static final SoundEvent REINDEER_DEATH = register("reindeer_death");

  /**
   * Fawn call.
   */
  public static final SoundEvent FAWN_AMBIENT = register("fawn_ambient");

  /**
   * Fawn hurt sound.
   */
  public static final SoundEvent FAWN_HURT = register("fawn_hurt");

  /**
   * Fawn death sound.
   */
  public static final SoundEvent FAWN_DEATH = register("fawn_death");

  /**
   * Bells at the start of a flyover.
   */
  public static final SoundEvent SLEIGH_BELLS = register("sleigh_bells");

  /**
   * Santa's ambient laugh.
   */
  public static final SoundEvent SANTA_LAUGH = register("santa_laugh");

  /**
   * Santa's distant laugh at the midpoint of a flyover.
   */
  public static final SoundEvent SANTA_FLYBY = register("santa_flyby");

  /**
   * Ambient growl.
   */
  public static final SoundEvent KRAMPUS_AMBIENT = register("krampus_ambient");

  /**
   * Krampus hurt sound.
   */
  public static final SoundEvent KRAMPUS_HURT = register("krampus_hurt");

  /**
   * Krampus death sound.
   */
  public static final SoundEvent KRAMPUS_DEATH = register("krampus_death");

  /**
   * Melee impact.
   */
  public static final SoundEvent KRAMPUS_MELEE = register("krampus_melee");

  /**
   * Throwing windup.
   */
  public static final SoundEvent KRAMPUS_THROW = register("krampus_throw");

  /**
   * Coal launch.
   */
  public static final SoundEvent COAL_LAUNCH = register("coal_launch");

  /**
   * Coal impact.
   */
  public static final SoundEvent COAL_HIT = register("coal_hit");

  /**
   * Krampus manifestation.
   */
  public static final SoundEvent KRAMPUS_APPEAR = register("krampus_appear");

  /**
   * Krampus departure.
   */
  public static final SoundEvent KRAMPUS_DISAPPEAR = register("krampus_disappear");

  private SoundRegistry() {}

  /**
   * Registers a sound event and returns the instance immediately for use in sound types.
   *
   * @param path sound path.
   * @return sound event available before registration completes.
   */
  private static SoundEvent register(String path) {
    SoundEvent event = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(Constants.MOD_ID, path));
    REGISTER.register(path, () -> event);
    return event;
  }

  /**
   * Called outside to load the class and register.
   */
  public static void register() {}
}
