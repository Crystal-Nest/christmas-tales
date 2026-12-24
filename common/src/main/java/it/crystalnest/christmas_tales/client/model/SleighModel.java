package it.crystalnest.christmas_tales.client.model;

import it.crystalnest.christmas_tales.Constants;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.Identifier;

/**
 * Sleigh geometry.
 */
public final class SleighModel {

  /**
   * Layer for the sleigh body and runners.
   */
  public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath(Constants.MOD_ID, "sleigh"), "main");

  private SleighModel() {}

  /**
   * Builds the body and runners with the UV coordinates, dimensions and pivots from Blockbench.
   *
   * @return geometry mapped to the 256 by 256 sleigh texture.
   */
  public static LayerDefinition createBodyLayer() {
    MeshDefinition mesh = new MeshDefinition();
    PartDefinition sleigh = mesh.getRoot().addOrReplaceChild(
      "sleigh",
      CubeListBuilder.create()
        .texOffs(0, 140).addBox(-11.2F, -3.0F, 4.1F, 22.3F, 1.0F, 20.4F)
        .texOffs(0, 161).addBox(-12.2F, -8.3F, 27.8F, 24.3F, 1.0F, 9.7F)
        .texOffs(96, 41).addBox(10.7F, -12.0F, -0.7F, 1.0F, 2.0F, 39.3F)
        .texOffs(96, 82).addBox(10.7F, -10.0F, 0.3F, 1.0F, 1.8F, 37.3F)
        .texOffs(84, 160).addBox(10.7F, -8.4F, 1.2F, 1.0F, 2.0F, 26.2F)
        .texOffs(164, 121).addBox(10.7F, -6.4F, 2.2F, 1.0F, 2.0F, 24.2F)
        .texOffs(172, 82).addBox(10.7F, -4.4F, 3.3F, 1.0F, 2.0F, 22.0F)
        .texOffs(176, 0).addBox(-11.7F, -4.4F, 3.3F, 1.0F, 2.0F, 22.0F)
        .texOffs(0, 0).addBox(10.7F, -2.4F, -3.7F, 1.0F, 1.0F, 47.0F)
        .texOffs(0, 48).addBox(-11.7F, -2.4F, -3.7F, 1.0F, 1.0F, 47.0F)
        .texOffs(0, 172).addBox(-11.7F, -6.4F, 2.2F, 1.0F, 2.0F, 24.2F)
        .texOffs(138, 160).addBox(-11.7F, -8.4F, 1.2F, 1.0F, 2.0F, 26.2F)
        .texOffs(88, 121).addBox(-11.7F, -10.0F, 0.3F, 1.0F, 1.8F, 37.3F)
        .texOffs(96, 0).addBox(-11.7F, -12.0F, -0.7F, 1.0F, 2.0F, 39.4F)
        .texOffs(176, 47).addBox(10.7F, -14.0F, 26.3F, 1.0F, 2.0F, 13.4F)
        .texOffs(176, 32).addBox(-11.7F, -14.0F, 26.3F, 1.0F, 2.0F, 13.5F)
        .texOffs(176, 62).addBox(10.7F, -16.0F, 27.4F, 1.0F, 2.0F, 13.4F)
        .texOffs(50, 172).addBox(-11.7F, -16.0F, 27.4F, 1.0F, 2.0F, 13.5F),
      PartPose.ZERO
    );
    sleigh.addOrReplaceChild("rear_panel", CubeListBuilder.create().texOffs(164, 147).addBox(-12.2F, 2.0F, 15.0F, 24.2F, 11.0F, 1.2F), PartPose.offsetAndRotation(0.0F, -26.0F, 29.0F, -0.48F, 0.0F, 0.0F));
    sleigh.addOrReplaceChild("backrest", CubeListBuilder.create().texOffs(176, 24).addBox(-12.0F, 6.1F, 15.0F, 24.0F, 6.9F, 1.0F), PartPose.offsetAndRotation(0.0F, -21.0F, 17.0F, -0.48F, 0.0F, 0.0F));
    sleigh.addOrReplaceChild("front_panel", CubeListBuilder.create().texOffs(172, 106).addBox(-12.0F, -13.0F, 15.0F, 24.0F, 11.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 6.6F, -9.0F, 0.48F, 0.0F, 0.0F));
    sleigh.addOrReplaceChild(
      "runner_bases",
      CubeListBuilder.create()
        .texOffs(88, 99).addBox(4.0F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F)
        .texOffs(88, 96).addBox(26.4F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
      PartPose.offsetAndRotation(-15.7F, -1.9F, -3.4F, -0.4363F, 0.0F, 0.0F)
    );
    sleigh.addOrReplaceChild(
      "runner_tips",
      CubeListBuilder.create()
        .texOffs(88, 111).addBox(4.0F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F)
        .texOffs(88, 105).addBox(26.4F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
      PartPose.offsetAndRotation(-15.7F, -4.0F, -5.3F, -1.9199F, 0.0F, 0.0F)
    );
    sleigh.addOrReplaceChild(
      "runner_curves",
      CubeListBuilder.create()
        .texOffs(88, 108).addBox(4.0F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F)
        .texOffs(88, 102).addBox(26.4F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F),
      PartPose.offsetAndRotation(-15.7F, -2.4F, -4.9F, -1.3526F, 0.0F, 0.0F)
    );
    sleigh.addOrReplaceChild("crossbar", CubeListBuilder.create().texOffs(0, 96).addBox(-4.0F, -12.0F, -3.0F, 1.0F, 1.0F, 43.0F), PartPose.offsetAndRotation(-18.0F, 0.0F, -5.7F, 0.0F, 1.5708F, 0.0F));
    return LayerDefinition.create(mesh, 256, 256);
  }
}
