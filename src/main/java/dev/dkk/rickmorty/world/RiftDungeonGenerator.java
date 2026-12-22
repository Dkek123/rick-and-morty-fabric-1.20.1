package dev.dkk.rickmorty.world;

import dev.dkk.rickmorty.entity.CronenbergBruteEntity;
import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.item.ModItems;
import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.RabbitEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Heightmap;

/** Small, playable event dungeons and one-shot meme scenes built from vanilla blocks. */
public final class RiftDungeonGenerator {
    private RiftDungeonGenerator() {}

    public static BlockPos spawnCronenbergLab(ServerWorld world, ServerPlayerEntity player) {
        BlockPos base = findFlatBuildSite(world, player, 22, 34, 80);
        if (base == null) base = findBuildSite(world, player, 22, 34, 30);
        if (base == null) {
            player.sendMessage(Text.literal("§cЛаборатория не нашла ровную площадку рядом. Попробуй на открытом месте."), true);
            return null;
        }

        // Three connected spaces: intake room, specimen corridor, and the boss arena.
        for (int x = -13; x <= 13; x++) {
            for (int z = -6; z <= 6; z++) {
                BlockPos floor = base.add(x, 0, z);
                world.setBlockState(floor, Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), 3);
                boolean outerWall = x == -13 || x == 13 || z == -6 || z == 6;
                boolean divider = (x == -3 || x == 7) && (z < -1 || z > 1);
                if (outerWall || divider) {
                    for (int y = 1; y <= 4; y++) {
                        BlockPos wall = base.add(x, y, z);
                        boolean window = outerWall && (z == -6 || z == 6) && y == 2 && x % 3 == 0;
                        world.setBlockState(wall, window ? Blocks.RED_STAINED_GLASS.getDefaultState()
                                : Blocks.POLISHED_BLACKSTONE_BRICKS.getDefaultState(), 3);
                    }
                }
            }
        }

        // The entrance and the two security gates are deliberately left open.
        for (int y = 1; y <= 2; y++) {
            for (int z = -1; z <= 1; z++) {
                world.setBlockState(base.add(-13, y, z), Blocks.AIR.getDefaultState(), 3);
                world.setBlockState(base.add(-3, y, z), Blocks.AIR.getDefaultState(), 3);
                world.setBlockState(base.add(7, y, z), Blocks.AIR.getDefaultState(), 3);
            }
        }

        for (int x = -11; x <= 11; x += 4) {
            world.setBlockState(base.add(x, 4, -4), Blocks.SEA_LANTERN.getDefaultState(), 3);
            world.setBlockState(base.add(x, 4, 4), Blocks.SEA_LANTERN.getDefaultState(), 3);
        }
        // Containment pods on the sides of the corridor.
        for (int x : new int[]{-8, 3}) {
            for (int sign : new int[]{-1, 1}) {
                for (int y = 1; y <= 2; y++) {
                    world.setBlockState(base.add(x, y, sign * 4),
                            Blocks.IRON_BARS.getDefaultState(), 3);
                }
                world.setBlockState(base.add(x, 1, sign * 3),
                        Blocks.REDSTONE_LAMP.getDefaultState(), 3);
            }
        }

        BlockPos chestPos = base.add(11, 1, 4);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 3);
        if (world.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(Items.DIAMOND, 5));
            chest.setStack(1, new ItemStack(Items.GOLDEN_APPLE, 2));
            chest.setStack(2, new ItemStack(Items.NETHERITE_SCRAP, 2));
            chest.setStack(3, new ItemStack(ModItems.SINGULARITY_GRENADE, 2));
            chest.setStack(4, new ItemStack(ModItems.MEGA_SEED, 1));
            chest.setStack(5, new ItemStack(Items.AMETHYST_SHARD, 12));
            chest.setStack(6, new ItemStack(ModItems.CRONENBERG_MUTAGEN, 1));
            chest.markDirty();
        }

        CronenbergBruteEntity boss = ModEntities.CRONENBERG_BRUTE.create(world);
        if (boss != null) {
            boss.refreshPositionAndAngles(base.getX() + 10.5D, base.getY() + 1.0D,
                    base.getZ() + 0.5D, 180.0F, 0.0F);
            boss.setBossVariant(true);
            boss.setCustomName(Text.literal("§4ОБРАЗЕЦ №09 — ПРОТОТИП"));
            boss.setCustomNameVisible(true);
            boss.setPersistent();
            boss.setTarget(player);
            world.spawnEntity(boss);
        }

        world.spawnParticles(ParticleTypes.REVERSE_PORTAL, base.getX(), base.getY() + 2.0D,
                base.getZ(), 70, 7.0D, 1.8D, 5.0D, 0.07D);
        player.playSound(ModSounds.RICK_GOD_DAMN, 1.15F, 0.9F);
        player.sendMessage(Text.literal("§4ЛАБОРАТОРИЯ КРОНЕНБЕРГОВ: три отсека, прототип-босс и контейнер с наградой. Координаты входа: "
                + base.getX() + ", " + base.getY() + ", " + base.getZ()), false);
        return base;
    }

    /** Secret-channel reward: a real hidden barrel, not loot raining from the sky. */
    public static BlockPos spawnHiddenCache(ServerWorld world, ServerPlayerEntity player) {
        BlockPos site = findBuildSite(world, player, 8, 15, 20);
        if (site == null) {
            player.sendMessage(Text.literal("§dТайник сегодня не прогрузился. Не скажу, где он должен быть."), true);
            return null;
        }
        BlockPos barrel = site.add(world.random.nextBoolean() ? 3 : -3, 0, world.random.nextBoolean() ? 3 : -3);
        world.setBlockState(barrel, Blocks.CHEST.getDefaultState(), 3);
        if (world.getBlockEntity(barrel) instanceof ChestBlockEntity chest) {
            chest.setStack(0, new ItemStack(Items.GOLDEN_APPLE, 1));
            chest.setStack(1, new ItemStack(Items.ENDER_PEARL, 4));
            chest.setStack(2, new ItemStack(Items.DIAMOND, 2));
            chest.setStack(3, new ItemStack(Items.EXPERIENCE_BOTTLE, 8));
            chest.markDirty();
        }
        world.spawnParticles(ParticleTypes.WAX_ON, barrel.getX() + 0.5D, barrel.getY() + 1.0D,
                barrel.getZ() + 0.5D, 8, 0.22D, 0.2D, 0.22D, 0.0D);
        player.sendMessage(Text.literal("§dГде тайник? Не скажу. Ищи сундук в радиусе пятнадцати блоков."), false);
        return barrel;
    }

    /** The actual Petryk gag: one rabbit, one offered leaf, and absolutely no reaction. */
    public static void spawnPatrickRabbit(ServerWorld world, ServerPlayerEntity player) {
        Vec3d look = player.getRotationVec(1.0F).normalize();
        double x = player.getX() + look.x * 3.0D;
        double z = player.getZ() + look.z * 3.0D;
        BlockPos ground = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, BlockPos.ofFloored(x, player.getY(), z));
        RabbitEntity rabbit = EntityType.RABBIT.create(world);
        if (rabbit == null) return;
        rabbit.refreshPositionAndAngles(ground.getX() + 0.5D, ground.getY(), ground.getZ() + 0.5D,
                player.getYaw() + 180.0F, 0.0F);
        rabbit.setCustomName(Text.literal("§fПетрик"));
        rabbit.setCustomNameVisible(true);
        rabbit.setAiDisabled(true);
        rabbit.setPersistent();
        world.spawnEntity(rabbit);

        Vec3d offer = rabbit.getPos().add(look.rotateY(1.2F).multiply(1.0D));
        ItemStack cabbage = new ItemStack(Items.OAK_LEAVES);
        cabbage.setCustomName(Text.literal("§aКапусточка"));
        ItemEntity food = new ItemEntity(world, offer.x, offer.y + 0.1D, offer.z, cabbage);
        food.setPickupDelay(10);
        food.setCustomNameVisible(true);
        world.spawnEntity(food);

        world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, rabbit.getX(), rabbit.getY() + 0.6D,
                rabbit.getZ(), 8, 0.2D, 0.25D, 0.2D, 0.0D);
        player.playSound(ModSounds.MEME_PATRIK, 1.25F, 1.0F);
        player.sendMessage(Text.literal("§aПетрик, капусточка… §7(Петрик не реагирует.)"), false);
    }

    private static BlockPos findFlatBuildSite(ServerWorld world, ServerPlayerEntity player,
                                              int minDistance, int maxDistance, int attempts) {
        int[] sampleX = {-13, -7, 0, 7, 13};
        int[] sampleZ = {-6, -3, 0, 3, 6};
        for (int i = 0; i < attempts; i++) {
            double angle = world.random.nextDouble() * Math.PI * 2.0D;
            int distance = minDistance + world.random.nextInt(Math.max(1, maxDistance - minDistance + 1));
            int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * distance);
            int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * distance);
            BlockPos center = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING,
                    new BlockPos(x, player.getBlockY(), z));
            int minY = center.getY();
            int maxY = center.getY();
            boolean valid = true;
            for (int dx : sampleX) {
                for (int dz : sampleZ) {
                    BlockPos top = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING,
                            new BlockPos(x + dx, center.getY(), z + dz));
                    BlockPos support = top.down();
                    if (!world.getBlockState(support).isSolidBlock(world, support)
                            || world.getBlockState(support).isOf(Blocks.WATER)
                            || world.getBlockState(support).isOf(Blocks.LAVA)) {
                        valid = false;
                        break;
                    }
                    minY = Math.min(minY, top.getY());
                    maxY = Math.max(maxY, top.getY());
                }
                if (!valid) break;
            }
            if (valid && maxY - minY <= 2) return center;
        }
        return null;
    }

    private static BlockPos findBuildSite(ServerWorld world, ServerPlayerEntity player,
                                          int minDistance, int maxDistance, int attempts) {
        for (int i = 0; i < attempts; i++) {
            double angle = world.random.nextDouble() * Math.PI * 2.0D;
            int distance = minDistance + world.random.nextInt(Math.max(1, maxDistance - minDistance + 1));
            int x = player.getBlockX() + (int) Math.round(Math.cos(angle) * distance);
            int z = player.getBlockZ() + (int) Math.round(Math.sin(angle) * distance);
            BlockPos surface = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING, new BlockPos(x, player.getBlockY(), z));
            BlockPos support = surface.down();
            if (!world.getBlockState(support).isSolidBlock(world, support)
                    || world.getBlockState(support).isOf(Blocks.WATER)
                    || world.getBlockState(support).isOf(Blocks.LAVA)) continue;
            return surface;
        }
        return null;
    }
}
