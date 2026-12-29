package com.mintmachine.tweaks.compat.bows;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Reads the {@code mintmachine_tweaks/bow_balance} files. {@code "tiers"}: a riser's tier to what its bows' arrows are
 * multiplied by. {@code "weapons"}: a bow's item id to the same for its arrows.
 */
final class BowBalanceRules {
    static final int TIERS = 5;

    /** {@code tiers[1]} is the first tier. */
    record Balance(double[] tiers, Map<String, Double> weapons) {
        static final Balance NONE = new Balance(new double[] {1, 1, 1, 1, 1, 1}, Map.of());

        double tier(int tier) {
            return tiers[tier];
        }

        double weapon(String id) {
            return weapons.getOrDefault(id, 1.0);
        }
    }

    private BowBalanceRules() {
    }

    /**
     * Later files win, entry by entry, as with gun balance files: by {@code "priority"} (default 0), then id.
     *
     * @param problems what couldn't be read is described here and left out
     */
    static Balance merge(Map<String, JsonObject> files, List<String> problems) {
        List<Map.Entry<String, JsonObject>> order = new ArrayList<>(files.entrySet());
        order.sort((a, b) -> {
            int byPriority = Integer.compare(priority(a.getValue()), priority(b.getValue()));
            return byPriority != 0 ? byPriority : a.getKey().compareTo(b.getKey());
        });
        double[] tiers = Balance.NONE.tiers().clone();
        Map<String, Double> weapons = new HashMap<>();
        for (Map.Entry<String, JsonObject> file : order) {
            read(file, "tiers", problems).forEach((key, factor) -> {
                if (key.length() == 1 && key.charAt(0) >= '1' && key.charAt(0) <= '0' + TIERS) {
                    tiers[key.charAt(0) - '0'] = factor;
                } else {
                    problems.add(file.getKey() + ": no tier " + key);
                }
            });
            weapons.putAll(read(file, "weapons", problems));
        }
        return new Balance(tiers, Map.copyOf(weapons));
    }

    private static int priority(JsonObject file) {
        return file.has("priority") ? file.get("priority").getAsInt() : 0;
    }

    private static Map<String, Double> read(Map.Entry<String, JsonObject> file, String member, List<String> problems) {
        Map<String, Double> read = new HashMap<>();
        if (file.getValue().get(member) instanceof JsonObject entries) {
            for (Map.Entry<String, JsonElement> entry : entries.entrySet()) {
                double factor = entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isNumber()
                        ? entry.getValue().getAsDouble() : Double.NaN;
                if (factor > 0.0 && factor <= 100.0) {
                    read.put(entry.getKey(), factor);
                } else {
                    problems.add(file.getKey() + ": " + entry.getKey() + " needs a number above 0");
                }
            }
        }
        return read;
    }
}
