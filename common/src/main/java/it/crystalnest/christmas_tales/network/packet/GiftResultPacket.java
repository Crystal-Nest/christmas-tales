package it.crystalnest.christmas_tales.network.packet;

import io.netty.buffer.ByteBuf;
import it.crystalnest.christmas_tales.Constants;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

/**
 * Server response to a gift signature request.
 *
 * @param session interaction bound to the held gift.
 * @param success whether the gift was signed.
 */
public record GiftResultPacket(GiftSession session, boolean success) implements CustomPacketPayload {
  /**
   * Packet identifier.
   */
  public static final Type<GiftResultPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "gift_result"));

  /**
   * Packet stream codec.
   */
  public static final StreamCodec<ByteBuf, GiftResultPacket> CODEC = StreamCodec.composite(
    GiftSession.CODEC,
    GiftResultPacket::session,
    ByteBufCodecs.BOOL,
    GiftResultPacket::success,
    GiftResultPacket::new
  );

  @Override
  public @NonNull Type<GiftResultPacket> type() {
    return TYPE;
  }
}
