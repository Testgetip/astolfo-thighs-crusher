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
            float limbAngle,
            float limbDistance
    ) {
        if (!AstolfoRideClient.enabled || state.invisible) {
            return;
        }

        matrices.push();
        // Attach to player's body pivot so Astolfo follows sneaking, swimming, and running
        this.getContextModel().body.applyTransform(matrices);

        this.model.updateBounce(limbAngle, limbDistance, state.age);

        queue.submitModelPart(
                this.model.getRoot(),
                matrices,
                RenderLayers.entityCutout(TEXTURE),
                light,
                OverlayTexture.DEFAULT_UV,
                null
        );
        matrices.pop();
    }
}
