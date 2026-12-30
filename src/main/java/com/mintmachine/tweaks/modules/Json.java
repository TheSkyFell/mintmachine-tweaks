package com.mintmachine.tweaks.modules;

import java.util.Map;
import java.util.TreeMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mintmachine.tweaks.recipe.Conditions;

/** Small JSON helpers for the recipe modules. */
final class Json {
    private Json() {}

    static JsonObject obj(Object... pairs) {
        JsonObject o = new JsonObject();
        for (int i = 0; i < pairs.length; i += 2) {
            Object v = pairs[i + 1];
            String k = (String) pairs[i];
            if (v instanceof JsonElement e) {
                o.add(k, e.deepCopy());
            } else if (v instanceof String s) {
                o.addProperty(k, s);
            } else if (v instanceof Number n) {
                o.addProperty(k, n);
            } else if (v instanceof Boolean b) {
                o.addProperty(k, b);
            } else {
                throw new IllegalArgumentException("unsupported value for " + k);
            }
        }
        return o;
    }

    static JsonArray arr(JsonElement... items) {
        JsonArray a = new JsonArray();
        for (JsonElement e : items) {
            a.add(e.deepCopy());
        }
        return a;
    }

    /** The element as a list: a list stays one, anything else becomes a one-entry list, null an empty one. */
    static JsonArray list(JsonElement e) {
        if (e == null || e.isJsonNull()) {
            return new JsonArray();
        }
        if (e.isJsonArray()) {
            return e.getAsJsonArray().deepCopy();
        }
        return arr(e);
    }

    static String str(JsonObject o, String key) {
        JsonElement e = o == null ? null : o.get(key);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : null;
    }

    static int num(JsonObject o, String key, int fallback) {
        JsonElement e = o == null ? null : o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() ? e.getAsInt() : fallback;
    }

    /** {"id": ..., "count": ...} from a result written with "id" or "item" (count 1 if missing). */
    static JsonObject result(JsonElement r) {
        JsonObject o = r.getAsJsonObject();
        String id = str(o, "id");
        if (id == null) {
            id = str(o, "item");
        }
        if (id == null) {
            throw new IllegalArgumentException("a result without an id: " + r);
        }
        return obj("id", id, "count", num(o, "count", 1));
    }

    /** The element as text with object keys sorted, so equal JSON written in a different key order compares equal. */
    static String canonical(JsonElement e) {
        if (e == null || e.isJsonNull()) {
            return "null";
        }
        if (e.isJsonArray()) {
            StringBuilder sb = new StringBuilder("[");
            for (JsonElement x : e.getAsJsonArray()) {
                if (sb.length() > 1) {
                    sb.append(',');
                }
                sb.append(canonical(x));
            }
            return sb.append(']').toString();
        }
        if (e.isJsonObject()) {
            TreeMap<String, JsonElement> sorted = new TreeMap<>();
            for (Map.Entry<String, JsonElement> m : e.getAsJsonObject().entrySet()) {
                sorted.put(m.getKey(), m.getValue());
            }
            StringBuilder sb = new StringBuilder("{");
            for (Map.Entry<String, JsonElement> m : sorted.entrySet()) {
                if (sb.length() > 1) {
                    sb.append(',');
                }
                sb.append('"').append(m.getKey()).append("\":").append(canonical(m.getValue()));
            }
            return sb.append('}').toString();
        }
        return e.toString();
    }

    static JsonObject item(String id) {
        return obj("item", id);
    }

    /** A Create 6 fluid ingredient. */
    static JsonObject water(int mb) {
        return obj("type", "neoforge:single", "fluid", "minecraft:water", "amount", mb);
    }

    /** A new recipe that loads only if its source does: the source's neoforge:conditions come first. */
    static JsonObject withConditionsOf(JsonObject source, JsonObject recipe) {
        JsonElement c = source.get(Conditions.KEY);
        if (c == null) {
            return recipe;
        }
        JsonObject o = new JsonObject();
        o.add(Conditions.KEY, c.deepCopy());
        for (Map.Entry<String, JsonElement> e : recipe.entrySet()) {
            o.add(e.getKey(), e.getValue());
        }
        return o;
    }
}
