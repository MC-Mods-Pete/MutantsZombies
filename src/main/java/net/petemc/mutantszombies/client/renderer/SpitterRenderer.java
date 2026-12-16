package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.petemc.mutantszombies.client.model.SpitterModel;
import net.petemc.mutantszombies.client.state.SpitterRenderState;
import net.petemc.mutantszombies.entity.SpitterEntity;

public class SpitterRenderer extends MonsterRenderer<SpitterEntity, SpitterRenderState, SpitterModel> {
    public SpitterRenderer(EntityRendererProvider.Context context) {
        super(context, new SpitterModel(context.bakeLayer(SpitterModel.LAYER_LOCATION)), 1.3F, "spitter", "spitter_eyes");
    }

    @Override
    public SpitterRenderState createRenderState() {
        return new SpitterRenderState();
    }

    @Override
    public void extractRenderState(SpitterEntity entity, SpitterRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.spitAge = entity.getSpitAge(state.ageInTicks);
        state.windupAge = entity.getWindupAge(state.ageInTicks);
    }
}
