package net.petemc.mutantszombies.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

/**
 * Renders a second, mostly transparent texture (e.g. the eyes) at full brightness on top of the mob,
 * so it glows in the dark without OptiFine or Entity Texture Features.
 */
public class EmissiveLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private final RenderType renderType;

    public EmissiveLayer(RenderLayerParent<S, M> parent, Identifier texture) {
        super(parent);
        this.renderType = RenderTypes.entityTranslucentEmissive(texture);
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, S state, float yRot, float xRot) {
        if (state.isInvisible) {
            return;
        }
        submitNodeCollector.order(1).submitModel(this.getParentModel(), state, poseStack, this.renderType,
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
    }
}
