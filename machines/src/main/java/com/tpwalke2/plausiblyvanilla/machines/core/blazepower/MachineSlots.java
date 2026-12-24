package com.tpwalke2.plausiblyvanilla.machines.core.blazepower;

import java.util.stream.IntStream;

/**
 * Slot layout shared by every Machine, in order: inputs, one fuel slot, outputs, tools. Hopper sides
 * follow the furnace: top feeds inputs, sides feed fuel, bottom drains outputs, then the fuel slot
 * (only items no longer fuel). No face reaches the tool slots; a Machine that wants its tool
 * hopper-fed says so itself.
 */
public record MachineSlots(int inputs, int outputs, int tools) {
    /** A block face as hoppers see it; every horizontal direction is a side. */
    public enum Face { TOP, SIDE, BOTTOM }

    public enum Kind { INPUT, FUEL, OUTPUT, TOOL }

    public MachineSlots {
        if (inputs < 0 || outputs < 0 || tools < 0) {
            throw new IllegalArgumentException("Slot counts must not be negative: " + inputs + "/" + outputs + "/" + tools);
        }
    }

    public int size() {
        return inputs + 1 + outputs + tools;
    }

    public int fuelSlot() {
        return inputs;
    }

    public int firstOutput() {
        return inputs + 1;
    }

    public int firstTool() {
        return firstOutput() + outputs;
    }

    public Kind kindOf(int slot) {
        if (slot < 0 || slot >= size()) {
            throw new IndexOutOfBoundsException("Slot " + slot + " outside 0.." + (size() - 1));
        }
        if (slot < fuelSlot()) {
            return Kind.INPUT;
        }
        if (slot == fuelSlot()) {
            return Kind.FUEL;
        }
        return slot < firstTool() ? Kind.OUTPUT : Kind.TOOL;
    }

    /** Slots a hopper on {@code face} can reach. A fresh array each call: callers may keep it. */
    public int[] forFace(Face face) {
        return switch (face) {
            case TOP -> IntStream.range(0, inputs).toArray();
            case SIDE -> new int[] {fuelSlot()};
            case BOTTOM -> IntStream.concat(IntStream.range(firstOutput(), firstTool()), IntStream.of(fuelSlot())).toArray();
        };
    }
}
