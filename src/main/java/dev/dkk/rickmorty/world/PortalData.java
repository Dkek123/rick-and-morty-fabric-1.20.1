package dev.dkk.rickmorty.world;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.PersistentState;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PortalData extends PersistentState {
    private static final String STORAGE_ID = "rick_and_morty_portal_points";
    private static final int MAX_POINTS = 12;
    private final Map<UUID, List<PortalPoint>> points = new HashMap<>();
    private final Map<UUID, Integer> selected = new HashMap<>();

    public record PortalPoint(String name, String dimension, double x, double y, double z, float yaw, float pitch) {}

    public static PortalData get(MinecraftServer server) {
        ServerWorld overworld = server.getOverworld();
        return overworld.getPersistentStateManager().getOrCreate(PortalData::fromNbt, PortalData::new, STORAGE_ID);
    }

    private static PortalData fromNbt(NbtCompound nbt) {
        PortalData data = new PortalData();
        NbtList list = nbt.getList("Points", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < list.size(); i++) {
            NbtCompound entry = list.getCompound(i);
            if (!entry.containsUuid("Owner")) continue;
            UUID owner = entry.getUuid("Owner");
            data.points.computeIfAbsent(owner, ignored -> new ArrayList<>()).add(new PortalPoint(
                    entry.getString("Name"), entry.getString("Dimension"), entry.getDouble("X"),
                    entry.getDouble("Y"), entry.getDouble("Z"), entry.getFloat("Yaw"), entry.getFloat("Pitch")));
        }
        NbtList selectedList = nbt.getList("Selected", NbtElement.COMPOUND_TYPE);
        for (int i = 0; i < selectedList.size(); i++) {
            NbtCompound entry = selectedList.getCompound(i);
            if (entry.containsUuid("Owner")) data.selected.put(entry.getUuid("Owner"), entry.getInt("Index"));
        }
        return data;
    }

    public void addCurrent(ServerPlayerEntity player, String name) {
        addPoint(player, name, player.getWorld().getRegistryKey().getValue().toString(),
                player.getX(), player.getY(), player.getZ(), player.getYaw(), player.getPitch());
    }

    public void addCoordinates(ServerPlayerEntity player, String name, String dimension,
                               double x, double y, double z) {
        addPoint(player, name, dimension, x, y, z, player.getYaw(), player.getPitch());
    }

    private void addPoint(ServerPlayerEntity player, String name, String dimension,
                          double x, double y, double z, float yaw, float pitch) {
        List<PortalPoint> list = points.computeIfAbsent(player.getUuid(), ignored -> new ArrayList<>());
        String safeName = name == null || name.isBlank() ? "Точка " + (list.size() + 1) : name.trim();
        if (safeName.length() > 28) safeName = safeName.substring(0, 28);
        if (list.size() >= MAX_POINTS) list.remove(0);
        list.add(new PortalPoint(safeName, dimension, x, y, z, yaw, pitch));
        selected.put(player.getUuid(), list.size() - 1);
        markDirty();
    }

    public List<PortalPoint> getPoints(UUID owner) {
        return List.copyOf(points.getOrDefault(owner, List.of()));
    }

    public PortalPoint getSelected(UUID owner) {
        List<PortalPoint> list = points.getOrDefault(owner, List.of());
        int index = selected.getOrDefault(owner, -1);
        return index >= 0 && index < list.size() ? list.get(index) : null;
    }

    public void select(UUID owner, int index) {
        List<PortalPoint> list = points.getOrDefault(owner, List.of());
        if (index >= 0 && index < list.size()) {
            selected.put(owner, index);
            markDirty();
        }
    }

    public void delete(UUID owner, int index) {
        List<PortalPoint> list = points.get(owner);
        if (list == null || index < 0 || index >= list.size()) return;
        list.remove(index);
        if (list.isEmpty()) points.remove(owner);
        int current = selected.getOrDefault(owner, -1);
        if (list.isEmpty()) selected.remove(owner);
        else if (current == index) selected.put(owner, Math.min(index, list.size() - 1));
        else if (current > index) selected.put(owner, current - 1);
        markDirty();
    }

    public PacketByteBuf toPacket(ServerPlayerEntity player) {
        PacketByteBuf buf = PacketByteBufs.create();
        List<PortalPoint> list = getPoints(player.getUuid());
        buf.writeVarInt(list.size());
        buf.writeVarInt(selected.getOrDefault(player.getUuid(), -1));
        for (PortalPoint point : list) {
            buf.writeString(point.name(), 64);
            buf.writeString(point.dimension(), 128);
            buf.writeDouble(point.x());
            buf.writeDouble(point.y());
            buf.writeDouble(point.z());
            buf.writeFloat(point.yaw());
            buf.writeFloat(point.pitch());
        }
        buf.writeString(player.getWorld().getRegistryKey().getValue().toString(), 128);
        buf.writeDouble(player.getX());
        buf.writeDouble(player.getY());
        buf.writeDouble(player.getZ());
        return buf;
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        NbtList list = new NbtList();
        for (Map.Entry<UUID, List<PortalPoint>> owner : points.entrySet()) {
            for (PortalPoint point : owner.getValue()) {
                NbtCompound entry = new NbtCompound();
                entry.putUuid("Owner", owner.getKey());
                entry.putString("Name", point.name());
                entry.putString("Dimension", point.dimension());
                entry.putDouble("X", point.x());
                entry.putDouble("Y", point.y());
                entry.putDouble("Z", point.z());
                entry.putFloat("Yaw", point.yaw());
                entry.putFloat("Pitch", point.pitch());
                list.add(entry);
            }
        }
        nbt.put("Points", list);
        NbtList selectedList = new NbtList();
        for (Map.Entry<UUID, Integer> entry : selected.entrySet()) {
            NbtCompound value = new NbtCompound();
            value.putUuid("Owner", entry.getKey());
            value.putInt("Index", entry.getValue());
            selectedList.add(value);
        }
        nbt.put("Selected", selectedList);
        return nbt;
    }
}
