package it.crystalnest.christmas_tales.network.packet;

import io.netty.buffer.ByteBuf;
import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.item.component.GiftSeal;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

/**
 * Gift signature request.
 *
 * @param session interaction bound to the held gift.
 * @param recipient selected player identity.
 * @param message plain text of the card.
 */
public record SignGiftPacket(GiftSession session, UUID recipient, String message) implements CustomPacketPayload {
  /**
   * Packet identifier.
   */
  public static final Type<SignGiftPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "sign_gift"));

  /**
   * Packet stream codec.
   */
  public static final StreamCodec<ByteBuf, SignGiftPacket> CODEC = StreamCodec.composite(
    GiftSession.CODEC,
    SignGiftPacket::session,
    UUIDUtil.STREAM_CODEC,
    SignGiftPacket::recipient,
    ByteBufCodecs.stringUtf8(GiftSeal.Card.LIMIT),
    SignGiftPacket::message,
    SignGiftPacket::new
  );

  @Override
  public @NonNull Type<SignGiftPacket> type() {
    return TYPE;
  }
}
