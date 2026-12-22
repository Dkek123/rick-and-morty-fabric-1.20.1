package dev.dkk.rickmorty.item;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class PortalFluidItem extends Item {
    public PortalFluidItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack fluid = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(fluid, true);
        ItemStack gun = findGun(user);
        if (gun == null) {
            user.sendMessage(Text.literal("§bПоложи портальную пушку в инвентарь, затем используй колбу."), true);
            return TypedActionResult.fail(fluid);
        }
        int before = PortalGunItem.getCharge(gun);
        if (before >= PortalGunItem.MAX_CHARGE) {
            user.sendMessage(Text.literal("§aПортальная пушка уже полностью заряжена."), true);
            return TypedActionResult.fail(fluid);
        }
        PortalGunItem.recharge(gun, 3);
        if (!user.getAbilities().creativeMode) fluid.decrement(1);
        user.sendMessage(Text.literal("§aЗаряд портальной пушки: " + PortalGunItem.getCharge(gun) + "/" + PortalGunItem.MAX_CHARGE), true);
        return TypedActionResult.success(fluid, false);
    }

    private ItemStack findGun(PlayerEntity player) {
        if (player.getOffHandStack().isOf(ModItems.PORTAL_GUN)) return player.getOffHandStack();
        for (ItemStack stack : player.getInventory().main) {
            if (stack.isOf(ModItems.PORTAL_GUN)) return stack;
        }
        return null;
    }
}
