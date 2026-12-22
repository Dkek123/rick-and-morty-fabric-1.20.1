package dev.dkk.rickmorty;

import dev.dkk.rickmorty.block.ModBlocks;
import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.item.ModItems;
import dev.dkk.rickmorty.network.ModNetworking;
import dev.dkk.rickmorty.world.MegaSeedTracker;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RickAndMortyMod implements ModInitializer {
    public static final String MOD_ID = "rick_and_morty";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.register();
        ModBlocks.register();
        ModEntities.register();
        FabricDefaultAttributeRegistry.register(ModEntities.MEESEEKS, ModEntities.createMeeseeksAttributes());
        ModNetworking.registerServer();
        MegaSeedTracker.register();
        LOGGER.info("Rick and Morty mod initialized");
    }
}
