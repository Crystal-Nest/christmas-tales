package it.crystalnest.christmas_tales.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import it.crystalnest.christmas_tales.Constants;
import it.crystalnest.christmas_tales.client.animation.ReindeerIdle;
import it.crystalnest.christmas_tales.client.model.ReindeerModel;
import it.crystalnest.christmas_tales.entity.Reindeer;
import it.crystalnest.christmas_tales.entity.Sleigh;
import net.minecraft.client.model.AdultAndBabyModelPair;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.jspecify.annotations.NonNull;

/**
 * Age-dependent reindeer renderer.
 */
public final class ReindeerRenderer extends MobRenderer<Reindeer, ReindeerRenderState, ReindeerModel> {

  /**
   * Adult texture shared by ordinary reindeer and Rudolph.
   */
  static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/reindeer.png");

  /**
   * Juvenile texture with separate UVs.
   */
  private static final Identifier FAWN = Identifier.fromNamespaceAndPath(Constants.MOD_ID, "textures/entity/fawn.png");

  /**
   * Adult and juvenile geometry with independent idle cycles.
   */
  private final AdultAndBabyModelPair<ReindeerModel> models;

  /**
   * @param context renderer context used to bake a reindeer's model layer.
   */
  public ReindeerRenderer(EntityRendererProvider.Context context) {
    super(context, new ReindeerModel(context.bakeLayer(ReindeerModel.ADULT_LAYER), ReindeerIdle.REINDEER), 0.5F);
    models = new AdultAndBabyModelPair<>(model, new ReindeerModel(context.bakeLayer(ReindeerModel.FAWN_LAYER), ReindeerIdle.FAWN));
    addLayer(new RudolphNoseLayer(this, context));
  }

  @Override
  public void submit(ReindeerRenderState state, @NonNull PoseStack poseStack, @NonNull SubmitNodeCollector collector, @NonNull CameraRenderState camera) {
    model = models.getModel(state.isBaby);
    super.submit(state, poseStack, collector, camera);
  }

  @Override
  public @NonNull ReindeerRenderState createRenderState() {
    return new ReindeerRenderState();
  }

  @Override
  public @NonNull Identifier getTextureLocation(ReindeerRenderState state) {
    return state.isBaby ? FAWN : TEXTURE;
  }

  @Override
  public void extractRenderState(@NonNull Reindeer entity, @NonNull ReindeerRenderState state, float partialTick) {
    super.extractRenderState(entity, state, partialTick);
    state.rudolph = !state.isBaby && entity.isRudolph();
    state.running = entity.isRunning();
    state.flightMillis = !state.isBaby && entity.getVehicle() instanceof Sleigh team ? team.flightMillis(entity, partialTick) : -1;
    state.harnessed = state.flightMillis >= 0;
    state.restMillis = state.harnessed ? -1 : entity.idleMillis(state.ageInTicks);
    if (state.harnessed) {
      state.lightCoords = LightCoordsUtil.lightCoordsWithEmission(state.lightCoords, 10);
    }
  }
}
