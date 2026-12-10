package net.petemc.mutantszombies.sound;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.petemc.mutantszombies.MutantsZombies;

import java.util.List;
import java.util.function.Supplier;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MutantsZombies.MOD_ID);

    public static final Supplier<SoundEvent> FLESH_SOUND = registerSoundEvent("mob.split_head_zombie.flesh");

    /** Split Head Zombie ambient sound, seven gurgle variants. */
    public static final Supplier<SoundEvent> GURGLE_SOUND = registerSoundEvent("mob.split_head_zombie.gurgle");

    /** Spitter spit, when the projectile leaves its mouth (the wind-up before is silent). */
    public static final Supplier<SoundEvent> SPITTER_SPIT_SOUND = registerSoundEvent("mob.spitter.spit");

    /** Spitter ambient sound, four burp variants. */
    public static final Supplier<SoundEvent> SPITTER_BURP_SOUND = registerSoundEvent("mob.spitter.burp");

    public static final Supplier<SoundEvent> ROAR_SOUND = registerSoundEvent("mob.mutants.roar");

    /** Throat clicks of the Blister Zombie head twitch, one event per variant (the twitch length depends on it). */
    public static final List<Supplier<SoundEvent>> BLISTER_TWITCH_SOUNDS = List.of(
            registerSoundEvent("mob.blister_zombie.twitch1"),
            registerSoundEvent("mob.blister_zombie.twitch2"),
            registerSoundEvent("mob.blister_zombie.twitch3"));

    private static Supplier<SoundEvent> registerSoundEvent(String name) {
        ResourceLocation id = ResourceLocation.tryBuild(MutantsZombies.MOD_ID, name);
        return SOUND_EVENTS.register(name, () -> SoundEvent.createVariableRangeEvent(id));
    }

    public static void register(IEventBus eventBus) {
        SOUND_EVENTS.register(eventBus);
    }
}
