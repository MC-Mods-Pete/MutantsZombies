package net.petemc.mutantszombies;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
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

        ModelLayerRegistry.registerModelLayer(SpitterModel.LAYER_LOCATION, SpitterModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(BlisterZombieModel.LAYER_LOCATION, BlisterZombieModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(CrawlerModel.LAYER_LOCATION, CrawlerModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(ZombieBruteModel.LAYER_LOCATION, ZombieBruteModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(SplitHeadZombieModel.LAYER_LOCATION, SplitHeadZombieModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(MutantBruteModel.LAYER_LOCATION, MutantBruteModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(RottenMutantModel.LAYER_LOCATION, RottenMutantModel::createBodyLayer);
        ModelLayerRegistry.registerModelLayer(MutantZombieModel.LAYER_LOCATION, MutantZombieModel::createBodyLayer);

        registerRenderer(ModEntities.BLISTER_ZOMBIE, BlisterZombieRenderer::new);
        registerRenderer(ModEntities.CRAWLER, CrawlerRenderer::new);
        registerRenderer(ModEntities.ZOMBIE_BRUTE, ZombieBruteRenderer::new);
        registerRenderer(ModEntities.SPITTER, SpitterRenderer::new);
        registerRenderer(ModEntities.SPITTER_PROJECTILE, ThrownItemRenderer::new);
        registerRenderer(ModEntities.SPLIT_HEAD_ZOMBIE, SplitHeadZombieRenderer::new);
        registerRenderer(ModEntities.MUTANT_BRUTE, MutantBruteRenderer::new);
        registerRenderer(ModEntities.ROTTEN_MUTANT, RottenMutantRenderer::new);
        registerRenderer(ModEntities.MUTANT_ZOMBIE, MutantZombieRenderer::new);
    }

    /** Since Minecraft 26.4 entity renderers live in a registry (Fabric keeps it open until the client mods are initialized). */
    private static <T extends Entity> void registerRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type), provider);
    }
}
