package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.petemc.mutantszombies.client.model.SplitHeadZombieModel;
import net.petemc.mutantszombies.client.state.MonsterRenderState;
import net.petemc.mutantszombies.entity.SplitHeadZombieEntity;

public class SplitHeadZombieRenderer extends MonsterRenderer<SplitHeadZombieEntity, MonsterRenderState, SplitHeadZombieModel> {
    public SplitHeadZombieRenderer(EntityRendererProvider.Context context) {
        super(context, new SplitHeadZombieModel(context.bakeLayer(SplitHeadZombieModel.LAYER_LOCATION)), 1.3F, "splitheadzombie", "splitheadzombie_eyes");
    }

    @Override
    public MonsterRenderState createRenderState() {
        return new MonsterRenderState();
    }
}
