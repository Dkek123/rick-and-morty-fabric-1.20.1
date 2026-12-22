package dev.dkk.rickmorty.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

public class VoidLeechEntity extends RiftHostileEntity {
    public VoidLeechEntity(EntityType<? extends VoidLeechEntity> type, World world) { super(type, world); }
    @Override public String getTextureName() { return "void_leech"; }
    @Override public float getRenderScale() { return 0.76F; }
    @Override protected double getPursuitSpeed() { return 1.42D; }
}
