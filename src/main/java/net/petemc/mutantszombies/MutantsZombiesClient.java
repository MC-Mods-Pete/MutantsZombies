package net.petemc.mutantszombies;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.petemc.mutantszombies.client.BuiltinPacks;
import net.petemc.mutantszombies.client.model.*;
import net.petemc.mutantszombies.client.renderer.*;
import net.petemc.mutantszombies.config.ClientConfig;
import net.petemc.mutantszombies.entity.ModEntities;

public class MutantsZombiesClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientConfig.init();
        BuiltinPacks.register();

        EntityModelLayerRegistry.registerModelLayer(SpitterModel.LAYER_LOCATION, SpitterModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(BlisterZombieModel.LAYER_LOCATION, BlisterZombieModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(CrawlerModel.LAYER_LOCATION, CrawlerModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(ZombieBruteModel.LAYER_LOCATION, ZombieBruteModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(SplitHeadZombieModel.LAYER_LOCATION, SplitHeadZombieModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MutantBruteModel.LAYER_LOCATION, MutantBruteModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(RottenMutantModel.LAYER_LOCATION, RottenMutantModel::createBodyLayer);
        EntityModelLayerRegistry.registerModelLayer(MutantZombieModel.LAYER_LOCATION, MutantZombieModel::createBodyLayer);

        EntityRendererRegistry.register(ModEntities.BLISTER_ZOMBIE, BlisterZombieRenderer::new);
        EntityRendererRegistry.register(ModEntities.CRAWLER, CrawlerRenderer::new);
        EntityRendererRegistry.register(ModEntities.ZOMBIE_BRUTE, ZombieBruteRenderer::new);
        EntityRendererRegistry.register(ModEntities.SPITTER, SpitterRenderer::new);
        EntityRendererRegistry.register(ModEntities.SPITTER_PROJECTILE, ThrownItemRenderer::new);
        EntityRendererRegistry.register(ModEntities.SPLIT_HEAD_ZOMBIE, SplitHeadZombieRenderer::new);
        EntityRendererRegistry.register(ModEntities.MUTANT_BRUTE, MutantBruteRenderer::new);
        EntityRendererRegistry.register(ModEntities.ROTTEN_MUTANT, RottenMutantRenderer::new);
        EntityRendererRegistry.register(ModEntities.MUTANT_ZOMBIE, MutantZombieRenderer::new);
    }
}
