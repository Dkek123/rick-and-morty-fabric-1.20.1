package dev.dkk.rickmorty;

import dev.dkk.rickmorty.block.ModBlocks;
import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.item.ModItems;
import dev.dkk.rickmorty.network.ModNetworking;
import dev.dkk.rickmorty.sound.ModSounds;
import dev.dkk.rickmorty.world.MegaSeedTracker;
import dev.dkk.rickmorty.world.ChaosEventManager;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.item.ItemStack;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class RickAndMortyMod implements ModInitializer {
    public static final String MOD_ID = "rick_and_morty";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModBlocks.register();
        ModItems.register();
        ModEntities.register();
        ModSounds.register();
        FabricDefaultAttributeRegistry.register(ModEntities.MEESEEKS, ModEntities.createMeeseeksAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.BUTTER_ROBOT, dev.dkk.rickmorty.entity.ButterRobotEntity.createAttributes());
        ModNetworking.registerServer();
        MegaSeedTracker.register();
        ChaosEventManager.register();
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            var player = handler.player;
            if (!player.getCommandTags().contains("rick_and_morty_guide_given")) {
                player.getInventory().offerOrDrop(new ItemStack(ModItems.GUIDEBOOK));
                player.addCommandTag("rick_and_morty_guide_given");
                player.sendMessage(net.minecraft.text.Text.literal("§aТебе выдали путеводитель по мультивселенной. Открой его, чтобы узнать основы."), false);
            }
        });
        LOGGER.info("Rick and Morty mod initialized");
    }
}
