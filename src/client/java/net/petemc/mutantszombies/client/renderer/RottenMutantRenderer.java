package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.petemc.mutantszombies.client.model.RottenMutantModel;
import net.petemc.mutantszombies.client.state.MonsterRenderState;
import net.petemc.mutantszombies.entity.RottenMutantEntity;

public class RottenMutantRenderer extends MonsterRenderer<RottenMutantEntity, MonsterRenderState, RottenMutantModel> {
    public RottenMutantRenderer(EntityRendererProvider.Context context) {
        super(context, new RottenMutantModel(context.bakeLayer(RottenMutantModel.LAYER_LOCATION)), 0.7F, "rottenmutant", "rottenmutant_eyes");
    }

    @Override
    public MonsterRenderState createRenderState() {
        return new MonsterRenderState();
    }
}
