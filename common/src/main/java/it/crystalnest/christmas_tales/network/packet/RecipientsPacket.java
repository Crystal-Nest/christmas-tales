package it.crystalnest.christmas_tales.network.packet;

import io.netty.buffer.ByteBuf;
import it.crystalnest.christmas_tales.Constants;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 * Batch of known gift recipients.
 *
 * @param session interaction bound to the held gift.
 * @param index zero-based group index.
 * @param last whether this group completes the list.
 * @param entries profiles in this group.
 */
public record RecipientsPacket(GiftSession session, int index, boolean last, List<Recipient> entries) implements CustomPacketPayload {
  /**
   * Packet identifier.
   */
  public static final Type<RecipientsPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "recipients"));

  /**
   * Maximum profiles in a single packet.
   */
  public static final int LIMIT = 2048;

  /**
   * Packet stream codec.
   */
  public static final StreamCodec<ByteBuf, RecipientsPacket> CODEC = StreamCodec.composite(
    GiftSession.CODEC,
    RecipientsPacket::session,
    ByteBufCodecs.VAR_INT,
    RecipientsPacket::index,
    ByteBufCodecs.BOOL,
    RecipientsPacket::last,
    Recipient.CODEC.apply(ByteBufCodecs.list(LIMIT)),
    RecipientsPacket::entries,
    RecipientsPacket::new
  );

  @Override
  public @NonNull Type<RecipientsPacket> type() {
    return TYPE;
  }
}
