package com.mintmachine.tweaks.compat;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

class FirearmsSettingsTest {
    @Test
    void defaultsOffAndFileRoundTrips() {
        FirearmsSettings.read(null);
        assertFalse(FirearmsSettings.isOn("blasting_protocol"));
        FirearmsSettings.set("blasting_protocol", true);
        JsonObject written = FirearmsSettings.write();
        assertTrue(written.get("blasting_protocol").getAsBoolean());
        assertTrue(written.has("_about"));
        FirearmsSettings.read(null);
        assertFalse(FirearmsSettings.isOn("blasting_protocol"));
        FirearmsSettings.read(written);
        assertTrue(FirearmsSettings.isOn("blasting_protocol"));
        FirearmsSettings.read(null);
    }

    @Test
    void brokenValuesKeepDefaultsAndUnknownSwitchesAreRefused() {
        FirearmsSettings.read(JsonParser.parseString("{\"blasting_protocol\": \"yes\"}").getAsJsonObject());
        assertFalse(FirearmsSettings.isOn("blasting_protocol"));
        assertFalse(FirearmsSettings.isOn("no_such_switch"));
        assertThrows(IllegalArgumentException.class, () -> FirearmsSettings.set("no_such_switch", true));
    }

    @Test
    void jeiSwitchDefaultsOnAndOldFilesAreSeenAsIncomplete() {
        JsonObject old = JsonParser.parseString("{\"blasting_protocol\": true}").getAsJsonObject();
        FirearmsSettings.read(old);
        assertTrue(FirearmsSettings.isOn("jei_hide_uncraftable"));
        assertTrue(FirearmsSettings.isOn("blasting_protocol"));
        assertFalse(FirearmsSettings.hasAll(old));
        assertTrue(FirearmsSettings.hasAll(FirearmsSettings.write()));
        FirearmsSettings.read(null);
    }
}
