package it.crystalnest.christmas_tales.client.renderer;

import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.client.model.SantaClausModel;
import it.crystalnest.christmas_tales.entity.SantaClaus;
import it.crystalnest.christmas_tales.entity.Sleigh;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.jspecify.annotations.NonNull;

/**
 * Santa Claus renderer.
 */
public final class SantaClausRenderer extends MobRenderer<SantaClaus, SantaClausRenderState, SantaClausModel> {

  /**
   * Shared texture for all three poses.
   */
  private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/santa_claus.png");

  /**
   * @param context renderer context used to bake Santa Claus's model layer.
   */
  public SantaClausRenderer(EntityRendererProvider.Context context) {
    super(context, new SantaClausModel(context.bakeLayer(SantaClausModel.LAYER_LOCATION)), 0.5F);
  }

  @Override
  public @NonNull SantaClausRenderState createRenderState() {
    return new SantaClausRenderState();
  }

  @Override
  public @NonNull Identifier getTextureLocation(@NonNull SantaClausRenderState state) {
    return TEXTURE;
  }

  @Override
  public void extractRenderState(@NonNull SantaClaus entity, @NonNull SantaClausRenderState state, float partialTick) {
    super.extractRenderState(entity, state, partialTick);
    state.gestureSeed = entity.getUUID().getLeastSignificantBits();
    state.flying = entity.getVehicle() instanceof Sleigh team && team.hasTeam();
    if (state.flying) {
      state.lightCoords = LightCoordsUtil.lightCoordsWithEmission(state.lightCoords, 10);
    }
    state.seated = entity.isPassenger();
    state.walkAnimationState.copyFrom(entity.walkAnimationState);
  }
}
