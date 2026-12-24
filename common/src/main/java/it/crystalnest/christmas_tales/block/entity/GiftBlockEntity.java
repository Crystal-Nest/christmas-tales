package it.crystalnest.christmas_tales.block.entity;

import it.crystalnest.christmas_tales.gift.Gifts;
import it.crystalnest.christmas_tales.item.component.DataComponentRegistry;
import it.crystalnest.christmas_tales.item.component.GiftSeal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Block entity for a sealed gift and its wrapping color.
 */
public final class GiftBlockEntity extends BlockEntity {
  /**
   * Stored gift and its components.
   */
  private ItemStack item = ItemStack.EMPTY;

  /**
   * Wrapping color available to terrain rendering threads.
   */
  private volatile int tint = -1;

  /**
   * Returns the opaque paper color.
   *
   * @return ARGB value.
   */
  public int tint() {
    return tint;
  }

  @Override
  public @NonNull CompoundTag getUpdateTag(HolderGetter.@NonNull Provider registries) {
    CompoundTag tag = new CompoundTag();
    tag.putInt("tint", tint);
    return tag;
  }

  @Override
  public ClientboundBlockEntityDataPacket getUpdatePacket() {
    return ClientboundBlockEntityDataPacket.create(this);
  }

  /**
   * @param pos block position.
   * @param state current block state.
   */
  public GiftBlockEntity(BlockPos pos, BlockState state) {
    super(BlockEntityRegistry.GIFT.get(), pos, state);
  }

  /**
   * Returns a copy of the stored gift.
   *
   * @return a copy containing exactly one item or an empty stack.
   */
  public ItemStack item() {
    return item.copy();
  }

  /**
   * Stores a single gift and synchronizes its wrapping color.
   *
   * @param stack original placed item.
   */
  public void store(ItemStack stack) {
    item = stack.copyWithCount(1);
    tint = Gifts.paper(item);
    setChanged();
    if (level != null && !level.isClientSide()) {
      level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }
  }

  /**
   * Returns the identity used to display the gift label.
   *
   * @return gift seal, or {@code null} for an unclaimed gift.
   */
  @Nullable
  public GiftSeal seal() {
    return item.get(DataComponentRegistry.GIFT_SEAL.get());
  }

  @Override
  protected void saveAdditional(@NonNull ValueOutput output) {
    super.saveAdditional(output);
    output.store("parcel", ItemStack.OPTIONAL_CODEC, item);
  }

  @Override
  protected void loadAdditional(@NonNull ValueInput input) {
    super.loadAdditional(input);
    if (level != null && level.isClientSide()) {
      tint = input.getIntOr("tint", -1);
      level.setBlocksDirty(worldPosition, Blocks.AIR.defaultBlockState(), getBlockState());
    } else {
      item = input.read("parcel", ItemStack.OPTIONAL_CODEC).orElse(ItemStack.EMPTY);
      tint = input.getIntOr("tint", Gifts.paper(item));
    }
  }
}
