package net.petemc.mutantszombies.compat;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.petemc.mutantszombies.MutantsZombies;
import net.petemc.mutantszombies.config.Config;

import java.lang.reflect.Method;

/**
 * Optional support for the mod Sable: Ragdolls: the mobs in the server config list "noRagdollMobs" die normally
 * instead of falling as a ragdoll.
 * <p>
 * Every mob ragdoll (death, hit, command) passes MobRagdollAssembly.requestLaunch, which posts the cancellable
 * MobRagdollStartEvent on the NeoForge bus first (checked in 0.7.5 and 0.8.1). The event class is looked up by name,
 * so this mod needs Sable: Ragdolls neither to build nor to run.
 */
public final class SableRagdolls {
    public static final String MOD_ID = "sable_player_ragdoll";
    private static final String START_EVENT = "dev.leo.sableplayerragdoll.mob.api.MobRagdollStartEvent";

    private SableRagdolls() {
    }

    public static void register() {
        if (!ModList.get().isLoaded(MOD_ID)) {
            return;
        }
        try {
            Class<?> type = Class.forName(START_EVENT);
            if (!Event.class.isAssignableFrom(type) || !ICancellableEvent.class.isAssignableFrom(type)) {
                MutantsZombies.LOGGER.warn("Sable: Ragdolls: {} is no cancellable event, noRagdollMobs has no effect", START_EVENT);
                return;
            }
            Method entity = type.getMethod("entity");
            @SuppressWarnings("unchecked")
            Class<Event> eventType = (Class<Event>) type;
            NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, eventType, event -> onRagdollStart(event, entity));
            MutantsZombies.LOGGER.info("Sable: Ragdolls found, mobs in noRagdollMobs will not become ragdolls");
        } catch (ReflectiveOperationException e) {
            MutantsZombies.LOGGER.warn("Sable: Ragdolls: {} not found, noRagdollMobs has no effect", START_EVENT, e);
        }
    }

    private static void onRagdollStart(Event event, Method entityMethod) {
        try {
            if (entityMethod.invoke(event) instanceof Entity entity && hasNoRagdoll(entity)) {
                ((ICancellableEvent) event).setCanceled(true);
            }
        } catch (ReflectiveOperationException e) {
            MutantsZombies.LOGGER.warn("Sable: Ragdolls: could not read the entity of a ragdoll start", e);
        }
    }

    /** One of our mobs listed in the server config "noRagdollMobs". */
    public static boolean hasNoRagdoll(Entity entity) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
        return MutantsZombies.MOD_ID.equals(id.getNamespace()) && Config.getNoRagdollMobs().contains(id.getPath());
    }
}
