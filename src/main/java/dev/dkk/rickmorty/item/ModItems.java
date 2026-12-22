package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.RickAndMortyMod;
import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModItems {
    public static final PortalGunItem PORTAL_GUN = register("portal_gun", new PortalGunItem(new Item.Settings().maxCount(1)));
    public static final PortalFluidItem PORTAL_FLUID = register("portal_fluid", new PortalFluidItem(new Item.Settings().maxCount(16)));
    public static final MegaSeedItem MEGA_SEED = register("mega_seed", new MegaSeedItem(new Item.Settings().maxCount(16)));
    public static final FreezeRayItem FREEZE_RAY = register("freeze_ray", new FreezeRayItem(new Item.Settings().maxCount(1)));

    private ModItems() {}

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(Registries.ITEM, ModIds.id(name), item);
    }

    public static void register() {
        RickAndMortyMod.LOGGER.info("Registering Rick and Morty items");
    }
}
