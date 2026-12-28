package com.astolforide;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class AstolfoFeatureRenderer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier TEXTURE = Identifier.of(AstolfoRideClient.MOD_ID, "textures/entity/astolfo.png");
    private final AstolfoShoulderModel model;

    public AstolfoFeatureRenderer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
        this.model = new AstolfoShoulderModel(AstolfoShoulderModel.getTexturedModelData().createModel());
    }

    @Override
    public void render(
            MatrixStack matrices,
            OrderedRenderCommandQueue queue,
            int light,
            PlayerEntityRenderState state,
            float headYawDegrees,
            float headPitchDegrees
    ) {
        if (!AstolfoRideClient.enabled || state.invisible) {
            return;
        }

        matrices.push();
        // Attach to player's body pivot so Astolfo follows sneaking, swimming, and sprinting
        this.getContextModel().body.applyTransform(matrices);

        // 4x internal model units scaled by 0.25 -> crisp high-res UV detail & sculpted proportions
        matrices.scale(0.25F, 0.25F, 0.25F);

        // Use real walk-cycle state fields (NOT headYawDegrees / headPitchDegrees!)
        this.model.updateAnimation(
                state.limbSwingAnimationProgress,
                state.limbSwingAmplitude,
                state.age
        );

        queue.submitModelPart(
                this.model.getRoot(),
                matrices,
                RenderLayers.entityCutoutNoCull(TEXTURE),
                light,
                OverlayTexture.DEFAULT_UV,
                null
        );
        matrices.pop();
    }
}
