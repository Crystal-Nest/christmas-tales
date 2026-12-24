package it.crystalnest.christmas_tales.world.rule;

import java.util.Map;

/**
 * Gameplay rules for the current data pack selection.
 *
 * @param karma action scores and limits.
 * @param encounters full moon and encounter settings.
 * @param bands gift selection rules.
 * @param catalogs rewards by referenced band name.
 */
public record GameplayRules(KarmaRules karma, EncounterRules encounters, GiftBands bands, Map<String, GiftCatalog> catalogs) {}
