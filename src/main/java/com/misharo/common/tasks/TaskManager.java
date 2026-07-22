package com.misharo.common.tasks;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Holds the current task plus a re-orderable queue (Chapter 5 — نظام قائمة الانتظار).
 * The AI decision engine reads {@link #getCurrent()} to pick behaviour and advances the queue when a
 * task finishes.
 */
public class TaskManager {

    private TaskType current = TaskType.FOLLOW;
    private final Deque<TaskType> queue = new ArrayDeque<>();

    public TaskType getCurrent() {
        return current;
    }

    public void setCurrent(TaskType task) {
        this.current = task == null ? TaskType.IDLE : task;
    }

    public void enqueue(TaskType task) {
        if (task != null) {
            queue.addLast(task);
        }
    }

    public List<TaskType> getQueue() {
        return new ArrayList<>(queue);
    }

    public void clearQueue() {
        queue.clear();
    }

    /** Advances to the next queued task, or falls back to FOLLOW when the queue is empty. */
    public TaskType advance() {
        current = queue.isEmpty() ? TaskType.FOLLOW : queue.pollFirst();
        return current;
    }

    public boolean hasQueued() {
        return !queue.isEmpty();
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("Current", current.name());
        ListTag list = new ListTag();
        for (TaskType t : queue) {
            list.add(StringTag.valueOf(t.name()));
        }
        tag.put("Queue", list);
        return tag;
    }

    public void load(CompoundTag tag) {
        current = parse(tag.getString("Current"));
        queue.clear();
        ListTag list = tag.getList("Queue", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            queue.addLast(parse(list.getString(i)));
        }
    }

    private static TaskType parse(String name) {
        try {
            return TaskType.valueOf(name);
        } catch (IllegalArgumentException e) {
            return TaskType.FOLLOW;
        }
    }
}
