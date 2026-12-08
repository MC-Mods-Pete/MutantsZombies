package net.petemc.mutantszombies;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// Client-only entry point, not loaded on dedicated servers.
@Mod(value = MutantsZombies.MOD_ID, dist = Dist.CLIENT)
public class MutantsZombiesClient {

    public MutantsZombiesClient(ModContainer modContainer) {
        // Config button in the mod list (Mods > Mutants and Zombies > Config): NeoForge's generated screen for the
        // server and client configs. The server config can only be edited in singleplayer. The option names come
        // from "mutantszombies.configuration.<key>" in the lang files, the tooltips from the config comments.
        modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
