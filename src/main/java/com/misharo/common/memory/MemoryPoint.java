package com.misharo.common.memory;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;

/**
 * A single remembered location: a type, a position, and the dimension it belongs to.
 */
public record MemoryPoint(MemoryType type, BlockPos pos, String dimension) {

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Type", type.name());
        tag.put("Pos", NbtUtils.writeBlockPos(pos));
        tag.putString("Dim", dimension);
        return tag;
    }

    public static MemoryPoint load(CompoundTag tag) {
        MemoryType type;
        try {
            type = MemoryType.valueOf(tag.getString("Type"));
        } catch (IllegalArgumentException e) {
            type = MemoryType.STRUCTURE;
        }
        return new MemoryPoint(type, NbtUtils.readBlockPos(tag.getCompound("Pos")), tag.getString("Dim"));
    }
}
