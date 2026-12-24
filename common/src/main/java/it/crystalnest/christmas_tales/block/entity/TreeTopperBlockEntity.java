package it.crystalnest.christmas_tales.block.entity;

import it.crystalnest.christmas_tales.item.ItemRegistry;
import it.crystalnest.christmas_tales.item.component.DataComponentRegistry;
import it.crystalnest.christmas_tales.world.data.ChristmasData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

/**
 * Portable identity of a Christmas tree topper.
 */
public final class TreeTopperBlockEntity extends BlockEntity {

  /**
   * Key for the membership stored in the Overworld.
   */
  private UUID id = UUID.randomUUID();

  /**
   * @param pos topper position.
   * @param state topper state.
   */
  public TreeTopperBlockEntity(BlockPos pos, BlockState state) {
    super(BlockEntityRegistry.TOPPER.get(), pos, state);
  }

  /**
   * Returns the persistent identity.
   *
   * @return topper identity.
   */
  public UUID id() {
    return id;
  }

  /**
   * Restores the identity of a previously collected topper.
   *
   * @param stack placed item.
   */
  public void restore(ItemStack stack) {
    id = stack.getOrDefault(DataComponentRegistry.TOPPER_ID.get(), id);
    setChanged();
  }

  /**
   * Creates the drop for this topper.
   *
   * @return portable topper without player data.
   */
  public ItemStack item() {
    ItemStack item = new ItemStack(ItemRegistry.TOPPER.get());
    item.set(DataComponentRegistry.TOPPER_ID.get(), id);
    return item;
  }

  @Override
  protected void saveAdditional(@NonNull ValueOutput output) {
    super.saveAdditional(output);
    output.store("topper_id", UUIDUtil.CODEC, id);
  }

  @Override
  protected void loadAdditional(@NonNull ValueInput input) {
    super.loadAdditional(input);
    id = input.read("topper_id", UUIDUtil.CODEC).orElse(id);
  }

  @Override
  public void preRemoveSideEffects(@NonNull BlockPos pos, @NonNull BlockState state) {
    if (level instanceof ServerLevel world && world.dimension() == Level.OVERWORLD) {
      ChristmasData.get(world.getServer()).forgetTopper(id, pos);
    }
    super.preRemoveSideEffects(pos, state);
  }
}
