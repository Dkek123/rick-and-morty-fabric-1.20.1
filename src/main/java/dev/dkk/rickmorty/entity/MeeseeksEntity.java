package dev.dkk.rickmorty.entity;

import dev.dkk.rickmorty.network.ModNetworking;
import dev.dkk.rickmorty.sound.ModSounds;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.nbt.NbtElement;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

public class MeeseeksEntity extends PathAwareEntity {
    public enum Task { IDLE, WOOD, HARVEST, GUARD, ITEMS, ORE, TUNNEL, FOLLOW, FOOD, HEAL, DANCE }

    private UUID ownerUuid;
    private Task task = Task.IDLE;
    private int lifetimeTicks;
    private int idleScanTicks;
    private int actionCooldown;
    private int repathCooldown;
    private int scanCooldown;
    private int failedPathAttempts;
    private int stuckChecks;
    private Vec3d lastProgressPosition = Vec3d.ZERO;
    private BlockPos taskTarget;
    private BlockPos approachTarget;
    private final List<ItemStack> cargo = new ArrayList<>();
    private BlockPos miningTarget;
    private int miningProgress;
    private BlockPos tunnelNextPos;
    private Direction tunnelDirection;
    private int tunnelSegments;

    public MeeseeksEntity(EntityType<? extends PathAwareEntity> type, World world) { super(type, world); }

    @Override
    protected void initGoals() {
        this.goalSelector.add(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        this.goalSelector.add(9, new LookAroundGoal(this));
    }

    public void setOwner(UUID owner) { this.ownerUuid = owner; }
    public boolean isOwnedBy(PlayerEntity player) { return ownerUuid != null && ownerUuid.equals(player.getUuid()); }
    public Task getTask() { return task; }

    public void setTask(Task task) {
        this.task = task == null ? Task.IDLE : task;
        this.lifetimeTicks = 0;
        this.idleScanTicks = 0;
        this.actionCooldown = 0;
        this.repathCooldown = 0;
        this.scanCooldown = 0;
        this.failedPathAttempts = 0;
        this.stuckChecks = 0;
        this.taskTarget = null;
        this.approachTarget = null;
        if (miningTarget != null) getWorld().setBlockBreakingInfo(getId(), miningTarget, -1);
        miningTarget = null;
        miningProgress = 0;
        tunnelNextPos = null;
        tunnelDirection = null;
        tunnelSegments = 0;
        this.lastProgressPosition = getPos();
        this.getNavigation().stop();
        this.setTarget(null);
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand != Hand.MAIN_HAND) return ActionResult.PASS;
        if (!getWorld().isClient && player instanceof ServerPlayerEntity serverPlayer) {
            if (!isOwnedBy(player)) {
                player.sendMessage(Text.literal("§bЭтот Мисикс уже выполняет чужое желание."), true);
                return ActionResult.SUCCESS;
            }
            ServerPlayNetworking.send(serverPlayer, ModNetworking.OPEN_MEESEEKS_SCREEN,
                    net.fabricmc.fabric.api.networking.v1.PacketByteBufs.create().writeVarInt(getId()));
        }
        return ActionResult.success(getWorld().isClient);
    }

    @Override
    public void tick() {
        super.tick();
        if (getWorld().isClient || !(getWorld() instanceof ServerWorld world)) return;

        lifetimeTicks++;
        if (lifetimeTicks >= 2400) {
            finishTask(world, "Two minutes! I did everything I could!");
            return;
        }
        if (actionCooldown > 0) actionCooldown--;
        if (repathCooldown > 0) repathCooldown--;
        if (scanCooldown > 0) scanCooldown--;
        if (task == Task.IDLE) return;

        ServerPlayerEntity owner = ownerUuid == null ? null : world.getServer().getPlayerManager().getPlayer(ownerUuid);
        if (owner == null || !owner.isAlive() || owner.getWorld() != world) {
            finishTask(world, "I lost my person! Goodbye!");
            return;
        }

        switch (task) {
            case WOOD -> doBlockTask(world, owner, 15, state -> state.isIn(BlockTags.LOGS), false);
            case HARVEST -> doBlockTask(world, owner, 15, state -> state.getBlock() instanceof CropBlock crop
                    && crop.getAge(state) >= crop.getMaxAge(), true);
            case ORE -> doBlockTask(world, owner, 10, this::isOre, false);
            case TUNNEL -> doTunnelTask(world, owner);
            case GUARD -> doGuardTask(owner);
            case ITEMS -> doItemTask(world, owner, false);
            case FOOD -> doItemTask(world, owner, true);
            case FOLLOW -> doFollowTask(owner);
            case HEAL -> doHealTask(owner, world);
            case DANCE -> doDanceTask(world);
            default -> { }
        }
    }

    private void doBlockTask(ServerWorld world, ServerPlayerEntity owner, int radius,
                             Predicate<BlockState> predicate, boolean replant) {
        if (deliverCargo(owner) || actionCooldown > 0) return;

        if (taskTarget != null && (!world.isChunkLoaded(taskTarget) || !predicate.test(world.getBlockState(taskTarget)))) {
            clearTaskTarget();
        }

        if (taskTarget == null) {
            if (scanCooldown > 0) return;
            BlockPos found = findReachableBlock(world, radius, predicate);
            if (found == null) {
                idleScanTicks += 20;
                scanCooldown = 20;
                if (idleScanTicks > 100) finishTask(world, "No more work around here!");
                return;
            }
            idleScanTicks = 0;
            taskTarget = found;
            approachTarget = findApproachPosition(world, found);
            failedPathAttempts = 0;
            stuckChecks = 0;
            lastProgressPosition = getPos();
        }

        if (approachTarget == null) {
            clearTaskTarget();
            return;
        }

        double approachDistance = squaredDistanceTo(approachTarget.getX() + 0.5D,
                approachTarget.getY(), approachTarget.getZ() + 0.5D);
        if (approachDistance > 2.6D) {
            if (repathCooldown <= 0 || getNavigation().isIdle()) {
                boolean started = getNavigation().startMovingTo(approachTarget.getX() + 0.5D,
                        approachTarget.getY(), approachTarget.getZ() + 0.5D, 1.18D);
                repathCooldown = 18;
                if (!started && ++failedPathAttempts >= 3) clearTaskTarget();
            }
            monitorProgress();
            return;
        }

        double blockDistance = squaredDistanceTo(taskTarget.getX() + 0.5D,
                taskTarget.getY() + 0.5D, taskTarget.getZ() + 0.5D);
        if (blockDistance > 25.0D) {
            clearTaskTarget();
            return;
        }

        BlockPos target = taskTarget.toImmutable();
        BlockState state = world.getBlockState(target);
        if (!predicate.test(state)) {
            clearTaskTarget();
            return;
        }
        float hardness = state.getBlock().getHardness(state, world, target);
        int workTicks = Math.max(12, Math.min(42, 16 + (int) (Math.max(0.0F, hardness) * 7.0F)));
        if (!mineBlock(world, target, workTicks)) return;

        if (replant && state.getBlock() instanceof CropBlock crop) {
            world.setBlockState(target, crop.getDefaultState(), 3);
        }
        getNavigation().stop();
        clearTaskTarget();
        actionCooldown = 8;
    }

    /** Pick up the block drops immediately so harvesting/mining commands really deliver loot. */
    /** Shows vanilla block-crack stages so mining is a visible action, not an instant delete. */
    private boolean mineBlock(ServerWorld world, BlockPos pos, int requiredTicks) {
        BlockState state = world.getBlockState(pos);
        if (state.isAir()) {
            if (miningTarget != null) world.setBlockBreakingInfo(getId(), miningTarget, -1);
            miningTarget = null;
            miningProgress = 0;
            return true;
        }
        if (miningTarget == null || !miningTarget.equals(pos)) {
            if (miningTarget != null) world.setBlockBreakingInfo(getId(), miningTarget, -1);
            miningTarget = pos.toImmutable();
            miningProgress = 0;
        }
        miningProgress++;
        int stage = Math.min(9, (miningProgress * 10) / Math.max(1, requiredTicks));
        world.setBlockBreakingInfo(getId(), pos, stage);
        if (miningProgress < requiredTicks) return false;

        world.setBlockBreakingInfo(getId(), pos, -1);
        world.breakBlock(pos, true, this);
        collectDropsAt(world, pos);
        miningTarget = null;
        miningProgress = 0;
        return true;
    }

    /** Digs a safe 1×2 tunnel in the owner's facing direction, one block at a time. */
    private void doTunnelTask(ServerWorld world, ServerPlayerEntity owner) {
        if (tunnelDirection == null) tunnelDirection = owner.getHorizontalFacing();
        if (tunnelSegments >= 10) {
            finishTask(world, "Tunnel complete. Ten blocks of questionable engineering!");
            return;
        }
        if (tunnelNextPos == null) tunnelNextPos = getBlockPos().offset(tunnelDirection);
        BlockPos floor = tunnelNextPos.down();
        if (!world.getBlockState(floor).isSolidBlock(world, floor)) {
            finishTask(world, "I refuse to dig into a bottomless pit!");
            return;
        }

        for (BlockPos pos : new BlockPos[]{tunnelNextPos, tunnelNextPos.up()}) {
            BlockState state = world.getBlockState(pos);
            if (state.isAir()) continue;
            float hardness = state.getBlock().getHardness(state, world, pos);
            if (world.getBlockEntity(pos) != null || hardness < 0.0F || hardness > 4.0F
                    || state.isOf(net.minecraft.block.Blocks.WATER)
                    || state.isOf(net.minecraft.block.Blocks.LAVA)) {
                finishTask(world, "That wall is unsafe. Pick another direction!");
                return;
            }
            int workTicks = Math.max(10, Math.min(36, 12 + (int) (hardness * 6.0F)));
            if (!mineBlock(world, pos, workTicks)) return;
        }

        double distance = squaredDistanceTo(tunnelNextPos.getX() + 0.5D,
                tunnelNextPos.getY(), tunnelNextPos.getZ() + 0.5D);
        if (distance > 0.45D) {
            if (repathCooldown <= 0 || getNavigation().isIdle()) {
                getNavigation().startMovingTo(tunnelNextPos.getX() + 0.5D,
                        tunnelNextPos.getY(), tunnelNextPos.getZ() + 0.5D, 1.05D);
                repathCooldown = 8;
            }
            monitorProgress();
            return;
        }
        getNavigation().stop();
        tunnelSegments++;
        tunnelNextPos = null;
        repathCooldown = 0;
    }

    private void collectDropsAt(ServerWorld world, BlockPos brokenPos) {
        Box dropArea = new Box(brokenPos).expand(1.15D);
        for (ItemEntity drop : world.getEntitiesByClass(ItemEntity.class, dropArea,
                item -> item.isAlive() && !item.getStack().isEmpty())) {
            cargo.add(drop.getStack().copy());
            drop.discard();
        }
    }

    private BlockPos findReachableBlock(ServerWorld world, int radius, Predicate<BlockState> predicate) {
        BlockPos origin = getBlockPos();
        List<BlockPos> candidates = new ArrayList<>();
        for (BlockPos pos : BlockPos.iterateOutwards(origin, radius, Math.min(7, radius / 2), radius)) {
            if (!world.isChunkLoaded(pos)) continue;
            if (predicate.test(world.getBlockState(pos))) candidates.add(pos.toImmutable());
        }
        candidates.sort(Comparator.comparingDouble(pos -> pos.getSquaredDistance(origin)));
        int checks = Math.min(36, candidates.size());
        BlockPos best = null;
        double bestScore = Double.MAX_VALUE;
        for (int i = 0; i < checks; i++) {
            BlockPos candidate = candidates.get(i);
            BlockPos approach = findApproachPosition(world, candidate);
            if (approach == null || approach.getSquaredDistance(candidate) > 25.0D) continue;
            Path path = getNavigation().findPathTo(approach, 0);
            if (path == null) continue;
            double score = candidate.getSquaredDistance(origin) + path.getLength() * 1.5D;
            if (score < bestScore) {
                bestScore = score;
                best = candidate;
            }
        }
        return best;
    }

    /** Choose an AIR block beside the work target, never a path destination inside the tree/ore/crop. */
    private BlockPos findApproachPosition(ServerWorld world, BlockPos target) {
        int standY = target.getY() > getBlockY() + 1 ? getBlockY() : target.getY();
        BlockPos best = null;
        int bestLength = Integer.MAX_VALUE;
        for (Direction direction : Direction.Type.HORIZONTAL) {
            BlockPos feet = new BlockPos(target.getX() + direction.getOffsetX(), standY,
                    target.getZ() + direction.getOffsetZ());
            BlockPos head = feet.up();
            BlockPos support = feet.down();
            if (!world.getBlockState(feet).getCollisionShape(world, feet).isEmpty()) continue;
            if (!world.getBlockState(head).getCollisionShape(world, head).isEmpty()) continue;
            if (!world.getBlockState(support).isSolidBlock(world, support)) continue;
            Path path = getNavigation().findPathTo(feet, 0);
            if (path == null) continue;
            if (path.getLength() < bestLength) {
                bestLength = path.getLength();
                best = feet.toImmutable();
            }
        }
        return best;
    }

    private void monitorProgress() {
        if (lifetimeTicks % 30 != 0) return;
        if (getPos().squaredDistanceTo(lastProgressPosition) < 0.04D && !getNavigation().isIdle()) {
            stuckChecks++;
        } else {
            stuckChecks = 0;
        }
        lastProgressPosition = getPos();
        if (stuckChecks >= 3) {
            getNavigation().stop();
            clearTaskTarget();
        }
    }

    private void clearTaskTarget() {
        if (miningTarget != null) getWorld().setBlockBreakingInfo(getId(), miningTarget, -1);
        miningTarget = null;
        miningProgress = 0;
        taskTarget = null;
        approachTarget = null;
        repathCooldown = 0;
        scanCooldown = 20;
        failedPathAttempts = 0;
        stuckChecks = 0;
    }

    private boolean isOre(BlockState state) {
        return state.isIn(BlockTags.COAL_ORES) || state.isIn(BlockTags.COPPER_ORES)
                || state.isIn(BlockTags.IRON_ORES) || state.isIn(BlockTags.GOLD_ORES)
                || state.isIn(BlockTags.REDSTONE_ORES) || state.isIn(BlockTags.LAPIS_ORES)
                || state.isIn(BlockTags.DIAMOND_ORES) || state.isIn(BlockTags.EMERALD_ORES);
    }

    private void doGuardTask(ServerPlayerEntity owner) {
        if (getTarget() == null || !getTarget().isAlive()) {
            HostileEntity hostile = getWorld().getEntitiesByClass(HostileEntity.class,
                    new Box(owner.getBlockPos()).expand(14.0D), Entity::isAlive)
                    .stream().min(Comparator.comparingDouble(owner::squaredDistanceTo)).orElse(null);
            if (hostile != null) setTarget(hostile);
        }
        if (getTarget() == null) doFollowTask(owner);
    }

    private void doFollowTask(ServerPlayerEntity owner) {
        if (squaredDistanceTo(owner) > 9.0D) {
            if (repathCooldown <= 0 || getNavigation().isIdle()) {
                getNavigation().startMovingTo(owner, 1.18D);
                repathCooldown = 12;
            }
        } else if (getNavigation().isFollowingPath()) {
            getNavigation().stop();
        }
    }

    private void doItemTask(ServerWorld world, ServerPlayerEntity owner, boolean foodOnly) {
        if (deliverCargo(owner) || actionCooldown > 0 || scanCooldown > 0) return;
        ItemEntity item = world.getEntitiesByClass(ItemEntity.class, new Box(getBlockPos()).expand(15.0D),
                        entity -> entity.isAlive() && !entity.getStack().isEmpty()
                                && (!foodOnly || entity.getStack().getItem().getFoodComponent() != null))
                .stream().min(Comparator.comparingDouble(this::squaredDistanceTo)).orElse(null);
        if (item == null) {
            idleScanTicks += 20;
            scanCooldown = 20;
            if (idleScanTicks > 100) finishTask(world, foodOnly ? "No snacks left!" : "Nothing else to pick up!");
            return;
        }
        idleScanTicks = 0;
        if (squaredDistanceTo(item) < 2.4D) {
            cargo.add(item.getStack().copy());
            item.discard();
            getNavigation().startMovingTo(owner, 1.2D);
        } else if (repathCooldown <= 0 || getNavigation().isIdle()) {
            getNavigation().startMovingTo(item, 1.15D);
            repathCooldown = 15;
            scanCooldown = 10;
            monitorProgress();
        }
    }

    private boolean deliverCargo(ServerPlayerEntity owner) {
        if (cargo.isEmpty()) return false;
        if (squaredDistanceTo(owner) > 9.0D) {
            if (repathCooldown <= 0 || getNavigation().isIdle()) {
                getNavigation().startMovingTo(owner, 1.2D);
                repathCooldown = 12;
            }
            return true;
        }
        for (ItemStack stack : cargo) {
            ItemStack copy = stack.copy();
            if (!owner.getInventory().insertStack(copy)) owner.dropItem(copy, false);
        }
        cargo.clear();
        getNavigation().stop();
        actionCooldown = 12;
        return true;
    }

    private void doHealTask(ServerPlayerEntity owner, ServerWorld world) {
        owner.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 20 * 12, 1));
        owner.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 20 * 20, 0));
        owner.addStatusEffect(new StatusEffectInstance(StatusEffects.SATURATION, 20 * 2, 0));
        world.spawnParticles(ParticleTypes.HEART, owner.getX(), owner.getY() + 1.0D, owner.getZ(),
                12, 0.5D, 0.7D, 0.5D, 0.02D);
        finishTask(world, "You're all patched up!");
    }

    private void doDanceTask(ServerWorld world) {
        if (lifetimeTicks % 8 == 0) {
            swingHand(Hand.MAIN_HAND);
            world.spawnParticles(ParticleTypes.NOTE, getX(), getY() + 1.3D, getZ(), 3, 0.35D, 0.45D, 0.35D, 0.0D);
            world.spawnParticles(ParticleTypes.HAPPY_VILLAGER, getX(), getY() + 0.9D, getZ(), 2, 0.3D, 0.6D, 0.3D, 0.01D);
            setYaw(getYaw() + 24.0F);
        }
        if (lifetimeTicks >= 240) finishTask(world, "That was a great dance! You are welcome!");
    }

    private void finishTask(ServerWorld world, String line) {
        if (ownerUuid != null) {
            ServerPlayerEntity owner = world.getServer().getPlayerManager().getPlayer(ownerUuid);
            if (owner != null) owner.sendMessage(Text.literal("§b" + line), false);
        }
        world.spawnParticles(ParticleTypes.CLOUD, getX(), getY() + 0.8D, getZ(), 28, 0.4D, 0.7D, 0.4D, 0.03D);
        world.spawnParticles(ParticleTypes.END_ROD, getX(), getY() + 1.0D, getZ(), 12, 0.3D, 0.6D, 0.3D, 0.02D);
        playSound(ModSounds.MEESEEKS_FINISH, 1.0F, 1.0F);
        discard();
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        if (ownerUuid != null) nbt.putUuid("Owner", ownerUuid);
        nbt.putString("Task", task.name());
        nbt.putInt("Lifetime", lifetimeTicks);
        NbtList savedCargo = new NbtList();
        for (ItemStack stack : cargo) {
            if (!stack.isEmpty()) savedCargo.add(stack.writeNbt(new NbtCompound()));
        }
        nbt.put("Cargo", savedCargo);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        if (nbt.containsUuid("Owner")) ownerUuid = nbt.getUuid("Owner");
        try { task = Task.valueOf(nbt.getString("Task")); }
        catch (IllegalArgumentException ignored) { task = Task.IDLE; }
        lifetimeTicks = nbt.getInt("Lifetime");
        cargo.clear();
        NbtList savedCargo = nbt.getList("Cargo", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < savedCargo.size(); i++) {
            ItemStack stack = ItemStack.fromNbt(savedCargo.getCompound(i));
            if (!stack.isEmpty()) cargo.add(stack);
        }
    }
}
