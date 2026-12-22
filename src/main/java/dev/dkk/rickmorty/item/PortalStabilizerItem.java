package dev.dkk.rickmorty.item;

import dev.dkk.rickmorty.entity.PortalGateEntity;
import dev.dkk.rickmorty.sound.ModSounds;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

import java.util.Comparator;

/** Extends the nearest owned portal's lifetime by twenty seconds. */
public class PortalStabilizerItem extends Item {
    public PortalStabilizerItem(Settings settings) { super(settings); }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (world.isClient) return TypedActionResult.success(stack, true);
        if (!(world instanceof ServerWorld serverWorld)) return TypedActionResult.pass(stack);

        PortalGateEntity portal = serverWorld.getEntitiesByClass(PortalGateEntity.class,
                        user.getBoundingBox().expand(16.0D),
                        candidate -> candidate.isAlive() && candidate.isOwnedBy(user.getUuid()))
                .stream().min(Comparator.comparingDouble(user::squaredDistanceTo)).orElse(null);

        if (portal == null || !portal.stabilize(400)) {
            user.sendMessage(Text.literal("§cНет активного портала рядом. Сначала открой его из портальной пушки."), true);
            return TypedActionResult.fail(stack);
        }

        serverWorld.spawnParticles(ParticleTypes.END_ROD, portal.getX(), portal.getY() + 1.1D, portal.getZ(),
                36, 0.55D, 0.95D, 0.10D, 0.025D);
        serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER, portal.getX(), portal.getY() + 1.0D, portal.getZ(),
                18, 0.45D, 0.85D, 0.45D, 0.02D);
        world.playSound(null, portal.getBlockPos(), ModSounds.PORTAL_STABILIZE,
                SoundCategory.PLAYERS, 0.9F, 1.0F);
        user.sendMessage(Text.literal("§aПортал стабилизирован: +20 секунд."), true);
        user.getItemCooldownManager().set(this, 20 * 25);
        return TypedActionResult.success(stack, false);
    }
}
