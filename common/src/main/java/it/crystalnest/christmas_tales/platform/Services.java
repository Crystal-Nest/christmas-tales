package it.crystalnest.christmas_tales.platform;

import it.crystalnest.christmas_tales.platform.services.GameplayService;

import java.util.ServiceLoader;

/**
 * Platform services.
 */
public final class Services {
  /**
   * Access to the active server gameplay rules.
   */
  public static final GameplayService GAMEPLAY = ServiceLoader.load(GameplayService.class).findFirst().orElseThrow();

  private Services() {}
}
