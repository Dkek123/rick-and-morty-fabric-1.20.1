package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.entity.ButterRobotEntity;
import dev.dkk.rickmorty.entity.ModEntities;
import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class ButterRobotItem extends Item {
    public ButterRobotItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack, true);
        if (!(world instanceof ServerWorld serverWorld)) return TypedActionResult.pass(stack);

        boolean alreadyActive = !serverWorld.getEntitiesByClass(ButterRobotEntity.class,
                user.getBoundingBox().expand(32.0D), robot -> robot.isAlive() && robot.isOwnedBy(user)).isEmpty();
        if (alreadyActive) {
            user.sendMessage(Text.literal("§eТвой Butter Robot уже рядом. Не заказывай второго."), true);
            return TypedActionResult.fail(stack);
        }

        ButterRobotEntity robot = ModEntities.BUTTER_ROBOT.create(world);
        if (robot == null) return TypedActionResult.fail(stack);
        robot.refreshPositionAndAngles(user.getX() + user.getRotationVec(1.0F).x * 1.2D,
                user.getY(), user.getZ() + user.getRotationVec(1.0F).z * 1.2D, user.getYaw(), 0.0F);
        robot.setOwner(user.getUuid());
        world.spawnEntity(robot);
        world.playSound(null, user.getBlockPos(), ModSounds.BUTTER_ROBOT, SoundCategory.PLAYERS, 0.9F, 1.0F);
        user.getItemCooldownManager().set(this, 20 * 15);
        return TypedActionResult.success(stack, false);
    }
}
