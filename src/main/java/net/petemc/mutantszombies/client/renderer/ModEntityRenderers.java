package net.petemc.mutantszombies.client.renderer;

import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.registries.DeferredClientRegister;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.entity.ModEntities;

/** Since Minecraft 26.4 entity renderers live in a client registry, NeoForge fills it through a deferred register. */
public class ModEntityRenderers {
    private static final DeferredClientRegister.EntityRenderers RENDERERS =
            new DeferredClientRegister.EntityRenderers(MutantsZombies.MOD_ID);

    static {
        RENDERERS.registerRenderer(ModEntities.BLISTER_ZOMBIE, BlisterZombieRenderer::new);
        RENDERERS.registerRenderer(ModEntities.CRAWLER, CrawlerRenderer::new);
        RENDERERS.registerRenderer(ModEntities.ZOMBIE_BRUTE, ZombieBruteRenderer::new);
        RENDERERS.registerRenderer(ModEntities.SPITTER, SpitterRenderer::new);
        RENDERERS.registerRenderer(ModEntities.SPITTER_PROJECTILE, ThrownItemRenderer::new);
        RENDERERS.registerRenderer(ModEntities.SPLIT_HEAD_ZOMBIE, SplitHeadZombieRenderer::new);
        RENDERERS.registerRenderer(ModEntities.MUTANT_BRUTE, MutantBruteRenderer::new);
        RENDERERS.registerRenderer(ModEntities.ROTTEN_MUTANT, RottenMutantRenderer::new);
        RENDERERS.registerRenderer(ModEntities.MUTANT_ZOMBIE, MutantZombieRenderer::new);
    }

    public static void register(IEventBus modEventBus) {
        RENDERERS.register(modEventBus);
    }
}
