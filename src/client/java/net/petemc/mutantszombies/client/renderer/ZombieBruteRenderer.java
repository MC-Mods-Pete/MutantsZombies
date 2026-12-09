package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.petemc.mutantszombies.client.model.ZombieBruteModel;
import net.petemc.mutantszombies.client.state.MonsterRenderState;
import net.petemc.mutantszombies.entity.ZombieBruteEntity;

public class ZombieBruteRenderer extends MonsterRenderer<ZombieBruteEntity, MonsterRenderState, ZombieBruteModel> {
    public ZombieBruteRenderer(EntityRendererProvider.Context context) {
        super(context, new ZombieBruteModel(context.bakeLayer(ZombieBruteModel.LAYER_LOCATION)), 1.3F, "zombiebrute", "zombiebrute_eyes");
    }

    @Override
    public MonsterRenderState createRenderState() {
        return new MonsterRenderState();
    }
}
