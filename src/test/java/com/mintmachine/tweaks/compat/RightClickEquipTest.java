package com.mintmachine.tweaks.compat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Set;

import org.junit.jupiter.api.Test;

class RightClickEquipTest {
    private static final class OwnList extends ArrayList<String> {
    }

    @Test
    void addOnClassesCountThroughTheirParents() {
        assertTrue(RightClickEquip.isOrExtends(OwnList.class, Set.of("java.util.ArrayList")));
        assertTrue(RightClickEquip.isOrExtends(ArrayList.class, Set.of("java.util.ArrayList")));
        assertFalse(RightClickEquip.isOrExtends(String.class, Set.of("java.util.ArrayList")));
    }
}
