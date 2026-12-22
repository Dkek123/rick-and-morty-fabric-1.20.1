package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.network.ModNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class GuidebookItem extends Item {
    public GuidebookItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity player) {
            ServerPlayNetworking.send(player, ModNetworking.OPEN_GUIDEBOOK,
                    net.fabricmc.fabric.api.networking.v1.PacketByteBufs.empty());
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
