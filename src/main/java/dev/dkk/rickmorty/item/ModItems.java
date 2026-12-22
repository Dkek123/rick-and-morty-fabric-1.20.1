package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.RickAndMortyMod;
import dev.dkk.rickmorty.block.ModBlocks;
import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.registry.ModIds;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

public final class ModItems {
    public static final PortalGunItem PORTAL_GUN = register("portal_gun", new PortalGunItem(new Item.Settings().maxCount(1)));
    public static final PortalFluidItem PORTAL_FLUID = register("portal_fluid", new PortalFluidItem(new Item.Settings().maxCount(16)));
    public static final MegaSeedItem MEGA_SEED = register("mega_seed", new MegaSeedItem(new Item.Settings().maxCount(16)));
    public static final FreezeRayItem FREEZE_RAY = register("freeze_ray", new FreezeRayItem(new Item.Settings().maxCount(1)));
    public static final PlumbusItem PLUMBUS = register("plumbus", new PlumbusItem(new Item.Settings().maxCount(1)));
    public static final CableRemoteItem CABLE_REMOTE = register("cable_remote", new CableRemoteItem(new Item.Settings().maxCount(1)));
    public static final ButterItem BUTTER = register("butter", new ButterItem(new Item.Settings().maxCount(64)));
    public static final ButterRobotItem BUTTER_ROBOT = register("butter_robot", new ButterRobotItem(new Item.Settings().maxCount(1)));
    public static final GuidebookItem GUIDEBOOK = register("guidebook", new GuidebookItem(new Item.Settings().maxCount(1)));
    public static final ChaosControllerItem CHAOS_CONTROLLER = register("chaos_controller", new ChaosControllerItem(new Item.Settings().maxCount(1)));
    public static final SingularityGrenadeItem SINGULARITY_GRENADE = register("singularity_grenade", new SingularityGrenadeItem(new Item.Settings().maxCount(16)));
    public static final PortalStabilizerItem PORTAL_STABILIZER = register("portal_stabilizer", new PortalStabilizerItem(new Item.Settings().maxCount(1)));
    public static final RiftCoreItem RIFT_CORE = register("rift_core", new RiftCoreItem(new Item.Settings().maxCount(16)));
    public static final Item RIFT_STALKER_EGG = register("rift_stalker_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.RIFT_STALKER, 0x24364e, 0x89ff49, new Item.Settings()));
    public static final Item CRONENBERG_EGG = register("cronenberg_brute_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.CRONENBERG_BRUTE, 0x8e3549, 0xffbe4c, new Item.Settings()));
    public static final Item VOID_LEECH_EGG = register("void_leech_spawn_egg", new net.minecraft.item.SpawnEggItem(ModEntities.VOID_LEECH, 0x32265d, 0x40f2e5, new Item.Settings()));

    public static final ItemGroup ITEM_GROUP = Registry.register(Registries.ITEM_GROUP, ModIds.id("rick_and_morty"),
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(PORTAL_GUN))
                    .displayName(Text.translatable("itemGroup.rick_and_morty.main"))
                    .entries((context, entries) -> {
                        entries.add(PORTAL_GUN);
                        // Legacy portal fluid remains registered for old saves; the gun no longer consumes it.
                        entries.add(MEGA_SEED);
                        entries.add(FREEZE_RAY);
                        entries.add(PLUMBUS);
                        entries.add(CABLE_REMOTE);
                        entries.add(BUTTER_ROBOT);
                        entries.add(BUTTER);
                        entries.add(GUIDEBOOK);
                        entries.add(CHAOS_CONTROLLER);
                        entries.add(SINGULARITY_GRENADE);
                        entries.add(PORTAL_STABILIZER);
                        entries.add(RIFT_CORE);
                        entries.add(RIFT_STALKER_EGG);
                        entries.add(CRONENBERG_EGG);
                        entries.add(VOID_LEECH_EGG);
                        entries.add(ModBlocks.MEESEEKS_BOX_ITEM);
                    })
                    .build());

    private ModItems() {}

    private static <T extends Item> T register(String name, T item) {
        return Registry.register(Registries.ITEM, ModIds.id(name), item);
    }

    public static void register() {
        RickAndMortyMod.LOGGER.info("Registering Rick and Morty items and creative tab");
    }
}
