package com.mintmachine.tweaks.compat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

class PonderFocusRulesTest {
    @Test
    void gunsAndRoundsAskForTheirOwnLesson() {
        assertEquals(
                "firearms_gun_create_armorer_pistol_revolver_torque",
                PonderFocusRules.wanted(
                        "tacz:modern_kinetic_gun", Map.of("GunId", "create_armorer:pistol_revolver_torque")::get));
        assertEquals("firearms_ammo_create_armorer_40mmhe",
                PonderFocusRules.wanted("tacz:ammo", Map.of("AmmoId", "create_armorer:40mmhe", "Other", "x")::get));
    }

    @Test
    void otherItemsAndMissingDataAskForNothing() {
        assertNull(PonderFocusRules.wanted("create:cogwheel", Map.of("GunId", "a:b")::get));
        assertNull(PonderFocusRules.wanted("tacz:modern_kinetic_gun", Map.<String, String>of()::get));
        assertNull(PonderFocusRules.wanted("tacz:ammo", Map.of("GunId", "a:b")::get));
        assertNull(PonderFocusRules.wanted("tacz:ammo", Map.of("AmmoId", "")::get));
    }

    @Test
    void keysAreLessonIdSafe() {
        assertEquals("create_armorer_rifle_assult_crane", PonderFocusRules.key("create_armorer:rifle_assult_crane"));
        assertEquals("tacz_12g", PonderFocusRules.key("TaCZ:12G"));
        assertEquals("a_b_c", PonderFocusRules.key("a:b/c"));
    }

    @Test
    void indexIsWhereTheLessonIs() {
        List<String> paths = List.of("firearms_gun_a_one", "firearms_gun_a_two", "other");
        assertEquals(1, PonderFocusRules.indexOf(paths, "firearms_gun_a_two"));
        assertEquals(-1, PonderFocusRules.indexOf(paths, "firearms_gun_a_three"));
        assertEquals(-1, PonderFocusRules.indexOf(paths, null));
    }
}
