package com.astolforide;

import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;

public class AstolfoShoulderModel {
    private final ModelPart root;
    private final ModelPart rightShin;
    private final ModelPart leftShin;
    private final ModelPart ponytail;

    public AstolfoShoulderModel(ModelPart root) {
        this.root = root;
        ModelPart rightThigh = root.getChild("right_thigh");
        ModelPart leftThigh = root.getChild("left_thigh");
        this.rightShin = rightThigh.getChild("right_shin");
        this.leftShin = leftThigh.getChild("left_shin");
        this.ponytail = root.getChild("head").getChild("ponytail");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData modelData = new ModelData();
        ModelPartData root = modelData.getRoot();

        // Hip/skirt sits cleanly behind the player's neck (z = +6.2)
        root.addChild("skirt",
                ModelPartBuilder.create()
                        .uv(0, 28)
                        .cuboid(-3.5F, -2.5F, -2.5F, 7.0F, 3.0F, 5.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 0.0F, 6.2F)
        );

        // Torso upright behind the player's head
        root.addChild("torso",
                ModelPartBuilder.create()
                        .uv(0, 16)
                        .cuboid(-3.0F, -9.5F, -2.0F, 6.0F, 7.0F, 4.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 0.0F, 6.2F)
        );

        // Head peeking over the player's shoulders
        ModelPartData head = root.addChild("head",
                ModelPartBuilder.create()
                        .uv(0, 0)
                        .cuboid(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, -9.5F, 6.2F)
        );

        // Hair bow / ribbon on top of the head
        head.addChild("bow",
                ModelPartBuilder.create()
                        .uv(32, 12)
                        .cuboid(-3.0F, -10.0F, -1.0F, 6.0F, 2.0F, 2.0F, Dilation.NONE),
                ModelTransform.origin(0.0F, 0.0F, 0.0F)
        );

        // Ponytail trailing behind
        head.addChild("ponytail",
                ModelPartBuilder.create()
                        .uv(32, 0)
                        .cuboid(-2.0F, 0.0F, -1.0F, 4.0F, 7.0F, 3.0F, Dilation.NONE),
                ModelTransform.of(0.0F, -5.5F, 4.4F, 0.35F, 0.0F, 0.0F)
        );

        // Side hair locks
        head.addChild("right_lock",
                ModelPartBuilder.create()
                        .uv(50, 0)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, Dilation.NONE),
                ModelTransform.origin(-3.6F, -2.5F, -2.8F)
        );
        head.addChild("left_lock",
                ModelPartBuilder.create()
                        .uv(50, 0)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, Dilation.NONE),
                ModelTransform.origin(3.6F, -2.5F, -2.8F)
        );

        // Arms resting gently forward onto the player's shoulders
        root.addChild("right_arm",
                ModelPartBuilder.create()
                        .uv(24, 28)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, Dilation.NONE),
                ModelTransform.of(-3.9F, -8.5F, 5.8F, -1.35F, -0.15F, 0.0F)
        );
        root.addChild("left_arm",
                ModelPartBuilder.create()
                        .uv(24, 28)
                        .cuboid(-1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, Dilation.NONE),
                ModelTransform.of(3.9F, -8.5F, 5.8F, -1.35F, 0.15F, 0.0F)
        );

        // Right thigh wrapping forward around the right side of the neck
        ModelPartData rightThigh = root.addChild("right_thigh",
                ModelPartBuilder.create()
                        .uv(36, 20)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, Dilation.NONE),
                ModelTransform.of(-4.8F, -0.5F, 5.4F, -1.52F, -0.06F, 0.0F)
        );
        rightThigh.addChild("right_shin",
                ModelPartBuilder.create()
                        .uv(36, 32)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, Dilation.NONE),
                ModelTransform.of(0.0F, 7.6F, 0.0F, 1.52F, 0.0F, 0.0F)
        );

        // Left thigh wrapping forward around the left side of the neck
        ModelPartData leftThigh = root.addChild("left_thigh",
                ModelPartBuilder.create()
                        .uv(36, 20)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 8.0F, 3.0F, Dilation.NONE),
                ModelTransform.of(4.8F, -0.5F, 5.4F, -1.52F, 0.06F, 0.0F)
        );
        leftThigh.addChild("left_shin",
                ModelPartBuilder.create()
                        .uv(36, 32)
                        .cuboid(-1.5F, 0.0F, -1.5F, 3.0F, 6.0F, 3.0F, Dilation.NONE),
                ModelTransform.of(0.0F, 7.6F, 0.0F, 1.52F, 0.0F, 0.0F)
        );

        return TexturedModelData.of(modelData, 64, 64);
    }

    public void updateBounce(float limbAngle, float limbDistance, float ageInTicks) {
        // Gentle leg swing & ponytail sway when walking/standing
        float swing = (float) Math.sin(limbAngle * 0.6662F) * 0.14F * limbDistance;
        float idle = (float) Math.sin(ageInTicks * 0.08F) * 0.04F;
        this.rightShin.pitch = 1.52F + swing + idle;
        this.leftShin.pitch = 1.52F - swing - idle;
        this.ponytail.pitch = 0.35F + Math.abs(swing) * 0.6F + idle * 0.8F;
    }

    public ModelPart getRoot() {
        return this.root;
    }
}
