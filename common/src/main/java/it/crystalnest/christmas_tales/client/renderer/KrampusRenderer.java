package it.crystalnest.christmas_tales.client.renderer;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.client.model.KrampusModel;
import it.crystalnest.christmas_tales.entity.Krampus;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

/**
 * Krampus renderer.
 */
public final class KrampusRenderer extends MobRenderer<Krampus, KrampusRenderState, KrampusModel> {

  /**
   * Shared Krampus texture.
   */
  private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/krampus.png");

  /**
   * @param context renderer context used to bake Krampus's model layer.
   */
  public KrampusRenderer(EntityRendererProvider.Context context) {
    super(context, new KrampusModel(context.bakeLayer(KrampusModel.LAYER_LOCATION)), 0.5F);
  }

  @Override
  public @NonNull KrampusRenderState createRenderState() {
    return new KrampusRenderState();
  }

  @Override
  public @NonNull Identifier getTextureLocation(@NonNull KrampusRenderState state) {
    return TEXTURE;
  }

  @Override
  public void extractRenderState(@NonNull Krampus entity, @NonNull KrampusRenderState state, float partialTick) {
    super.extractRenderState(entity, state, partialTick);
    state.meleeAnimationState.copyFrom(entity.meleeAnimationState);
    state.rangedAnimationState.copyFrom(entity.rangedAnimationState);
    state.walkAnimationState.copyFrom(entity.walkAnimationState);
  }
}
