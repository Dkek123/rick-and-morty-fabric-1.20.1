package dev.dkk.rickmorty;

import dev.dkk.rickmorty.block.ModBlocks;
import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.item.ModItems;
import dev.dkk.rickmorty.effect.ModEffects;
import dev.dkk.rickmorty.network.ModNetworking;
import dev.dkk.rickmorty.sound.ModSounds;
import dev.dkk.rickmorty.world.MegaSeedTracker;
import dev.dkk.rickmorty.world.ChaosEventManager;
import dev.dkk.rickmorty.world.RiftMobSpawnRegistry;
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
        ModEffects.register();
        ModItems.register();
        ModEntities.register();
        ModSounds.register();
        FabricDefaultAttributeRegistry.register(ModEntities.MEESEEKS, ModEntities.createMeeseeksAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.BUTTER_ROBOT, dev.dkk.rickmorty.entity.ButterRobotEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(ModEntities.RIFT_STALKER,
                dev.dkk.rickmorty.entity.RiftHostileEntity.createRiftAttributes(34.0D, 0.33D, 7.0D, 36.0D));
        FabricDefaultAttributeRegistry.register(ModEntities.CRONENBERG_BRUTE,
                dev.dkk.rickmorty.entity.RiftHostileEntity.createRiftAttributes(120.0D, 0.22D, 13.0D, 40.0D));
        FabricDefaultAttributeRegistry.register(ModEntities.VOID_LEECH,
                dev.dkk.rickmorty.entity.RiftHostileEntity.createRiftAttributes(18.0D, 0.40D, 5.0D, 28.0D));
        ModNetworking.registerServer();
        MegaSeedTracker.register();
        ChaosEventManager.register();
        RiftMobSpawnRegistry.register();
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
