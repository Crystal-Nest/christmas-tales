package it.crystalnest.christmas_tales.client.model;

import com.mojang.serialization.MapCodec;
import it.crystalnest.christmas_tales.Constants;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.BundleSelectedItemSpecialRenderer;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

/**
 * Selected bundle item fitted between the back and front of the open gift box.
 */
public final class GiftBoxSelectedItemModel extends BundleSelectedItemSpecialRenderer {

  /**
   * Item model identifier.
   */
  public static final Identifier ID = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "gift_box_selected_item");

  /**
   * Shared renderer for the selected item.
   */
  private static final GiftBoxSelectedItemModel INSTANCE = new GiftBoxSelectedItemModel();

  private GiftBoxSelectedItemModel() {}

  @Override
  public void update(ItemStackRenderState output, @NonNull ItemStack item, @NonNull ItemModelResolver resolver, @NonNull ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
    int start = output.activeLayerCount;
    super.update(output, item, resolver, displayContext, level, owner, seed);
    if (displayContext == ItemDisplayContext.GUI) {
      Matrix4f fit = new Matrix4f().translation(0.5F, 0.61F, 0.5F).scale(0.75F, 0.75F, 1).translate(-0.5F, -0.5F, -0.5F);
      for (int i = start; i < output.activeLayerCount; i++) {
        output.layers[i].setLocalTransform(fit);
      }
    }
  }

  /**
   * Unbaked model with no external dependencies.
   */
  public record Unbaked() implements ItemModel.Unbaked {
    /**
     * Codec for the parameterless model.
     */
    public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

    @Override
    public @NonNull MapCodec<Unbaked> type() {
      return MAP_CODEC;
    }

    @Override
    public @NonNull ItemModel bake(ItemModel.@NonNull BakingContext context, @NonNull Matrix4fc transformation) {
      return INSTANCE;
    }

    @Override
    public void resolveDependencies(ResolvableModel.@NonNull Resolver resolver) {}
  }
}
