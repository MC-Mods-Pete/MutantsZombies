package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.petemc.mutantszombies.client.model.CrawlerModel;
import net.petemc.mutantszombies.client.state.CrawlerRenderState;
import net.petemc.mutantszombies.entity.CrawlerEntity;

public class CrawlerRenderer extends MonsterRenderer<CrawlerEntity, CrawlerRenderState, CrawlerModel> {

    public CrawlerRenderer(EntityRendererProvider.Context context) {
        super(context, new CrawlerModel(context.bakeLayer(CrawlerModel.LAYER_LOCATION)), 0.5F, "crawler", "crawler_eyes");
    }

    @Override
    public CrawlerRenderState createRenderState() {
        return new CrawlerRenderState();
    }

    @Override
    public void extractRenderState(CrawlerEntity entity, CrawlerRenderState state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        float age = state.ageInTicks;
        state.crouchAge = entity.getCrouchAge(age);
        state.crouchEndAge = entity.getCrouchEndAge(age);
        state.leapAge = entity.getLeapAge(age);
        state.landAge = entity.getLandAge(age);
        state.attackAge = entity.getAttackAge(age);
        state.clawSide = entity.getClawSide();
    }
}
