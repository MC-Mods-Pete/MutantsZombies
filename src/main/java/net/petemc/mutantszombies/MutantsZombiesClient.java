package net.petemc.mutantszombies;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.petemc.mutantszombies.client.BuiltinPacks;
import net.petemc.mutantszombies.client.renderer.ModEntityRenderers;
import net.petemc.mutantszombies.config.ClientConfig;

// Client-only entry point, not loaded on dedicated servers.
@Mod(value = MutantsZombies.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = MutantsZombies.MOD_ID, value = Dist.CLIENT)
public class MutantsZombiesClient {

    public MutantsZombiesClient(IEventBus modEventBus, ModContainer modContainer) {
        ModEntityRenderers.register(modEventBus);
        // Config button in the mod list (Mods > Mutants and Zombies > Config): NeoForge's generated screen for the
        // server and client configs. The server config can only be edited in singleplayer. The option names come
        // from "mutantszombies.configuration.<key>" in the lang files, the tooltips from the config comments.
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        // client config: remembers that the built-in animation pack was turned on once
        modContainer.registerConfig(ModConfig.Type.CLIENT, ClientConfig.SPEC);
        NeoForge.EVENT_BUS.addListener(BuiltinPacks::onClientTick);
    }

    @SubscribeEvent
    static void onAddPackFinders(AddPackFindersEvent event) {
        BuiltinPacks.register(event);
    }

    @SubscribeEvent
    static void onLoadComplete(FMLLoadCompleteEvent event) {
        BuiltinPacks.onLoadComplete();
    }
}
