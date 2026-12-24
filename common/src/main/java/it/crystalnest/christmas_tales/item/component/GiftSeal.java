package it.crystalnest.christmas_tales.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.Optional;
import java.util.UUID;

/**
 * Gift identity and optional signature.
 *
 * @param serial unique identity of the sealed contents.
 * @param sender responsible player, absent for Santa.
 * @param credit whether the sender was eligible for karma.
 * @param card signed message, absent on anonymous gifts and unsigned drafts.
 */
public record GiftSeal(UUID serial, Optional<UUID> sender, boolean credit, Optional<Card> card) {
  /**
   * Persistent and synchronized gift metadata.
   */
  public static final Codec<GiftSeal> CODEC = RecordCodecBuilder.create(
    instance -> instance.group(
      UUIDUtil.CODEC.fieldOf("serial").forGetter(GiftSeal::serial),
      UUIDUtil.CODEC.optionalFieldOf("sender").forGetter(GiftSeal::sender),
      Codec.BOOL.fieldOf("credit").forGetter(GiftSeal::credit),
      Card.CODEC.optionalFieldOf("card").forGetter(GiftSeal::card)
    ).apply(instance, GiftSeal::new)
  );

  /**
   * Immutable card with display names captured when signing.
   *
   * @param author sender name, empty for Santa.
   * @param recipient target account.
   * @param name recipient name, empty when unknown.
   * @param message single line supplied by the sender, empty for Santa's localized greeting.
   */
  public record Card(String author, UUID recipient, String name, String message) {
    /**
     * Maximum length in UTF-16 code units.
     */
    public static final int LIMIT = 80;

    /**
     * Stored card fields.
     */
    private static final Codec<Card> CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
        Codec.STRING.fieldOf("author").forGetter(Card::author),
        UUIDUtil.CODEC.fieldOf("recipient").forGetter(Card::recipient),
        Codec.STRING.fieldOf("name").forGetter(Card::name),
        Codec.string(0, LIMIT).fieldOf("message").forGetter(Card::message)
      ).apply(instance, Card::new)
    );
  }
}
