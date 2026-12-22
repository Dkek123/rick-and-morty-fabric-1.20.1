package dev.dkk.rickmorty.block;

import dev.dkk.rickmorty.entity.MeeseeksEntity;
import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class MeeseeksBoxBlock extends Block {
    public MeeseeksBoxBlock(Settings settings) { super(settings); }

    @Override
    public ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand, BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!world.isClient) {
            MeeseeksEntity meeseeks = ModEntities.MEESEEKS.create(world);
            if (meeseeks != null) {
                meeseeks.refreshPositionAndAngles(pos.getX() + 0.5D, pos.getY() + 1.0D,
                        pos.getZ() + 0.5D, player.getYaw(), 0.0F);
                meeseeks.setOwner(player.getUuid());
                world.spawnEntity(meeseeks);
            }
            world.playSound(null, pos, ModSounds.MEESEEKS_SPAWN, SoundCategory.BLOCKS, 1.0F, 1.0F);
            if (world instanceof ServerWorld serverWorld) {
                serverWorld.spawnParticles(ParticleTypes.CLOUD, pos.getX() + 0.5D, pos.getY() + 1.0D,
                        pos.getZ() + 0.5D, 18, 0.35D, 0.45D, 0.35D, 0.02D);
                serverWorld.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5D, pos.getY() + 1.0D,
                        pos.getZ() + 0.5D, 10, 0.25D, 0.45D, 0.25D, 0.025D);
            }
        }
        return ActionResult.SUCCESS;
    }
}
