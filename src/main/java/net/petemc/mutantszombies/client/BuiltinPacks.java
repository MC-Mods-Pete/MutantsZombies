package net.petemc.mutantszombies.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.loading.ClientModLoader;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.fml.ModList;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.config.ClientConfig;

import java.nio.file.Path;
import java.util.Optional;

/**
 * Resource pack inside the mod jar (resourcepacks/), listed under Options > Resource Packs:
 * our own mob animations for Entity Model Features. Turned on once at the first start, after that the player decides.
 */
@OnlyIn(Dist.CLIENT)
public final class BuiltinPacks {
    private static final String ANIMATIONS = "animations";
    public static final String ANIMATIONS_ID = MutantsZombies.MOD_ID + "/" + ANIMATIONS;

    /** Turned on in this start, options.txt still has to be saved (not possible while mods are loading). */
    private static boolean saveOptions = false;

    private BuiltinPacks() {
    }

    public static void register(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        Path path = ModList.get().getModFileById(MutantsZombies.MOD_ID).getFile().findResource("resourcepacks", ANIMATIONS);
        PackLocationInfo info = new PackLocationInfo(ANIMATIONS_ID,
                Component.translatable("pack." + MutantsZombies.MOD_ID + "." + ANIMATIONS), PackSource.BUILT_IN, Optional.empty());
        Pack pack = Pack.readMetaAndCreate(info, new PathPackResources.PathResourcesSupplier(path), PackType.CLIENT_RESOURCES,
                new PackSelectionConfig(false, Pack.Position.TOP, false));
        if (pack == null) {
            MutantsZombies.LOGGER.warn("Built-in resource pack {} not found", ANIMATIONS);
            return;
        }
        event.addRepositorySource(consumer -> consumer.accept(pack));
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

    /**
     * Saves options.txt with the pack and remembers that it was turned on, once mod loading is done
     * (saving earlier would drop the key bindings of mods that are not registered yet).
     */
    public static void onClientTick(ClientTickEvent.Post event) {
        if (!saveOptions || ClientModLoader.isLoading()) {
            return;
        }
        saveOptions = false;
        Minecraft.getInstance().options.save();
        ClientConfig.setAnimationPackTurnedOn();
    }
}
