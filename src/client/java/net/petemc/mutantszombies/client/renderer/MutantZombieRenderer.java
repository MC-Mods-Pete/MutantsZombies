package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.petemc.mutantszombies.client.model.MutantZombieModel;
import net.petemc.mutantszombies.client.state.MonsterRenderState;
import net.petemc.mutantszombies.entity.MutantZombieEntity;

public class MutantZombieRenderer extends MonsterRenderer<MutantZombieEntity, MonsterRenderState, MutantZombieModel> {
    public MutantZombieRenderer(EntityRendererProvider.Context context) {
        super(context, new MutantZombieModel(context.bakeLayer(MutantZombieModel.LAYER_LOCATION)), 0.7F, "mutantzombie", "mutantzombie_eyes");
    }

    @Override
    public MonsterRenderState createRenderState() {
        return new MonsterRenderState();
    }
}
