package net.petemc.mutantszombies.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.toml.TomlFormat;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.loading.FMLPaths;
import net.petemc.mutantszombies.MutantsZombies;

import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientConfig {
    /** Default file name of the client config (ModConfig of type CLIENT without an own name). */
    public static final String FILE = MutantsZombies.MOD_ID + "-client.toml";
    public static final String ANIMATION_PACK_TURNED_ON_KEY = "animationPackTurnedOn";

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.BooleanValue ANIMATION_PACK_TURNED_ON = BUILDER
            .comment("Set by the mod after it turned on the built-in resource pack 'Mutants and Zombies: Animations' (needs Entity Model Features) at the first start. Turn the pack on or off under Options > Resource Packs. Set this to false to have the pack turned on again at the next start | default: false")
            .define(ANIMATION_PACK_TURNED_ON_KEY, false);

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    private ClientConfig() {
    }

    /** Whether the built-in animation pack was already turned on once (read directly, used during startup). */
    public static boolean getAnimationPackTurnedOn() {
        if (SPEC.isLoaded()) {
            return ANIMATION_PACK_TURNED_ON.get();
        }
        // FML loads the client config (state CONFIG_LOAD) only after the game selected its resource packs
        return readAnimationPackTurnedOn(FMLPaths.CONFIGDIR.get().resolve(FILE));
    }

    /**
     * Reads the marker from the client config file: false without the file or the key (first start, or a config
     * from a version without the pack), true if the file can not be read (then better not touch the packs).
     */
    public static boolean readAnimationPackTurnedOn(Path file) {
        if (!Files.isRegularFile(file)) {
            return false;
        }
        try (CommentedFileConfig config = CommentedFileConfig.builder(file, TomlFormat.instance()).build()) {
            config.load();
            return Boolean.TRUE.equals(config.get(ANIMATION_PACK_TURNED_ON_KEY));
        } catch (Exception e) {
            MutantsZombies.LOGGER.warn("Could not read {}: {}", file, e.toString());
            return true;
        }
    }

    public static void setAnimationPackTurnedOn() {
        if (SPEC.isLoaded()) {
            ANIMATION_PACK_TURNED_ON.set(true);
            ANIMATION_PACK_TURNED_ON.save();
        }
    }
}
