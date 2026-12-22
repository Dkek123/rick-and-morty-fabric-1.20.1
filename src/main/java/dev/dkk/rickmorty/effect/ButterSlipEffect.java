package dev.dkk.rickmorty.effect;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;

/** Makes ground movement retain momentum and drift sideways, like a creature on spilled butter. */
public class ButterSlipEffect extends StatusEffect {
    public ButterSlipEffect() {
        super(StatusEffectCategory.NEUTRAL, 0xD6B64B);
    }

    @Override
    public boolean canApplyUpdateEffect(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyUpdateEffect(LivingEntity entity, int amplifier) {
        if (!entity.isOnGround()) return;
        Vec3d velocity = entity.getVelocity();
        double multiplier = 1.16D + Math.min(0.06D, amplifier * 0.02D);
        entity.setVelocity(velocity.x * multiplier, velocity.y, velocity.z * multiplier);
        if (entity.getWorld().getTime() % 12L == 0L) {
            double drift = (entity.getRandom().nextDouble() - 0.5D) * 0.10D;
            entity.addVelocity(-velocity.z * drift, 0.0D, velocity.x * drift);
        }
        if (entity.getWorld() instanceof ServerWorld world && world.getTime() % 8L == 0L) {
            world.spawnParticles(ParticleTypes.DRIPPING_WATER, entity.getX(), entity.getY() + 0.12D,
                    entity.getZ(), 1, 0.18D, 0.04D, 0.18D, 0.0D);
        }
    }
}
