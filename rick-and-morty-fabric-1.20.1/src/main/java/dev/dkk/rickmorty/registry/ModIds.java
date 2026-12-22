package dev.dkk.rickmorty.registry;

import dev.dkk.rickmorty.RickAndMortyMod;
import net.minecraft.util.Identifier;

public final class ModIds {
    private ModIds() {}
    public static Identifier id(String path) { return new Identifier(RickAndMortyMod.MOD_ID, path); }
}
