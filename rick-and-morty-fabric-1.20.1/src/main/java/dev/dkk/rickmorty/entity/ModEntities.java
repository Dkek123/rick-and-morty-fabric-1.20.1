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

    private ModEntities() {}

    public static DefaultAttributeContainer.Builder createMeeseeksAttributes() {
        return MeeseeksEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 24.0D)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.32D)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0D)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 3.0D);
    }

    public static void register() { }
}
