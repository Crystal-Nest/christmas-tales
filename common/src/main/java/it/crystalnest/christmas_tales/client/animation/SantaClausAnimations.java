package it.crystalnest.christmas_tales.client.animation;

import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.geom.PartNames;

/**
 * Walking, seated and rein gesture keyframes for Santa Claus.
 */
public final class SantaClausAnimations {

  /**
   * Santa bone name.
   */
  private static final String SANTA = "santa";

  /**
   * Group bone name.
   */
  private static final String GROUP = "group";

  /**
   * Walking cycle.
   */
  public static final AnimationDefinition WALK = AnimationDefinition.Builder.withLength(1.95833F).looping()
    .addAnimation(
      SANTA,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(2.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(2.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.degreeVec(0.21F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      SANTA,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, -0.5F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, -1.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.posVec(0.0F, -0.92F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      GROUP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      GROUP,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(-4.9885F, -0.5409F, -2.4408F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(-4.9885F, 0.5409F, 2.4408F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.degreeVec(-4.57F, -0.5F, -2.24F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(-32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.degreeVec(30.21F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(-32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.degreeVec(-29.79F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(-32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.degreeVec(-29.79F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(30.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.5F, KeyframeAnimations.degreeVec(-1.25F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.0F, KeyframeAnimations.degreeVec(-32.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.5F, KeyframeAnimations.degreeVec(-1.25F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.95833F, KeyframeAnimations.degreeVec(27.4F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .build();

  /**
   * Seated rest cycle.
   */
  public static final AnimationDefinition SEATED = AnimationDefinition.Builder.withLength(4.0F).looping()
    .addAnimation(
      SANTA,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      SANTA,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      GROUP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.0F, KeyframeAnimations.degreeVec(-2.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.625F, KeyframeAnimations.degreeVec(-1.7188F, -7.5F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      GROUP,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0607F, 12.4879F, 0.554F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.625F, KeyframeAnimations.degreeVec(0.0146F, -11.4055F, -0.2245F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(3.375F, KeyframeAnimations.degreeVec(-10.0153F, -5.0797F, 1.3929F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.0F, KeyframeAnimations.degreeVec(5.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.0F, KeyframeAnimations.degreeVec(2.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(4.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .build();

  /**
   * Single rein gesture.
   */
  public static final AnimationDefinition FLICK = AnimationDefinition.Builder.withLength(2.41667F)
    .addAnimation(
      SANTA,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.16667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      SANTA,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.16667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "body",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      GROUP,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.41667F, KeyframeAnimations.degreeVec(-10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.16667F, KeyframeAnimations.degreeVec(-1.7188F, -7.5F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.41667F, KeyframeAnimations.degreeVec(19.0768F, -3.9932F, -1.4561F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      GROUP,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.41667F, KeyframeAnimations.degreeVec(0.0607F, 12.4879F, 0.554F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.16667F, KeyframeAnimations.degreeVec(0.0146F, -11.4055F, -0.2245F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.41667F, KeyframeAnimations.degreeVec(-15.0386F, -6.1506F, 2.6531F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      "head",
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.41667F, KeyframeAnimations.degreeVec(-84.9693F, 36.835F, 7.5897F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.16667F, KeyframeAnimations.degreeVec(-137.9955F, 53.8659F, -30.8689F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.41667F, KeyframeAnimations.degreeVec(-36.6249F, 11.5512F, 11.6834F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.58333F, KeyframeAnimations.degreeVec(-58.2909F, 13.2963F, 5.8369F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.RIGHT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(0.41667F, KeyframeAnimations.degreeVec(2.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(1.16667F, KeyframeAnimations.degreeVec(1.56F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_ARM,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.ROTATION,
        new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .addAnimation(
      PartNames.LEFT_LEG,
      new AnimationChannel(
        AnimationChannel.Targets.POSITION,
        new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
        new Keyframe(2.41667F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)
      )
    )
    .build();

  private SantaClausAnimations() {}
}
