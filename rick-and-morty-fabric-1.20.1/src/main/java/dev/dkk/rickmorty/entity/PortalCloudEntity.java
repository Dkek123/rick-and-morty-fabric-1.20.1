package dev.dkk.rickmorty.entity;

import dev.dkk.rickmorty.world.PortalData;
import net.minecraft.entity.AreaEffectCloudEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

import java.util.Set;
import java.util.UUID;

public class PortalCloudEntity extends AreaEffectCloudEntity {
    private String dimension;
    private double targetX, targetY, targetZ;
    private float targetYaw, targetPitch;
    private UUID owner;

    public PortalCloudEntity(World world, double x, double y, double z, PortalData.PortalPoint point, UUID owner) {
        super(world, x, y, z);
        this.dimension = point.dimension();
        this.targetX = point.x(); this.targetY = point.y(); this.targetZ = point.z();
        this.targetYaw = point.yaw(); this.targetPitch = point.pitch();
        this.owner = owner;
        setRadius(0.9F);
        setDuration(200);
        setWaitTime(0);
        setRadiusOnUse(0.0F);
        setRadiusGrowth(0.0F);
        setParticleType(ParticleTypes.HAPPY_VILLAGER);
        setGlowing(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !(getWorld() instanceof ServerWorld source) || !isAlive()) return;
        if (age % 2 == 0) {
            source.spawnParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.25D, getZ(),
                    7, 0.55D, 0.45D, 0.55D, 0.015D);
        }
        if (age < 12) return;
        for (Entity entity : source.getOtherEntities(this, getBoundingBox().expand(0.35D),
                candidate -> candidate.isAlive() && candidate instanceof LivingEntity)) {
            if (owner != null && owner.equals(entity.getUuid()) && age < 22) continue;
            RegistryKey<World> key;
            try { key = RegistryKey.of(RegistryKeys.WORLD, new Identifier(dimension)); }
            catch (Exception exception) { discard(); return; }
            ServerWorld destination = source.getServer().getWorld(key);
            if (destination == null) { discard(); return; }
            if (entity instanceof ServerPlayerEntity player) {
                player.teleport(destination, targetX, targetY, targetZ, Set.of(), targetYaw, targetPitch);
            } else {
                Entity moved = entity.moveToWorld(destination);
                if (moved != null) moved.refreshPositionAndAngles(targetX, targetY, targetZ, targetYaw, targetPitch);
            }
            discard();
            return;
        }
    }
}
