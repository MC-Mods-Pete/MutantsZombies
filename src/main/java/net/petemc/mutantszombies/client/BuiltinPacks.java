package net.petemc.mutantszombies.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.config.ClientConfig;

/**
 * Resource pack inside the mod jar (resourcepacks/), listed under Options > Resource Packs:
 * our own mob animations for Entity Model Features. Turned on once at the first start, after that the player decides.
 */
public final class BuiltinPacks {
    private static final String ANIMATIONS = "animations";
    /** Folder of the pack in the mod jar (namespace = mod id, path below the jar root), for AddPackFindersEvent#addPackFinders. */
    private static final Identifier ANIMATIONS_LOCATION = Identifier.fromNamespaceAndPath(MutantsZombies.MOD_ID, "resourcepacks/" + ANIMATIONS);
    /** Pack id as NeoForge 26.1 registers it ("mod/" + location). */
    public static final String ANIMATIONS_ID = "mod/" + ANIMATIONS_LOCATION;

    /** Turned on in this start, options.txt still has to be saved (not possible while mods are loading). */
    private static boolean saveOptions = false;
    /** All mods are loaded (key bindings registered). Not ClientModLoader.isLoading(): removed in NeoForge 26.1.2. */
    private static volatile boolean loadComplete = false;

    private BuiltinPacks() {
    }

    public static void register(AddPackFindersEvent event) {
        event.addPackFinders(ANIMATIONS_LOCATION, PackType.CLIENT_RESOURCES,
                Component.translatable("pack." + MutantsZombies.MOD_ID + "." + ANIMATIONS),
                PackSource.BUILT_IN, false, Pack.Position.TOP);
    }

    /**
     * Called right before the game selects the resource packs from options.txt (Minecraft constructor):
     * adds the pack once, so it is on by default but stays off once the player turned it off.
     */
    public static void turnOnOnce(Options options, PackRepository repository) {
        if (ClientConfig.getAnimationPackTurnedOn() || repository.getPack(ANIMATIONS_ID) == null) {
            return;
        }
        if (!options.resourcePacks.contains(ANIMATIONS_ID)) {
            options.resourcePacks.add(ANIMATIONS_ID);
            MutantsZombies.LOGGER.info("Turned on the built-in resource pack {}", ANIMATIONS_ID);
        }
        saveOptions = true;
    }

    public static void onLoadComplete() {
        loadComplete = true;
    }

    /**
     * Saves options.txt with the pack and remembers that it was turned on, once mod loading is done
     * (saving earlier would drop the key bindings of mods that are not registered yet).
     */
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!saveOptions || !loadComplete) {
            return;
        }
        saveOptions = false;
        Minecraft.getInstance().options.save();
        ClientConfig.setAnimationPackTurnedOn();
    }
}
