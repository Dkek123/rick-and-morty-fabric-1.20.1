package dev.dkk.rickmorty.entity;

import dev.dkk.rickmorty.network.ModNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;

import java.util.Comparator;
import java.util.UUID;
import java.util.ArrayList;
import java.util.List;

public class MeeseeksEntity extends PathAwareEntity {
    public enum Task { IDLE, WOOD, HARVEST, GUARD, ITEMS }

    private UUID ownerUuid;
    private Task task = Task.IDLE;
    private int lifetimeTicks;
    private int idleScanTicks;
    private int actionCooldown;
    private final List<ItemStack> cargo = new ArrayList<>();

    public MeeseeksEntity(EntityType<? extends PathAwareEntity> type, World world) { super(type, world); }

    @Override
    protected void initGoals() {
        this.goalSelector.add(7, new WanderAroundFarGoal(this, 0.8D));
        this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.add(9, new LookAroundGoal(this));
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.15D, false));
    }

    public void setOwner(UUID owner) { this.ownerUuid = owner; }
    public boolean isOwnedBy(PlayerEntity player) { return ownerUuid != null && ownerUuid.equals(player.getUuid()); }
    public Task getTask() { return task; }

    public void setTask(Task task) {
        this.task = task == null ? Task.IDLE : task;
        this.lifetimeTicks = 0;
        this.idleScanTicks = 0;
        this.actionCooldown = 0;
        this.getNavigation().stop();
        this.setTarget(null);
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!getWorld().isClient && player instanceof ServerPlayerEntity serverPlayer) {
            ServerPlayNetworking.send(serverPlayer, ModNetworking.OPEN_MEESEEKS_SCREEN,
                    net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create().writeVarInt(getId()));
        }
        return ActionResult.success(getWorld().isClient);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !(getWorld() instanceof ServerWorld world) || task == Task.IDLE) return;
        lifetimeTicks++;
        if (lifetimeTicks >= 2400) { finishTask(world); return; }
        if (actionCooldown > 0) actionCooldown--;

        ServerPlayerEntity owner = ownerUuid == null ? null : world.getServer().getPlayerManager().getPlayer(ownerUuid);
        if (owner == null || !owner.isAlive()) { finishTask(world); return; }

        switch (task) {
            case WOOD -> doWoodTask(world, owner);
            case HARVEST -> doHarvestTask(world, owner);
            case GUARD -> doGuardTask(owner);
            case ITEMS -> doItemTask(world, owner);
            default -> { }
        }
    }

    private void doWoodTask(ServerWorld world, ServerPlayerEntity owner) {
        if (deliverCargo(owner)) return;
        ItemEntity dropped = nearestItem(world);
        if (dropped != null) { collectOrApproach(dropped, owner); return; }
        if (actionCooldown > 0) return;
        BlockPos target = findBlock(world, 15, p -> world.getBlockState(p).isIn(BlockTags.LOGS));
        if (target == null) { idleScanTicks++; if (idleScanTicks > 80) finishTask(world); return; }
        idleScanTicks = 0;
        getNavigation().startMovingTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.1D);
        if (squaredDistanceTo(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5) < 4.0D) {
            world.breakBlock(target, true, this);
            actionCooldown = 12;
        }
    }

    private void doHarvestTask(ServerWorld world, ServerPlayerEntity owner) {
        if (deliverCargo(owner)) return;
        ItemEntity dropped = nearestItem(world);
        if (dropped != null) { collectOrApproach(dropped, owner); return; }
        if (actionCooldown > 0) return;
        BlockPos target = findBlock(world, 15, p -> {
            BlockState state = world.getBlockState(p);
            return state.getBlock() instanceof CropBlock crop && crop.getAge(state) >= crop.getMaxAge();
        });
        if (target == null) { idleScanTicks++; if (idleScanTicks > 80) finishTask(world); return; }
        idleScanTicks = 0;
        getNavigation().startMovingTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.1D);
        if (squaredDistanceTo(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5) < 4.0D) {
            BlockState cropState = world.getBlockState(target);
            if (cropState.getBlock() instanceof CropBlock crop) {
                world.breakBlock(target, true, this);
                world.setBlockState(target, crop.getDefaultState(), 3);
                actionCooldown = 16;
            }
        }
    }

    private void doGuardTask(ServerPlayerEntity owner) {
        if (getTarget() == null || !getTarget().isAlive()) {
            HostileEntity hostile = getWorld().getEntitiesByClass(HostileEntity.class,
                    new Box(owner.getBlockPos()).expand(12.0D), Entity::isAlive)
                    .stream().min(Comparator.comparingDouble(owner::squaredDistanceTo)).orElse(null);
            if (hostile != null) setTarget(hostile);
        }
        if (getTarget() == null) {
            if (squaredDistanceTo(owner) > 9.0D) getNavigation().startMovingTo(owner, 1.1D);
            else getNavigation().stop();
        }
    }

    private void doItemTask(ServerWorld world, ServerPlayerEntity owner) {
        if (deliverCargo(owner)) return;
        ItemEntity item = world.getEntitiesByClass(ItemEntity.class, new Box(getBlockPos()).expand(15.0D), Entity::isAlive)
                .stream().min(Comparator.comparingDouble(this::squaredDistanceTo)).orElse(null);
        if (item == null) { idleScanTicks++; if (idleScanTicks > 100) finishTask(world); return; }
        idleScanTicks = 0;
        if (squaredDistanceTo(item) < 2.25D) {
            cargo.add(item.getStack().copy());
            item.discard();
            getNavigation().startMovingTo(owner, 1.15D);
        } else {
            getNavigation().startMovingTo(item, 1.15D);
        }
    }

    private ItemEntity nearestItem(ServerWorld world) {
        return world.getEntitiesByClass(ItemEntity.class, new Box(getBlockPos()).expand(3.0D), Entity::isAlive)
                .stream().min(Comparator.comparingDouble(this::squaredDistanceTo)).orElse(null);
    }

    private void collectOrApproach(ItemEntity item, ServerPlayerEntity owner) {
        if (squaredDistanceTo(item) < 2.25D) {
            cargo.add(item.getStack().copy());
            item.discard();
            getNavigation().startMovingTo(owner, 1.15D);
        } else getNavigation().startMovingTo(item, 1.15D);
    }

    private boolean deliverCargo(ServerPlayerEntity owner) {
        if (cargo.isEmpty()) return false;
        if (squaredDistanceTo(owner) > 9.0D) {
            getNavigation().startMovingTo(owner, 1.15D);
            return true;
        }
        for (ItemStack stack : cargo) {
            ItemStack copy = stack.copy();
            if (!owner.getInventory().insertStack(copy)) owner.dropItem(copy, false);
        }
        cargo.clear();
        actionCooldown = 8;
        return true;
    }

    private BlockPos findBlock(ServerWorld world, int radius, java.util.function.Predicate<BlockPos> predicate) {
        BlockPos origin = getBlockPos();
        BlockPos best = null;
        double bestDistance = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.iterateOutwards(origin, radius, radius / 2, radius)) {
            if (!world.isChunkLoaded(pos)) continue;
            if (predicate.test(pos)) {
                double d = pos.getSquaredDistance(origin);
                if (d < bestDistance) { bestDistance = d; best = pos.toImmutable(); }
            }
        }
        return best;
    }

    private void finishTask(ServerWorld world) {
        if (ownerUuid != null) {
            ServerPlayerEntity owner = world.getServer().getPlayerManager().getPlayer(ownerUuid);
            if (owner != null) owner.sendMessage(Text.literal("§bЯ Мистер Мисикс! Всё готово!"), false);
        }
        world.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 0.8D, getZ(), 24, 0.35D, 0.6D, 0.35D, 0.03D);
        world.playSound(null, getBlockPos(), SoundEvents.ENTITY_GENERIC_EXTINGUISH_FIRE, SoundCategory.NEUTRAL, 0.8F, 1.4F);
        discard();
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (ownerUuid != null) nbt.putUuid("Owner", ownerUuid);
        nbt.putString("Task", task.name());
        nbt.putInt("Lifetime", lifetimeTicks);
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.containsUuid("Owner")) ownerUuid = nbt.getUuid("Owner");
        try { task = Task.valueOf(nbt.getString("Task")); } catch (IllegalArgumentException ignored) { task = Task.IDLE; }
        lifetimeTicks = nbt.getInt("Lifetime");
    }
}
