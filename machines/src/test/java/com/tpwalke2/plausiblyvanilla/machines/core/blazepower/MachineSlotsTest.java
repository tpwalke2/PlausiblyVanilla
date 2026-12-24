package com.tpwalke2.plausiblyvanilla.machines.core.blazepower;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class MachineSlotsTest {
    // Two inputs, one output, one tool: like a grinder with a gear slot.
    private final MachineSlots slots = new MachineSlots(2, 1, 1);

    @Test
    void topFeedsInputsSidesFeedFuelBottomDrainsOutputsThenFuel() {
        assertArrayEquals(new int[] {0, 1}, slots.forFace(MachineSlots.Face.TOP));
        assertArrayEquals(new int[] {2}, slots.forFace(MachineSlots.Face.SIDE));
        // Furnace-style: bottom reaches the fuel slot too, so stale (no longer fuel) items can drain.
        assertArrayEquals(new int[] {3, 2}, slots.forFace(MachineSlots.Face.BOTTOM));
    }

    @Test
    void toolSlotsComeLastAndNoFaceReachesThem() {
        assertEquals(5, slots.size());
        assertEquals(2, slots.fuelSlot());
        assertEquals(MachineSlots.Kind.TOOL, slots.kindOf(4));
        for (MachineSlots.Face face : MachineSlots.Face.values()) {
            for (int slot : slots.forFace(face)) {
                assertEquals(false, slot == 4, face + " must not reach the tool slot");
            }
        }
    }

    @Test
    void kindsFollowTheLayout() {
        assertEquals(MachineSlots.Kind.INPUT, slots.kindOf(0));
        assertEquals(MachineSlots.Kind.INPUT, slots.kindOf(1));
        assertEquals(MachineSlots.Kind.FUEL, slots.kindOf(2));
        assertEquals(MachineSlots.Kind.OUTPUT, slots.kindOf(3));
        assertThrows(IndexOutOfBoundsException.class, () -> slots.kindOf(5));
    }

    @Test
    void machineWithoutInputsOrOutputsStillHasItsFuelSlot() {
        MachineSlots bare = new MachineSlots(0, 0, 0);
        assertEquals(1, bare.size());
        assertArrayEquals(new int[] {}, bare.forFace(MachineSlots.Face.TOP));
        assertArrayEquals(new int[] {0}, bare.forFace(MachineSlots.Face.SIDE));
        assertArrayEquals(new int[] {0}, bare.forFace(MachineSlots.Face.BOTTOM));
    }

    @Test
    void negativeCountsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new MachineSlots(-1, 0, 0));
    }
}
