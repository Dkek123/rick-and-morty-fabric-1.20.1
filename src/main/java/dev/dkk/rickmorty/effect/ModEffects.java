package dev.dkk.rickmorty.effect;

import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModEffects {
    public static final StatusEffect BUTTER_SLIP = Registry.register(
            Registries.STATUS_EFFECT, ModIds.id("butter_slip"), new ButterSlipEffect());

    private ModEffects() {}
    public static void register() {}
}
