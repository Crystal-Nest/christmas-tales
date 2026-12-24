package it.crystalnest.christmas_tales.network.packet;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/**
 * Gift recipient.
 *
 * @param id player identity.
 * @param name last known player name.
 */
public record Recipient(UUID id, String name) {
  /**
   * Stream codec for gift recipients.
   */
  public static final StreamCodec<ByteBuf, Recipient> CODEC = StreamCodec.composite(
    UUIDUtil.STREAM_CODEC,
    Recipient::id,
    ByteBufCodecs.stringUtf8(64),
    Recipient::name,
    Recipient::new
  );
}
