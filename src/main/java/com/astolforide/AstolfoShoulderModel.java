package com.astolforide;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

/**
 * High-resolution 4x-scale model (drawn with matrices.scale(0.25F))
 * Logical UV atlas: 512x256 (rendered PNG: 2048x1024).
 * Adult rider proportions (~6.4 heads tall), seated cleanly on shoulders
 * with thighs wrapping outside the player's cheeks/neck and boots resting
 * cleanly down the front of the chest.
 */
public class AstolfoShoulderModel {
    private final ModelPart root;
    private final ModelPart rightShin;
    private final ModelPart leftShin;
    private final ModelPart ponytail;
    private final ModelPart braid;

    public AstolfoShoulderModel(ModelPart root) {
        this.root = root;
        this.rightShin = root.getChild("right_thigh_upper")
                .getChild("right_thigh_lower")
                .getChild("right_shin");
        this.leftShin = root.getChild("left_thigh_upper")
                .getChild("left_thigh_lower")
                .getChild("left_shin");
        ModelPart head = root.getChild("head");
        this.ponytail = head.getChild("ponytail");
        this.braid = head.getChild("braid_l");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Pelvis / hips behind the player's neck (z = +21.6 = +5.4 MC units)
        root.addChild("pelvis",
                ModelPartBuilder.create()
                        .uv(162, 56)
                        .cuboid(-14.0F, -12.0F, -9.0F, 28.0F, 12.0F, 18.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -7.2F, 21.6F)
        );

        // Two-tier flared pleated skirt with lace trim
        root.addChild("skirt_upper",
                ModelPartBuilder.create()
                        .uv(0, 112)
                        .cuboid(-17.0F, -5.0F, -12.0F, 34.0F, 10.0F, 24.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -5.5F, 21.6F)
        );
        root.addChild("skirt_lower",
                ModelPartBuilder.create()
                        .uv(118, 112)
                        .cuboid(-20.0F, 0.0F, -14.0F, 40.0F, 10.0F, 28.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -1.5F, 21.6F)
        );

        // Slender waist (lower torso)
        root.addChild("torso_waist",
                ModelPartBuilder.create()
                        .uv(88, 56)
                        .cuboid(-10.5F, -20.0F, -7.5F, 21.0F, 20.0F, 15.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -7.2F, 21.6F)
        );

        // Upper torso / rider tunic
        ModelPartData upperTorso = root.addChild("torso_upper",
                ModelPartBuilder.create()
                        .uv(0, 56)
                        .cuboid(-13.0F, -24.0F, -8.5F, 26.0F, 24.0F, 17.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -27.2F, 21.6F)
        );

        // Front ribbon tie / jabot detail
        upperTorso.addChild("front_tie",
                ModelPartBuilder.create()
                        .uv(162, 88)
                        .cuboid(-4.0F, 0.0F, -2.0F, 8.0F, 18.0F, 4.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -22.0F, -9.2F)
        );

        // Stylish short shoulder capelet
        root.addChild("capelet",
                ModelPartBuilder.create()
                        .uv(0, 152)
                        .cuboid(-15.5F, 0.0F, -10.0F, 31.0F, 10.0F, 20.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -50.8F, 21.6F)
        );

        // Flowing back sash / coat-tail trailing gracefully down the back
        root.addChild("back_tail",
                ModelPartBuilder.create()
                        .uv(0, 184)
                        .cuboid(-12.0F, 0.0F, -2.0F, 24.0F, 44.0F, 4.0F, Dilation.NONE),
                ModelTransform.of(0.0F, -14.0F, 28.8F, 0.22F, 0.0F, 0.0F)
        );

        // Slender neck separating head from torso (removes chunky kid look)
        root.addChild("neck",
                ModelPartBuilder.create()
                        .uv(212, 0)
                        .cuboid(-4.5F, -10.0F, -4.5F, 9.0F, 10.0F, 9.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -51.2F, 21.6F)
        );

        // Refined proportional head peeking proudly above player's head
        ModelPartData head = root.addChild("head",
                ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-13.0F, -28.0F, -12.0F, 26.0F, 28.0F, 24.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -61.2F, 21.6F)
        );

        // Layered hair crown volume
        head.addChild("hair_top",
                ModelPartBuilder.create()
                        .uv(102, 0)
                        .cuboid(-14.0F, -30.0F, -13.0F, 28.0F, 10.0F, 26.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 0.0F, 0.0F)
        );

        // Feathered alpha-cutout bangs floating slightly forward over the forehead
        head.addChild("bangs",
                ModelPartBuilder.create()
                        .uv(188, 88)
                        .cuboid(-13.5F, 0.0F, -1.5F, 27.0F, 11.0F, 3.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -28.5F, -12.8F)
        );

        // Full back hair curtain cascading behind the neck
        head.addChild("hair_back",
                ModelPartBuilder.create()
                        .uv(104, 152)
                        .cuboid(-13.5F, 0.0F, -4.0F, 27.0F, 48.0F, 8.0F, Dilation.NONE),
                ModelTransform.of(0.0F, -26.0F, 12.5F, 0.08F, 0.0F, 0.0F)
        );

        // Cheek-framing side hair locks
        head.addChild("side_lock_r",
                ModelPartBuilder.create()
                        .uv(58, 184)
                        .cuboid(-3.0F, 0.0F, -3.5F, 6.0F, 34.0F, 7.0F, Dilation.NONE),
                ModelTransform.of(-12.6F, -24.0F, -9.2F, -0.04F, 0.0F, 0.06F)
        );
        head.addChild("side_lock_l",
                ModelPartBuilder.create()
                        .uv(58, 184)
                        .mirrored()
                        .cuboid(-3.0F, 0.0F, -3.5F, 6.0F, 34.0F, 7.0F, Dilation.NONE),
                ModelTransform.of(12.6F, -24.0F, -9.2F, -0.04F, 0.0F, -0.06F)
        );

        // Iconic white-and-black ribbon bow on top of the head
        head.addChild("bow_left",
                ModelPartBuilder.create()
                        .uv(212, 21)
                        .cuboid(0.0F, -4.5F, -3.0F, 14.0F, 9.0F, 6.0F, Dilation.NONE),
                ModelTransform.of(2.0F, -31.5F, 4.0F, 0.0F, -0.18F, -0.22F)
        );
        head.addChild("bow_right",
                ModelPartBuilder.create()
                        .uv(212, 21)
                        .mirrored()
                        .cuboid(-14.0F, -4.5F, -3.0F, 14.0F, 9.0F, 6.0F, Dilation.NONE),
                ModelTransform.of(-2.0F, -31.5F, 4.0F, 0.0F, 0.18F, 0.22F)
        );
        head.addChild("bow_knot",
                ModelPartBuilder.create()
                        .uv(212, 38)
                        .cuboid(-3.0F, -3.5F, -3.0F, 6.0F, 7.0F, 6.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -31.5F, 4.0F)
        );

        // Cute hair ahoge tuft
        head.addChild("ahoge",
                ModelPartBuilder.create()
                        .uv(238, 38)
                        .cuboid(-2.0F, -11.0F, -2.0F, 4.0F, 11.0F, 4.0F, Dilation.NONE),
                ModelTransform.of(0.0F, -29.5F, -4.0F, -0.32F, 0.0F, 0.24F)
        );

        // Long signature side braid
        head.addChild("braid_l",
                ModelPartBuilder.create()
                        .uv(390, 42)
                        .cuboid(-3.5F, 0.0F, -3.5F, 7.0F, 52.0F, 7.0F, Dilation.NONE),
                ModelTransform.of(13.5F, -22.0F, 4.0F, -0.12F, 0.0F, -0.10F)
        );

        // Flowing long ponytail
        head.addChild("ponytail",
                ModelPartBuilder.create()
                        .uv(176, 152)
                        .cuboid(-9.0F, 0.0F, -5.0F, 18.0F, 56.0F, 10.0F, Dilation.NONE),
                ModelTransform.of(0.0F, -22.0F, 14.5F, 0.24F, 0.0F, 0.0F)
        );

        // Graceful arms reaching forward to rest on player's head/shoulders
        ModelPartData rightUpperArm = root.addChild("right_upper_arm",
                ModelPartBuilder.create()
                        .uv(322, 42)
                        .cuboid(-4.0F, 0.0F, -4.0F, 8.0F, 23.0F, 8.0F, Dilation.NONE),
                ModelTransform.of(-17.0F, -48.0F, 20.8F, -0.85F, -0.14F, 0.14F)
        );
        rightUpperArm.addChild("right_forearm",
                ModelPartBuilder.create()
                        .uv(358, 42)
                        .cuboid(-3.5F, 0.0F, -3.5F, 7.0F, 21.0F, 7.0F, Dilation.NONE),
                ModelTransform.of(0.0F, 22.0F, 0.0F, -0.60F, 0.10F, -0.06F)
        );

        ModelPartData leftUpperArm = root.addChild("left_upper_arm",
                ModelPartBuilder.create()
                        .uv(322, 42)
                        .mirrored()
                        .cuboid(-4.0F, 0.0F, -4.0F, 8.0F, 23.0F, 8.0F, Dilation.NONE),
                ModelTransform.of(17.0F, -48.0F, 20.8F, -0.85F, 0.14F, -0.14F)
        );
        leftUpperArm.addChild("left_forearm",
                ModelPartBuilder.create()
                        .uv(358, 42)
                        .mirrored()
                        .cuboid(-3.5F, 0.0F, -3.5F, 7.0F, 21.0F, 7.0F, Dilation.NONE),
                ModelTransform.of(0.0F, 22.0F, 0.0F, -0.60F, -0.10F, 0.06F)
        );

        // Right leg: inner face sits at X = -23 + 7 = -16 (-4.0 MC units) -> hugs neck cleanly without clipping
        ModelPartData rightThighUpper = root.addChild("right_thigh_upper",
                ModelPartBuilder.create()
                        .uv(260, 0)
                        .cuboid(-7.0F, 0.0F, -7.0F, 14.0F, 23.0F, 14.0F, Dilation.NONE),
                ModelTransform.of(-23.0F, -6.4F, 21.6F, -1.55F, 0.0F, 0.0F)
        );
        ModelPartData rightThighLower = rightThighUpper.addChild("right_thigh_lower",
                ModelPartBuilder.create()
                        .uv(320, 0)
                        .cuboid(-6.5F, 0.0F, -6.5F, 13.0F, 21.0F, 13.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 21.0F, 0.0F)
        );
        ModelPartData rightShin = rightThighLower.addChild("right_shin",
                ModelPartBuilder.create()
                        .uv(376, 0)
                        .cuboid(-5.5F, 0.0F, -5.5F, 11.0F, 26.0F, 11.0F, Dilation.NONE),
                ModelTransform.of(0.0F, 19.0F, 0.0F, 1.48F, 0.0F, 0.08F)
        );
        ModelPartData rightBoot = rightShin.addChild("right_boot",
                ModelPartBuilder.create()
                        .uv(424, 0)
                        .cuboid(-6.0F, 0.0F, -6.0F, 12.0F, 18.0F, 12.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 25.0F, 0.0F)
        );
        rightBoot.addChild("right_boot_toe",
                ModelPartBuilder.create()
                        .uv(260, 42)
                        .cuboid(-6.0F, 0.0F, -12.0F, 12.0F, 6.0F, 17.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 12.0F, -5.0F)
        );

        // Left leg: mirrored cleanly on X = +23 (+5.75 MC units)
        ModelPartData leftThighUpper = root.addChild("left_thigh_upper",
                ModelPartBuilder.create()
                        .uv(260, 0)
                        .mirrored()
                        .cuboid(-7.0F, 0.0F, -7.0F, 14.0F, 23.0F, 14.0F, Dilation.NONE),
                ModelTransform.of(23.0F, -6.4F, 21.6F, -1.55F, 0.0F, 0.0F)
        );
        ModelPartData leftThighLower = leftThighUpper.addChild("left_thigh_lower",
                ModelPartBuilder.create()
                        .uv(320, 0)
                        .mirrored()
                        .cuboid(-6.5F, 0.0F, -6.5F, 13.0F, 21.0F, 13.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 21.0F, 0.0F)
        );
        ModelPartData leftShin = leftThighLower.addChild("left_shin",
                ModelPartBuilder.create()
                        .uv(376, 0)
                        .mirrored()
                        .cuboid(-5.5F, 0.0F, -5.5F, 11.0F, 26.0F, 11.0F, Dilation.NONE),
                ModelTransform.of(0.0F, 19.0F, 0.0F, 1.48F, 0.0F, -0.08F)
        );
        ModelPartData leftBoot = leftShin.addChild("left_boot",
                ModelPartBuilder.create()
                        .uv(424, 0)
                        .mirrored()
                        .cuboid(-6.0F, 0.0F, -6.0F, 12.0F, 18.0F, 12.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 25.0F, 0.0F)
        );
        leftBoot.addChild("left_boot_toe",
                ModelPartBuilder.create()
                        .uv(260, 42)
                        .mirrored()
                        .cuboid(-6.0F, 0.0F, -12.0F, 12.0F, 6.0F, 17.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 12.0F, -5.0F)
        );

        return TexturedModelData.of(modelData, 512, 256);
    }

    public void updateAnimation(float limbSwingProgress, float limbSwingAmplitude, float ageInTicks) {
        // Clamp amplitude & final sway so legs can NEVER spin crazily
        float amp = Math.max(0.0F, Math.min(1.0F, limbSwingAmplitude));
        float walkSwing = (float) Math.sin(limbSwingProgress * 0.6662F) * 0.14F * amp;
        walkSwing = Math.max(-0.18F, Math.min(0.18F, walkSwing));

        float idleBreath = (float) Math.sin(ageInTicks * 0.07F) * 0.03F;

        this.rightShin.pitch = 1.48F + walkSwing + idleBreath;
        this.leftShin.pitch = 1.48F - walkSwing - idleBreath;
        this.ponytail.pitch = 0.24F + Math.abs(walkSwing) * 0.55F + idleBreath * 0.8F;
        this.braid.roll = -0.10F + idleBreath * 0.6F;
    }

    public ModelPart getRoot() {
        return this.root;
    }
}
