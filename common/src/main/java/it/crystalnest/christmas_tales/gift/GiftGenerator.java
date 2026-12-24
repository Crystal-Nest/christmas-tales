package it.crystalnest.christmas_tales.gift;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.handler.GameplayReloadListener;
import it.crystalnest.christmas_tales.world.rule.GameplayRules;
import it.crystalnest.christmas_tales.world.rule.GiftBands;
import it.crystalnest.christmas_tales.world.rule.GiftCatalog;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import org.apache.commons.lang3.math.Fraction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * Gift contents generator.
 */
public final class GiftGenerator {
  /**
   * Loot table shared by naughty gifts and Krampus.
   */
  private static final ResourceKey<LootTable> NAUGHTY = ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(Constants.MOD_ID, "gifts/" + GiftBands.NAUGHTY));

  private GiftGenerator() {}

  /**
   * Selects a gift band and generates its contents from the active data packs.
   *
   * @param level server level providing the loot context.
   * @param karma player score at the time of the roll.
   * @param random source for all draws.
   * @return contents of at most one bundle.
   */
  public static List<ItemStack> roll(ServerLevel level, double karma, RandomSource random) {
    GameplayRules rules = GameplayReloadListener.get(level.getServer());
    String band = rules.bands().select(karma, random);
    return GiftBands.NAUGHTY.equals(band) ? naughty(level, random) : draw(rules.catalogs().get(band), random);
  }

  /**
   * Rolls the naughty loot table and limits its drops to one bundle.
   *
   * @param level server level providing the loot context.
   * @param random source for the loot table.
   * @return items accepted by the bundle, possibly empty for a custom loot table.
   */
  public static List<ItemStack> naughty(ServerLevel level, RandomSource random) {
    LootTable table = level.getServer().reloadableRegistries().getLootTable(NAUGHTY);
    LootParams params = new LootParams.Builder(level).create(LootContextParamSets.EMPTY);
    BundleContents.Mutable contents = new BundleContents.Mutable(BundleContents.EMPTY);
    table.getRandomItems(params, random).forEach(contents::tryInsert);
    return contents.toImmutable().itemCopyStream().toList();
  }

  /**
   * Draws entries without replacement until the bundle is full, no item fits or the stop option wins.<br>
   * Separate entries for the same item remain independent.
   *
   * @param catalog weighted rewards for a single band.
   * @param random source for entries, quantities and enchantments.
   * @return items accepted by the bundle, possibly empty if no reward fits.
   */
  public static List<ItemStack> draw(GiftCatalog catalog, RandomSource random) {
    List<Candidate> remaining = new ArrayList<>();
    for (GiftCatalog.Entry entry : catalog.entries()) {
      ItemStack unit = new ItemStack(entry.item());
      if (BundleContents.canItemBeInBundle(unit)) {
        Fraction cost = new BundleContents(List.of(ItemStackTemplate.fromNonEmptyStack(unit))).weight().getOrThrow();
        remaining.add(new Candidate(entry, cost));
      }
    }
    BundleContents.Mutable contents = new BundleContents.Mutable(BundleContents.EMPTY);
    boolean stopped = false;
    while (!stopped && !remaining.isEmpty() && contents.weight().compareTo(Fraction.ONE) < 0) {
      Fraction left = Fraction.ONE.subtract(contents.weight());
      remaining.removeIf(candidate -> candidate.cost().compareTo(left) > 0);
      if (!remaining.isEmpty()) {
        int stop = catalog.empty().filter(empty -> contents.weight().compareTo(Fraction.getFraction(empty.minimum(), 64)) >= 0).map(GiftCatalog.Empty::weight).orElse(0);
        int index = select(remaining, candidate -> candidate.entry().weight(), stop, random);
        stopped = index == remaining.size();
        if (!stopped) {
          Candidate candidate = remaining.remove(index);
          ItemStack stack = candidate.create(left, random);
          candidate.entry().enchant().ifPresent(name -> enchant(stack, catalog.enchantments().get(name), random));
          contents.tryInsert(stack);
        }
      }
    }
    return contents.toImmutable().itemCopyStream().toList();
  }

  /**
   * Selects an index by relative weight. Clamps the upper endpoint in case the random source rounds up to one.
   *
   * @param choices nonempty list of candidates.
   * @param weight positive weight of each candidate.
   * @param stop weight of the optional stop outcome.
   * @param random source for the selection.
   * @param <T> candidate type.
   * @return selected index or the list size for the stop outcome.
   */
  private static <T> int select(List<T> choices, ToIntFunction<T> weight, int stop, RandomSource random) {
    long total = stop;
    for (T choice : choices) {
      total += weight.applyAsInt(choice);
    }
    long value = Math.min(total - 1, (long) (random.nextDouble() * total));
    for (int i = 0; i < choices.size(); i++) {
      value -= weight.applyAsInt(choices.get(i));
      if (value < 0) {
        return i;
      }
    }
    return choices.size();
  }

  /**
   * Applies compatible enchantments from the selected family. Enchanted books can store any enchantment.
   *
   * @param stack reward to enchant.
   * @param family enchantment rules for this reward.
   * @param random source for the chance, enchantments and levels.
   */
  private static void enchant(ItemStack stack, GiftCatalog.Family family, RandomSource random) {
    // Consume the chance roll even for guaranteed enchantments to preserve seeded results.
    if (random.nextDouble() < family.chance() || family.chance() >= 1) {
      List<GiftCatalog.Spell> choices = new ArrayList<>(family.choices());
      if (!stack.is(Items.ENCHANTED_BOOK)) {
        choices.removeIf(spell -> !spell.id().value().canEnchant(stack));
      }
      for (int i = 0; i < family.rolls() && !choices.isEmpty(); i++) {
        GiftCatalog.Spell selected = choices.remove(select(choices, GiftCatalog.Spell::weight, 0, random));
        stack.enchant(selected.id(), random.nextIntBetweenInclusive(selected.min(), selected.max()));
        choices.removeIf(spell -> !Enchantment.areCompatible(selected.id(), spell.id()));
      }
    }
  }

  /**
   * Reward entry with the vanilla bundle cost of one unit.
   *
   * @param entry reward definition.
   * @param cost fraction of a bundle occupied by one item.
   */
  private record Candidate(GiftCatalog.Entry entry, Fraction cost) {
    /**
     * Rolls a quantity within the remaining capacity, taking the entire remainder if the minimum cannot fit.
     *
     * @param left free fraction of the bundle.
     * @param random source for the quantity.
     * @return reward before enchantments.
     */
    private ItemStack create(Fraction left, RandomSource random) {
      int limit = Math.min(entry.max(), left.divideBy(cost).intValue());
      int count = limit <= entry.min() ? limit : random.nextIntBetweenInclusive(entry.min(), limit);
      return new ItemStack(entry.item(), count);
    }
  }
}
