package net.petemc.mutantszombies.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.repository.PackRepository;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.config.ClientConfig;

/**
 * Resource pack inside the mod jar (resourcepacks/), listed under Options > Resource Packs:
 * our own mob animations for Entity Model Features. Turned on once at the first start, after that the player decides.
 * Not with Fabric's DEFAULT_ENABLED: Fabric remembers the pack as handled at once, but vanilla saves options.txt only
 * when an option is changed, so without a save in the first session the pack would be off at the second start.
 */
@Environment(EnvType.CLIENT)
public final class BuiltinPacks {
    private static final String ANIMATIONS = "animations";
    private static final ResourceLocation ANIMATIONS_LOCATION = ResourceLocation.fromNamespaceAndPath(MutantsZombies.MOD_ID, ANIMATIONS);
    /** Pack id as Fabric registers it (the resource location as string). */
    public static final String ANIMATIONS_ID = ANIMATIONS_LOCATION.toString();

    /** Turned on in this start, options.txt still has to be saved (done on the first client tick). */
    private static boolean saveOptions = false;

    private BuiltinPacks() {
    }

    public static void register() {
        boolean registered = FabricLoader.getInstance().getModContainer(MutantsZombies.MOD_ID)
                .map(container -> ResourceManagerHelper.registerBuiltinResourcePack(ANIMATIONS_LOCATION, container,
                        Component.translatable("pack." + MutantsZombies.MOD_ID + "." + ANIMATIONS),
                        ResourcePackActivationType.NORMAL))
                .orElse(false);
        if (!registered) {
            MutantsZombies.LOGGER.warn("Built-in resource pack {} not found", ANIMATIONS);
        }
        ClientTickEvents.END_CLIENT_TICK.register(BuiltinPacks::onClientTick);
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

    /** Saves options.txt with the pack and remembers that it was turned on (all key bindings are registered by now). */
    private static void onClientTick(Minecraft minecraft) {
        if (!saveOptions) {
            return;
        }
        saveOptions = false;
        minecraft.options.save();
        ClientConfig.setAnimationPackTurnedOn();
    }
}
