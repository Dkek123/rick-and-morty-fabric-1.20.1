package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.world.ChaosEventManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class ChaosControllerItem extends Item {
    public ChaosControllerItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient && user instanceof ServerPlayerEntity player) {
            boolean enabled = ChaosEventManager.toggle(player);
            player.sendMessage(Text.literal(enabled
                    ? "§dМУЛЬТИВСЕЛЕННАЯ: §aхаос активирован. Событие каждые 60 секунд."
                    : "§dМУЛЬТИВСЕЛЕННАЯ: §7хаос отключён."), true);
            player.getItemCooldownManager().set(this, 10);
        }
        return TypedActionResult.success(stack, world.isClient);
    }
}
