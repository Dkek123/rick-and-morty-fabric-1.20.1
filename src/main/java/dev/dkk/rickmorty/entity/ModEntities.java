package dev.dkk.rickmorty.entity;

import dev.dkk.rickmorty.registry.ModIds;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModEntities {
    public static final EntityType<MeeseeksEntity> MEESEEKS = Registry.register(
            Registries.ENTITY_TYPE,
            ModIds.id("meeseeks"),
            EntityType.Builder.<MeeseeksEntity>create(MeeseeksEntity::new, SpawnGroup.CREATURE)
                    .setDimensions(0.6F, 1.95F)
                    .maxTrackingRange(64)
                    .trackingTickInterval(2)
                    .build("meeseeks")
    );

    public static final EntityType<PortalGateEntity> PORTAL_GATE = Registry.register(
            Registries.ENTITY_TYPE,
            ModIds.id("portal_gate"),
            EntityType.Builder.<PortalGateEntity>create(PortalGateEntity::new, SpawnGroup.MISC)
                    .setDimensions(1.55F, 2.4F)
                    .maxTrackingRange(64)
                    .trackingTickInterval(1)
                    .build("portal_gate")
    );

    public static final EntityType<ButterRobotEntity> BUTTER_ROBOT = Registry.register(
            Registries.ENTITY_TYPE,
            ModIds.id("butter_robot"),
            EntityType.Builder.<ButterRobotEntity>create(ButterRobotEntity::new, SpawnGroup.CREATURE)
                    .setDimensions(0.42F, 0.72F)
                    .maxTrackingRange(48)
                    .trackingTickInterval(2)
                    .build("butter_robot")
    );

    private ModEntities() {}

    public static DefaultAttributeContainer.Builder createMeeseeksAttributes() {
        return MeeseeksEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.34D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0D)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.25D);
    }

    public static void register() { }
}
