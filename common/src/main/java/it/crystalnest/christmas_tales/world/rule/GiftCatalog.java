package it.crystalnest.christmas_tales.world.rule;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Weighted gift rewards.
 *
 * @param entries available prizes.
 * @param enchantments enchantment families by name.
 * @param empty optional stop roll.
 */
public record GiftCatalog(List<Entry> entries, Map<String, Family> enchantments, Optional<Empty> empty) {

  /**
   * Weight field shared by the gift catalog codecs.
   */
  private static final String WEIGHT_FIELD = "weight";

  /**
   * Codec for the weighted rewards in one gift catalog.
   */
  public static final Codec<GiftCatalog> CODEC = RecordCodecBuilder.<GiftCatalog>create(
    instance -> instance.group(
      Entry.CODEC.listOf().fieldOf("entries").forGetter(GiftCatalog::entries),
      Codec.unboundedMap(Codec.STRING, Family.CODEC).fieldOf("enchantments").forGetter(GiftCatalog::enchantments),
      Empty.CODEC.optionalFieldOf("empty").forGetter(GiftCatalog::empty)
    ).apply(instance, GiftCatalog::new)
  ).validate(GiftCatalog::validate);

  /**
   * Checks the reward list and enchantment family references.
   *
   * @return the validated definition or its rejection reason.
   */
  private DataResult<GiftCatalog> validate() {
    if (entries.isEmpty()) {
      return DataResult.error(() -> "Empty gift catalog");
    }
    for (Entry entry : entries) {
      if (entry.enchant().isPresent() && !enchantments.containsKey(entry.enchant().get())) {
        return DataResult.error(() -> "Unknown enchantment family " + entry.enchant().get());
      }
    }
    return DataResult.success(this);
  }

  /**
   * Weighted item and quantity range.
   *
   * @param item registered prize.
   * @param weight selection weight.
   * @param min preferred minimum quantity.
   * @param max maximum quantity.
   * @param enchant optional enchantment family name.
   */
  public record Entry(Holder<Item> item, int weight, int min, int max, Optional<String> enchant) {
    /**
     * Codec for the weighted item and quantity range.
     */
    public static final Codec<Entry> CODEC = RecordCodecBuilder.<Entry>create(
      instance -> instance.group(
        Item.CODEC.fieldOf("item").forGetter(Entry::item),
        RuleCodecs.POSITIVE_COUNT.fieldOf(WEIGHT_FIELD).forGetter(Entry::weight),
        RuleCodecs.POSITIVE_COUNT.fieldOf("min").forGetter(Entry::min),
        RuleCodecs.POSITIVE_COUNT.fieldOf("max").forGetter(Entry::max),
        Codec.STRING.optionalFieldOf("enchant").forGetter(Entry::enchant)
      ).apply(instance, Entry::new)
    ).validate(Entry::validate);

    /**
     * Validates the quantity range and bundle eligibility.
     *
     * @return the validated definition or its rejection reason.
     */
    private DataResult<Entry> validate() {
      // Item.CODEC excludes air. Stacks cannot be constructed until registry components are bound.
      if (min > max || !item.value().canFitInsideContainerItems()) {
        return DataResult.error(() -> "Invalid quantity or unsuitable bundle item " + item);
      }
      return DataResult.success(this);
    }
  }

  /**
   * Enchantment rolls for related rewards.
   *
   * @param rolls number of attempts.
   * @param chance probability per attempt.
   * @param choices weighted enchantments.
   */
  public record Family(int rolls, double chance, List<Spell> choices) {
    /**
     * Codec for the enchantment rolls for related rewards.
     */
    public static final Codec<Family> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
        RuleCodecs.integer(0, 16).fieldOf("rolls").forGetter(Family::rolls),
        RuleCodecs.PROBABILITY.fieldOf("chance").forGetter(Family::chance),
        Spell.CODEC.listOf().fieldOf("choices").forGetter(Family::choices)
      ).apply(instance, Family::new)
    );
  }

  /**
   * Weighted enchantment and level range.
   *
   * @param id registered enchantment.
   * @param min lowest level.
   * @param max highest level.
   * @param weight selection weight.
   */
  public record Spell(Holder<Enchantment> id, int min, int max, int weight) {
    /**
     * Codec for the weighted enchantment and level range.
     */
    public static final Codec<Spell> CODEC = RecordCodecBuilder.<Spell>create(
      instance -> instance.group(
        Enchantment.CODEC.fieldOf("id").forGetter(Spell::id),
        RuleCodecs.POSITIVE_COUNT.fieldOf("min").forGetter(Spell::min),
        RuleCodecs.POSITIVE_COUNT.fieldOf("max").forGetter(Spell::max),
        RuleCodecs.POSITIVE_COUNT.fieldOf(WEIGHT_FIELD).forGetter(Spell::weight)
      ).apply(instance, Spell::new)
    ).validate(Spell::validate);

    /**
     * Validates the enchantment level range.
     *
     * @return the validated definition or its rejection reason.
     */
    private DataResult<Spell> validate() {
      if (min > max || max > id.value().getMaxLevel()) {
        return DataResult.error(() -> "Invalid enchantment levels for " + id);
      }
      return DataResult.success(this);
    }
  }

  /**
   * Optional stop roll for partially filled gifts.
   *
   * @param minimum required occupied capacity in sixty-fourths.
   * @param weight selection weight.
   */
  public record Empty(int minimum, int weight) {
    /**
     * Codec for the optional stop roll for partially filled gifts.
     */
    public static final Codec<Empty> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
        RuleCodecs.integer(1, 63).fieldOf("minimum").forGetter(Empty::minimum),
        RuleCodecs.POSITIVE_COUNT.fieldOf(WEIGHT_FIELD).forGetter(Empty::weight)
      ).apply(instance, Empty::new)
    );
  }
}
