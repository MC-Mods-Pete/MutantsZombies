package net.petemc.mutantszombies;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import net.petemc.mutantszombies.config.Config;
import net.petemc.mutantszombies.entity.*;
import net.petemc.mutantszombies.item.ModItems;
import net.petemc.mutantszombies.sound.ModSounds;
import net.petemc.mutantszombies.world.ModBiomeModifiers;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/mods.toml file
@Mod(MutantsZombies.MOD_ID)
public class MutantsZombies
{
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "mutantszombies";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();

    public MutantsZombies(IEventBus modEventBus, ModContainer modContainer) {

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ModEntities::initModEntities);

        ModItems.register(modEventBus);
        ModEntities.register(modEventBus);
        ModSounds.register(modEventBus);
        ModBiomeModifiers.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(VillagerFear::onEntityJoinLevel);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);
        modContainer.registerConfig(ModConfig.Type.SYNCED, Config.SPEC_SERVER);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event)
    {
        if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
            event.accept(ModItems.BLISTER_ZOMBIE_SPAWN_EGG);
            event.accept(ModItems.CRAWLER_SPAWN_EGG);
            event.accept(ModItems.ZOMBIE_BRUTE_SPAWN_EGG);
            event.accept(ModItems.SPITTER_SPAWN_EGG);
            event.accept(ModItems.SPLIT_HEAD_ZOMBIE_SPAWN_EGG);
            event.accept(ModItems.MUTANT_BRUTE_SPAWN_EGG);
            event.accept(ModItems.ROTTEN_MUTANT_SPAWN_EGG);
            event.accept(ModItems.MUTANT_ZOMBIE_SPAWN_EGG);
        }
    }
}
