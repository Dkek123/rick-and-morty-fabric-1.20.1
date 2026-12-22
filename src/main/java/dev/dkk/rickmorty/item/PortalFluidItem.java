package dev.dkk.rickmorty.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

/**
 * Legacy item kept registered so old saves do not contain a missing item.
 * Portal travel no longer consumes charges or requires refill vials.
 */
public class PortalFluidItem extends Item {
    public PortalFluidItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            user.sendMessage(Text.literal("§7Портальная пушка больше не требует зарядов. Колба оставлена для старых миров."), true);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
