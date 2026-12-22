package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.entity.PortalGateEntity;
import dev.dkk.rickmorty.network.ModNetworking;
import dev.dkk.rickmorty.sound.ModSounds;
import dev.dkk.rickmorty.world.PortalData;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class PortalGunItem extends Item {
    public static final String CHARGE_KEY = "PortalCharge";
    public static final int MAX_CHARGE = 8;

    public PortalGunItem(Settings settings) { super(settings); }

    public static int getCharge(ItemStack stack) {
        return stack.getOrCreateNbt().contains(CHARGE_KEY) ? stack.getOrCreateNbt().getInt(CHARGE_KEY) : MAX_CHARGE;
    }

    public static void setCharge(ItemStack stack, int charge) {
        stack.getOrCreateNbt().putInt(CHARGE_KEY, Math.max(0, Math.min(MAX_CHARGE, charge)));
    }

    public static void recharge(ItemStack stack, int amount) {
        setCharge(stack, getCharge(stack) + amount);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (user.isSneaking()) {
            if (!world.isClient && user instanceof ServerPlayerEntity player) {
                ServerPlayNetworking.send(player, ModNetworking.OPEN_PORTAL_SCREEN,
                        PortalData.get(player.getServer()).toPacket(player));
            }
            return TypedActionResult.success(stack, world.isClient);
        }

        if (world.isClient) return TypedActionResult.success(stack, true);
        if (!(user instanceof ServerPlayerEntity player)) return TypedActionResult.pass(stack);

        PortalData.PortalPoint point = PortalData.get(player.getServer()).getSelected(player.getUuid());
        if (point == null) {
            player.sendMessage(Text.literal("§cСначала задай координаты в меню пушки (Shift + ПКМ)."), true);
            return TypedActionResult.fail(stack);
        }
        int charge = getCharge(stack);
        if (charge <= 0) {
            player.sendMessage(Text.literal("§cНет заряда. Используй портальную жидкость."), true);
            return TypedActionResult.fail(stack);
        }

        Vec3d look = user.getRotationVec(1.0F).normalize();
        Vec3d spawn = user.getPos().add(look.multiply(1.65D)).add(0.0D, 0.05D, 0.0D);
        PortalGateEntity portal = new PortalGateEntity(world, spawn.x, spawn.y, spawn.z, user.getYaw(), point, user.getUuid());
        if (!world.spawnEntity(portal)) return TypedActionResult.fail(stack);

        world.playSound(null, user.getBlockPos(), ModSounds.PORTAL_OPEN, SoundCategory.PLAYERS, 0.85F, 1.0F);
        world.playSound(null, user.getBlockPos(), ModSounds.PORTAL_VOICE, SoundCategory.PLAYERS, 0.8F, 1.0F);
        setCharge(stack, charge - 1);
        player.getItemCooldownManager().set(this, 16);
        return TypedActionResult.success(stack, false);
    }
}
