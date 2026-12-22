package dev.dkk.rickmorty.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

public class RiftStalkerEntity extends RiftHostileEntity {
    public RiftStalkerEntity(EntityType<? extends RiftStalkerEntity> type, World world) { super(type, world); }
    @Override public String getTextureName() { return "rift_stalker"; }
    @Override protected double getPursuitSpeed() { return 1.22D; }
}
