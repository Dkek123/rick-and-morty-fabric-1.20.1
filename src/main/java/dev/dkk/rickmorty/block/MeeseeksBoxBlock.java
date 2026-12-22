package dev.dkk.rickmorty.block;

import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.entity.MeeseeksEntity;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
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
                meeseeks.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, player.getYaw(), 0.0F);
                meeseeks.setOwner(player.getUuid());
                world.spawnEntity(meeseeks);
            }
            world.playSound(null, pos, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, SoundCategory.BLOCKS, 0.8F, 1.2F);
        }
        return ActionResult.SUCCESS;
    }
}
