package dev.dkk.rickmorty.block;

import dev.dkk.rickmorty.RickAndMortyMod;
import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModBlocks {
    public static final Block MEESEEKS_BOX = Registry.register(Registries.BLOCK, ModIds.id("meeseeks_box"),
            new MeeseeksBoxBlock(AbstractBlock.Settings.create().strength(2.0F).requiresTool()));
    public static final Item MEESEEKS_BOX_ITEM = Registry.register(Registries.ITEM, ModIds.id("meeseeks_box"),
            new BlockItem(MEESEEKS_BOX, new Item.Settings()));

    private ModBlocks() {}
    public static void register() { RickAndMortyMod.LOGGER.info("Registering Rick and Morty blocks"); }
}
