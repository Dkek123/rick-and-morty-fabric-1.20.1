package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.entity.FreezeProjectileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class FreezeRayItem extends Item {
    public FreezeRayItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            FreezeProjectileEntity projectile = new FreezeProjectileEntity(world, user);
            projectile.setItem(new ItemStack(net.minecraft.item.Items.BLUE_ICE));
            projectile.setVelocity(user, user.getPitch(), user.getYaw(), 0.0F, 1.65F, 0.6F);
            world.spawnEntity(projectile);
            world.playSound(null, user.getBlockPos(), SoundEvents.BLOCK_GLASS_PLACE, SoundCategory.PLAYERS, 0.8F, 1.7F);
            user.getItemCooldownManager().set(this, 18);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
