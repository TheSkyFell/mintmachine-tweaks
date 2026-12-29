package com.mintmachine.tweaks.compat.bows;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

class BowBalanceRulesTest {
    private static JsonObject json(String text) {
        return JsonParser.parseString(text).getAsJsonObject();
    }

    @Test
    void laterFilesWinEntryByEntry() {
        List<String> problems = new ArrayList<>();
        var balance = BowBalanceRules.merge(Map.of(
                "a:z", json("{\"tiers\":{\"2\":1.5},\"weapons\":{\"m:bow\":0.5,\"m:other\":2}}"),
                "a:a", json("{\"priority\":1,\"weapons\":{\"m:bow\":0.7}}")), problems);
        assertEquals(List.of(), problems);
        assertEquals(1.5, balance.tier(2));
        assertEquals(1.0, balance.tier(3));
        assertEquals(0.7, balance.weapon("m:bow"));
        assertEquals(2.0, balance.weapon("m:other"));
        assertEquals(1.0, balance.weapon("m:none"));
    }

    @Test
    void whatCannotBeReadIsLeftOut() {
        List<String> problems = new ArrayList<>();
        var balance = BowBalanceRules.merge(Map.of("a:a",
                json("{\"tiers\":{\"6\":2,\"x\":2},\"weapons\":{\"m:bow\":0,\"m:b\":\"two\",\"m:c\":-1}}")), problems);
        assertEquals(5, problems.size());
        assertEquals(1.0, balance.weapon("m:bow"));
    }
}
