package dev.dkk.rickmorty.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.world.World;

public class CronenbergBruteEntity extends RiftHostileEntity {
    public CronenbergBruteEntity(EntityType<? extends CronenbergBruteEntity> type, World world) { super(type, world); }
    @Override public String getTextureName() { return "cronenberg_brute"; }
    @Override public float getRenderScale() { return 1.48F; }
    @Override protected double getPursuitSpeed() { return 0.82D; }
}
