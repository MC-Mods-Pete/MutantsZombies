package net.petemc.mutantszombies.config;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.ConfigHolder;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.petemc.mutantszombies.MutantsZombies;

/**
 * Client only settings (config/mutantszombies-client.json5). Registered in onInitializeClient, which runs before the
 * game creates its options and selects the resource packs, so it is always loaded when BuiltinPacks needs it.
 */
@Environment(EnvType.CLIENT)
@me.shedaniel.autoconfig.annotation.Config(name = MutantsZombies.MOD_ID + "-client")
public class ClientConfig implements ConfigData {
    private static ConfigHolder<ClientConfig> holder;

    @Comment("Set by the mod after it turned on the built-in resource pack 'Mutants and Zombies: Animations' (needs Entity Model Features) at the first start. Turn the pack on or off under Options > Resource Packs. Set this to false to have the pack turned on again at the next start | default: false")
    private boolean animationPackTurnedOn = false;

    public static void init() {
        holder = AutoConfig.register(ClientConfig.class, JanksonConfigSerializer::new);
    }

    /** Whether the built-in animation pack was already turned on once (true if the config is missing: leave the packs alone). */
    public static boolean getAnimationPackTurnedOn() {
        return holder == null || holder.getConfig().animationPackTurnedOn;
    }

    public static void setAnimationPackTurnedOn() {
        if (holder != null) {
            holder.getConfig().animationPackTurnedOn = true;
            holder.save();
        }
    }
}
