package com.mintmachine.tweaks.modules;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JetpackChoiceTest {
    @Test
    void withCreateJetpackOnlyItsOwnStay() {
        assertTrue(CreateSaCleanup.keepsJetpack("create_jetpack", "netherite_jetpack", true));
        assertTrue(CreateSaCleanup.keepsJetpack("sophisticatedairtank", "create_jetpack_upgrade", true));
        assertFalse(CreateSaCleanup.keepsJetpack("create_sa", "curios_jetpack", true));
        assertFalse(CreateSaCleanup.keepsJetpack("create_nj", "netherite_jetpack_chestplate", true));
    }

    @Test
    void withoutItStuffNAdditionsJetpacksStay() {
        assertTrue(CreateSaCleanup.keepsJetpack("create_sa", "brass_jetpack_chestplate", false));
        assertTrue(CreateSaCleanup.keepsJetpack("create_nj", "netherite_jetpack_chestplate", false));
        assertFalse(CreateSaCleanup.keepsJetpack("sophisticatedairtank", "create_jetpack_upgrade", false));
    }
}
