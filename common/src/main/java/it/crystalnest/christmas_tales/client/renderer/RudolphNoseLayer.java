package it.crystalnest.christmas_tales.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import it.crystalnest.christmas_tales.client.animation.ReindeerIdle;
import it.crystalnest.christmas_tales.client.model.ReindeerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import org.jspecify.annotations.NonNull;

/**
 * Full-bright layer for Rudolph's nose.
 */
public final class RudolphNoseLayer extends RenderLayer<ReindeerRenderState, ReindeerModel> {

  /**
   * Independent animated model with all non-nose cubes excluded from drawing.
   */
  private final ReindeerModel noseModel;

  /**
   * @param renderer parent entity renderer.
   * @param context renderer context used to bake the emissive model.
   */
  public RudolphNoseLayer(ReindeerRenderer renderer, EntityRendererProvider.Context context) {
    super(renderer);
    noseModel = new ReindeerModel(context.bakeLayer(ReindeerModel.ADULT_LAYER), ReindeerIdle.REINDEER);
    noseModel.showOnlyNose();
  }

  @Override
  public void submit(@NonNull PoseStack poseStack, @NonNull SubmitNodeCollector collector, int light, ReindeerRenderState state, float yaw, float pitch) {
    if (state.rudolph && !state.isInvisible) {
      collector.order(1).submitModel(noseModel, state, poseStack, RenderTypes.eyes(ReindeerRenderer.TEXTURE), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
    }
  }
}
