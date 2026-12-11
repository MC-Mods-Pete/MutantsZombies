package net.petemc.mutantszombies;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.petemc.mutantszombies.client.BuiltinPacks;
import net.petemc.mutantszombies.config.ClientConfig;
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

    public MutantsZombies(FMLJavaModLoadingContext context) {
        IEventBus modEventBus = context.getModEventBus();

        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        ModItems.register(modEventBus);
        ModEntities.register(modEventBus);
        ModSounds.register(modEventBus);
        ModBiomeModifiers.register(modEventBus);
        MinecraftForge.EVENT_BUS.addListener(VillagerFear::onEntityJoinLevel);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);
        context.registerConfig(ModConfig.Type.SERVER, Config.SPEC_SERVER);
        context.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event)
    {
        ModEntities.initModEntities();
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

    @Mod.EventBusSubscriber(modid = MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents
    {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event)
        {
            MinecraftForge.EVENT_BUS.addListener(BuiltinPacks::onClientTick);
        }

        @SubscribeEvent
        public static void onAddPackFinders(AddPackFindersEvent event)
        {
            BuiltinPacks.register(event);
        }
    }
}
