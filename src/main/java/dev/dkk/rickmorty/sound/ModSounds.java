package dev.dkk.rickmorty.sound;

import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;

public final class ModSounds {
    public static final SoundEvent PORTAL_OPEN = register("portal_open");
    public static final SoundEvent PORTAL_TRAVEL = register("portal_travel");
    public static final SoundEvent PORTAL_CLOSE = register("portal_close");
    public static final SoundEvent MEESEEKS_SPAWN = register("meeseeks_spawn");
    public static final SoundEvent MEESEEKS_FINISH = register("meeseeks_finish");
    public static final SoundEvent FREEZE_BEAM = register("freeze_beam");
    public static final SoundEvent PLUMBUS_USE = register("plumbus_use");
    public static final SoundEvent CABLE_REMOTE = register("cable_remote");
    public static final SoundEvent BUTTER_ROBOT = register("butter_robot_voice");
    public static final SoundEvent RICK_OH_SHIT = register("rick_oh_shit");
    public static final SoundEvent RICK_GOD_DAMN = register("rick_god_damn");
    public static final SoundEvent RICK_WUBBA = register("rick_wubba");
    public static final SoundEvent PICKLE_RICK = register("pickle_rick");
    public static final SoundEvent GET_SCHWIFTY = register("get_schwifty");
    public static final SoundEvent MEME_NE_SAY = register("meme_ne_skazhu");
    public static final SoundEvent MEME_PATRIK = register("meme_patrik_kapustochka");
    public static final SoundEvent RIFT_IMPLOSION = register("rift_implosion");
    public static final SoundEvent PORTAL_STABILIZE = register("portal_stabilize");

    private ModSounds() {}

    private static SoundEvent register(String path) {
        return Registry.register(Registries.SOUND_EVENT, ModIds.id(path), SoundEvent.of(ModIds.id(path)));
    }

    public static void register() {}
}
