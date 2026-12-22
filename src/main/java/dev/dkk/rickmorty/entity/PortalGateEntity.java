package dev.dkk.rickmorty.entity;

import dev.dkk.rickmorty.sound.ModSounds;
import dev.dkk.rickmorty.world.PortalData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.Set;
import java.util.UUID;

/** A vertical, walk-through portal aperture with a saved cross-dimension destination. */
public class PortalGateEntity extends Entity {
    private String destinationDimension = "minecraft:overworld";
    private double destinationX;
    private double destinationY;
    private double destinationZ;
    private float destinationYaw;
    private float destinationPitch;
    private UUID ownerUuid;
    private int lifeTicks;

    public PortalGateEntity(EntityType<? extends PortalGateEntity> type, World world) {
        super(type, world);
        setNoGravity(true);
    }

    public PortalGateEntity(World world, double x, double y, double z, float facingYaw,
                            PortalData.PortalPoint point, UUID owner) {
        this(ModEntities.PORTAL_GATE, world);
        refreshPositionAndAngles(x, y, z, facingYaw, 0.0F);
        this.destinationDimension = point.dimension();
        this.destinationX = point.x();
        this.destinationY = point.y();
        this.destinationZ = point.z();
        this.destinationYaw = point.yaw();
        this.destinationPitch = point.pitch();
        this.ownerUuid = owner;
    }

    public boolean isOwnedBy(UUID owner) { return ownerUuid != null && ownerUuid.equals(owner); }

    public static void closeOwnedPortals(MinecraftServer server, UUID owner) {
        if (server == null) return;
        for (ServerWorld world : server.getWorlds()) {
            Box allLoaded = new Box(-30_000_000.0D, world.getBottomY(), -30_000_000.0D,
                    30_000_000.0D, world.getTopY(), 30_000_000.0D);
            for (PortalGateEntity portal : world.getEntitiesByType(ModEntities.PORTAL_GATE,
                    allLoaded, candidate -> candidate.isOwnedBy(owner))) portal.discard();
        }
    }

    public boolean stabilize(int extraTicks) {
        if (isRemoved() || lifeTicks >= 200) return false;
        lifeTicks = Math.max(-1200, lifeTicks - Math.max(0, extraTicks));
        return true;
    }

    private void closePortal() {
        if (!getWorld().isClient) getWorld().playSound(null, getBlockPos(), ModSounds.PORTAL_CLOSE,
                SoundCategory.PLAYERS, 0.75F, 1.0F);
        discard();
    }

    @Override
    protected void initDataTracker() { }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        destinationDimension = nbt.getString("DestinationDimension");
        destinationX = nbt.getDouble("DestinationX");
        destinationY = nbt.getDouble("DestinationY");
        destinationZ = nbt.getDouble("DestinationZ");
        destinationYaw = nbt.getFloat("DestinationYaw");
        destinationPitch = nbt.getFloat("DestinationPitch");
        lifeTicks = nbt.getInt("LifeTicks");
        if (nbt.containsUuid("Owner")) ownerUuid = nbt.getUuid("Owner");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putString("DestinationDimension", destinationDimension);
        nbt.putDouble("DestinationX", destinationX);
        nbt.putDouble("DestinationY", destinationY);
        nbt.putDouble("DestinationZ", destinationZ);
        nbt.putFloat("DestinationYaw", destinationYaw);
        nbt.putFloat("DestinationPitch", destinationPitch);
        nbt.putInt("LifeTicks", lifeTicks);
        if (ownerUuid != null) nbt.putUuid("Owner", ownerUuid);
    }

    @Override
    public void tick() {
        super.tick();
        lifeTicks++;
        if (getWorld().isClient) return;
        if (!(getWorld() instanceof ServerWorld source)) { discard(); return; }
        if (lifeTicks >= 200) { closePortal(); return; }

        spawnRimParticles(source);
        if (lifeTicks < 24) return;

        Vec3d normal = getRotationVec(1.0F).normalize();
        Vec3d right = new Vec3d(-normal.z, 0.0D, normal.x).normalize();
        Box search = getBoundingBox().expand(1.1D, 0.35D, 1.1D);
        for (Entity candidate : source.getOtherEntities(this, search,
                entity -> entity instanceof LivingEntity && entity.isAlive())) {
            if (candidate instanceof PlayerEntity player && player.isSpectator()) continue;
            if (ownerUuid != null && ownerUuid.equals(candidate.getUuid()) && lifeTicks < 42) continue;

            Vec3d center = candidate.getBoundingBox().getCenter();
            Vec3d offset = center.subtract(getX(), getY() + 1.18D, getZ());
            double depth = Math.abs(offset.dotProduct(normal));
            double horizontal = Math.abs(offset.dotProduct(right));
            if (depth > 0.82D || horizontal > 0.78D || Math.abs(offset.y) > 1.10D) continue;

            Identifier id = Identifier.tryParse(destinationDimension);
            if (id == null) { closePortal(); return; }
            RegistryKey<World> key = RegistryKey.of(RegistryKeys.WORLD, id);
            ServerWorld destination = source.getServer().getWorld(key);
            if (destination == null) { closePortal(); return; }

            source.playSound(null, getBlockPos(), ModSounds.PORTAL_TRAVEL, SoundCategory.PLAYERS, 0.9F, 1.0F);
            if (candidate instanceof ServerPlayerEntity player) {
                player.teleport(destination, destinationX, destinationY, destinationZ, Set.of(), destinationYaw, destinationPitch);
            } else if (source == destination) {
                candidate.refreshPositionAndAngles(destinationX, destinationY, destinationZ, destinationYaw, destinationPitch);
            } else {
                Entity moved = candidate.moveToWorld(destination);
                if (moved != null) moved.refreshPositionAndAngles(destinationX, destinationY, destinationZ, destinationYaw, destinationPitch);
            }
            // Passing through consumes the gate, but must not layer the close voice over the travel sound.
            discard();
            return;
        }
    }

    private void spawnRimParticles(ServerWorld world) {
        Vec3d normal = getRotationVec(1.0F).normalize();
        Vec3d right = new Vec3d(-normal.z, 0.0D, normal.x).normalize();
        double angle = world.random.nextDouble() * Math.PI * 2.0D;
        double side = Math.cos(angle) * 0.72D;
        double height = 0.12D + (Math.sin(angle) * 0.5D + 0.5D) * 2.10D;
        double x = getX() + right.x * side + normal.x * 0.035D;
        double z = getZ() + right.z * side + normal.z * 0.035D;
        world.spawnParticles(ParticleTypes.PORTAL, x, getY() + height, z, 2, 0.04D, 0.04D, 0.04D, 0.02D);
        if (lifeTicks % 3 == 0) {
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, x, getY() + height, z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        if (lifeTicks % 5 == 0) {
            world.spawnParticles(ParticleTypes.END_ROD, getX(), getY() + 1.15D, getZ(), 1, 0.28D, 0.72D, 0.06D, 0.005D);
        }
    }

    @Override
    public boolean isCollidable() { return false; }

    @Override
    public boolean isPushable() { return false; }
}
