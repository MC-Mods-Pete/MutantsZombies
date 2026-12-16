package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.petemc.mutantszombies.client.model.MutantBruteModel;
import net.petemc.mutantszombies.client.state.MonsterRenderState;
import net.petemc.mutantszombies.entity.MutantBruteEntity;

public class MutantBruteRenderer extends MonsterRenderer<MutantBruteEntity, MonsterRenderState, MutantBruteModel> {
    public MutantBruteRenderer(EntityRendererProvider.Context context) {
        super(context, new MutantBruteModel(context.bakeLayer(MutantBruteModel.LAYER_LOCATION)), 1.3F, "mutantbrute", "mutantbrute_eyes");
    }

    @Override
    public MonsterRenderState createRenderState() {
        return new MonsterRenderState();
    }
}
