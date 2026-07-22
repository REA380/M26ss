package com.misharo.common.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores everything Mi-Sharo remembers about the world (Chapter 10 — نظام الذاكرة العالمية).
 * Single-slot memories (home, bed, death) overwrite; multi-slot ones (villages, structures) append.
 */
public class MemoryBank {

    private final List<MemoryPoint> points = new ArrayList<>();

    public List<MemoryPoint> all() {
        return List.copyOf(points);
    }

    /** Overwrites the single remembered location of a unique type. */
    public void setUnique(MemoryType type, BlockPos pos, String dimension) {
        points.removeIf(p -> p.type() == type);
        points.add(new MemoryPoint(type, pos, dimension));
    }

    /** Appends a location, avoiding near-duplicates of the same type. */
    public void add(MemoryType type, BlockPos pos, String dimension) {
        for (MemoryPoint p : points) {
            if (p.type() == type && p.dimension().equals(dimension) && p.pos().closerThan(pos, 8.0D)) {
                return;
            }
        }
        points.add(new MemoryPoint(type, pos, dimension));
    }

    @Nullable
    public BlockPos get(MemoryType type) {
        for (MemoryPoint p : points) {
            if (p.type() == type) {
                return p.pos();
            }
        }
        return null;
    }

    public void clear() {
        points.clear();
    }

    public ListTag save() {
        ListTag list = new ListTag();
        for (MemoryPoint p : points) {
            list.add(p.save());
        }
        return list;
    }

    public void load(ListTag list) {
        points.clear();
        for (Tag t : list) {
            if (t instanceof CompoundTag ct) {
                points.add(MemoryPoint.load(ct));
            }
        }
    }
}
