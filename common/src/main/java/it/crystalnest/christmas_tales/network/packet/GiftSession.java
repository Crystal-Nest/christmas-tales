package it.crystalnest.christmas_tales.network.packet;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/**
 * Signing session for a held gift.
 *
 * @param id random interaction identifier.
 * @param serial gift identity.
 * @param offhand whether the gift is in the off hand.
 */
public record GiftSession(UUID id, UUID serial, boolean offhand) {
  /**
   * Stream codec for signing sessions.
   */
  public static final StreamCodec<ByteBuf, GiftSession> CODEC = StreamCodec.composite(
    UUIDUtil.STREAM_CODEC,
    GiftSession::id,
    UUIDUtil.STREAM_CODEC,
    GiftSession::serial,
    ByteBufCodecs.BOOL,
    GiftSession::offhand,
    GiftSession::new
  );
}
