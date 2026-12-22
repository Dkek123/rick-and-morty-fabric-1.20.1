package dev.dkk.rickmorty.sound;

import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

public final class ModSounds {
    public static final SoundEvent PORTAL_OPEN = register("portal_open");
    public static final SoundEvent PORTAL_VOICE = register("portal_voice");
    public static final SoundEvent PORTAL_TRAVEL = register("portal_travel");
    public static final SoundEvent MEESEEKS_SPAWN = register("meeseeks_spawn");
    public static final SoundEvent MEESEEKS_FINISH = register("meeseeks_finish");
    public static final SoundEvent FREEZE_BEAM = register("freeze_beam");
    public static final SoundEvent PLUMBUS_USE = register("plumbus_use");
    public static final SoundEvent CABLE_REMOTE = register("cable_remote");
    public static final SoundEvent BUTTER_ROBOT = register("butter_robot_voice");

    private ModSounds() {}

    private static SoundEvent register(String path) {
        return Registry.register(Registries.SOUND_EVENT, ModIds.id(path), SoundEvent.of(ModIds.id(path)));
    }

    public static void register() { }
}
