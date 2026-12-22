package dev.dkk.rickmorty.entity;

import dev.dkk.rickmorty.item.ModItems;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/** Shared hostile behaviour for the creatures native to the rift dimensions. */
public abstract class RiftHostileEntity extends PathAwareEntity {
    protected RiftHostileEntity(EntityType<? extends RiftHostileEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createRiftAttributes(
            double health, double speed, double damage, double followRange) {
        return createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, health)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, speed)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, damage)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, followRange)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.18D);
    }

    @Override
    protected void initGoals() {
        goalSelector.add(1, new SwimGoal(this));
        goalSelector.add(2, new MeleeAttackGoal(this, getPursuitSpeed(), true));
        goalSelector.add(6, new WanderAroundFarGoal(this, 0.78D));
        goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
        goalSelector.add(8, new LookAroundGoal(this));
        targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    protected double getPursuitSpeed() { return 1.0D; }
    public abstract String getTextureName();
    public float getRenderScale() { return 1.0F; }

    @Override
    protected void dropLoot(DamageSource source, boolean causedByPlayer) {
        super.dropLoot(source, causedByPlayer);
        if (causedByPlayer && random.nextFloat() < 0.42F) {
            dropStack(new ItemStack(ModItems.RIFT_CORE));
        }
    }
}
