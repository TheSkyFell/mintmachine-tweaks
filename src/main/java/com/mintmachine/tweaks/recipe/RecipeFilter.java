package com.mintmachine.tweaks.recipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.regex.Pattern;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * A recipe filter written the way KubeJS's recipe filters are: an object matches when all its keys match, a list when
 * any of its entries does. Keys: {@code id}, {@code id_pattern} (a regular expression found in the id), {@code type},
 * {@code mod} (the recipe id's namespace), {@code input} (an item id, or a {@code #tag} an ingredient names),
 * {@code output} (an item id, or a {@code #tag} whose members a result is one of), and {@code not} (a filter or list of
 * filters that must not match). Plain Java (Gson only), so it can be
 * tested without the game.
 */
public abstract class RecipeFilter {
    /** What a filter looks at. Inputs and outputs are only worked out if a filter asks for them. */
    public interface Recipe {
        String id();

        String type();

        Set<String> inputs();

        Set<String> outputs();

        default String mod() {
            String id = id();
            int c = id.indexOf(':');
            return c < 0 ? "minecraft" : id.substring(0, c);
        }
    }

    /** No tag has members: {@link #TAGS} outside the recipe pass. */
    public static final Function<String, Set<String>> NO_TAGS = t -> Set.of();

    /**
     * Item tag members for {@code "output": "#tag"} filters, read from the datapacks' tag files (the game hasn't loaded
     * tags when recipes are edited). Set by the recipe pass for its duration; {@link #NO_TAGS} otherwise, so the tag
     * files (and the resource manager they read from) aren't kept after a reload.
     */
    public static volatile Function<String, Set<String>> TAGS = NO_TAGS;

    public abstract boolean test(Recipe r);

    /** Whether this filter (or any part of it) looks at outputs. */
    public abstract boolean usesOutputs();

    /** The recipe ids this filter names directly, if it is a plain id filter (or a list of them); else null. */
    public List<String> plainIds() {
        return null;
    }

    public static RecipeFilter parse(JsonElement e) {
        if (e.isJsonArray()) {
            List<RecipeFilter> any = new ArrayList<>();
            for (JsonElement x : e.getAsJsonArray()) {
                any.add(parse(x));
            }
            return new Any(any);
        }
        if (!e.isJsonObject()) {
            throw new IllegalArgumentException("a recipe filter is an object or a list: " + e);
        }
        List<RecipeFilter> all = new ArrayList<>();
        for (Map.Entry<String, JsonElement> k : e.getAsJsonObject().entrySet()) {
            String v = k.getValue().isJsonPrimitive() ? k.getValue().getAsString() : null;
            switch (k.getKey()) {
                case "id" -> all.add(new Key("id", v, Recipe::id));
                case "type" -> all.add(new Key("type", withNamespace(v), Recipe::type));
                case "mod" -> all.add(new Key("mod", v, Recipe::mod));
                case "input" -> all.add(new Has("input", v, false));
                case "output" -> all.add(new Has("output", v, true));
                case "id_pattern" -> all.add(new IdPattern(v));
                case "not" -> all.add(new Not(parse(k.getValue())));
                default -> throw new IllegalArgumentException("unknown recipe filter key '" + k.getKey() + "'");
            }
        }
        return all.size() == 1 ? all.get(0) : new All(all);
    }

    static String withNamespace(String s) {
        return s == null || s.indexOf(':') >= 0 ? s : "minecraft:" + s;
    }

    /** A recipe built from its JSON, for the filters. */
    public static Recipe of(String id, JsonObject json) {
        return new Recipe() {
            private Set<String> in;
            private Set<String> out;

            @Override
            public String id() {
                return id;
            }

            @Override
            public String type() {
                return RecipeJson.type(json);
            }

            @Override
            public Set<String> inputs() {
                if (in == null) {
                    in = RecipeJson.inputs(json);
                }
                return in;
            }

            @Override
            public Set<String> outputs() {
                if (out == null) {
                    out = RecipeJson.outputs(json);
                }
                return out;
            }
        };
    }

    /** A recipe from already-known parts (after the recipes are read). */
    public static Recipe of(String id, String type, Supplier<Set<String>> inputs, Supplier<Set<String>> outputs) {
        return new Recipe() {
            private Set<String> in;
            private Set<String> out;

            @Override
            public String id() {
                return id;
            }

            @Override
            public String type() {
                return type;
            }

            @Override
            public Set<String> inputs() {
                if (in == null) {
                    in = inputs.get();
                }
                return in;
            }

            @Override
            public Set<String> outputs() {
                if (out == null) {
                    out = outputs.get();
                }
                return out;
            }
        };
    }

    private static final class Key extends RecipeFilter {
        final String name;
        final String value;
        final Function<Recipe, String> get;

        Key(String name, String value, Function<Recipe, String> get) {
            if (value == null) {
                throw new IllegalArgumentException("'" + name + "' needs a string");
            }
            this.name = name;
            this.value = value;
            this.get = get;
        }

        @Override
        public boolean test(Recipe r) {
            return value.equals(get.apply(r));
        }

        @Override
        public boolean usesOutputs() {
            return false;
        }

        @Override
        public List<String> plainIds() {
            return name.equals("id") ? List.of(value) : null;
        }

        @Override
        public String toString() {
            return name + "=" + value;
        }
    }

    private static final class Has extends RecipeFilter {
        final String name;
        final String item;
        final boolean output;
        /** For an output filter on a {@code #tag}: the tag's id; otherwise null. */
        final String outputTag;

        Has(String name, String item, boolean output) {
            if (item == null) {
                throw new IllegalArgumentException("'" + name + "' needs an item id");
            }
            this.name = name;
            this.item = item;
            this.output = output;
            this.outputTag = output && item.startsWith("#") ? item.substring(1) : null;
        }

        @Override
        public boolean test(Recipe r) {
            if (outputTag != null) {
                Set<String> members = TAGS.apply(outputTag);
                for (String o : r.outputs()) {
                    if (members.contains(o)) {
                        return true;
                    }
                }
                return false;
            }
            return (output ? r.outputs() : r.inputs()).contains(item);
        }

        @Override
        public boolean usesOutputs() {
            return output;
        }

        @Override
        public String toString() {
            return name + "=" + item;
        }
    }

    private static final class IdPattern extends RecipeFilter {
        final Pattern p;

        IdPattern(String regex) {
            if (regex == null) {
                throw new IllegalArgumentException("'id_pattern' needs a regular expression");
            }
            p = Pattern.compile(regex);
        }

        @Override
        public boolean test(Recipe r) {
            return p.matcher(r.id()).find();
        }

        @Override
        public boolean usesOutputs() {
            return false;
        }
    }

    private static final class Not extends RecipeFilter {
        final RecipeFilter inner;

        Not(RecipeFilter inner) {
            this.inner = inner;
        }

        @Override
        public boolean test(Recipe r) {
            return !inner.test(r);
        }

        @Override
        public boolean usesOutputs() {
            return inner.usesOutputs();
        }
    }

    private static final class All extends RecipeFilter {
        final List<RecipeFilter> parts;

        All(List<RecipeFilter> parts) {
            this.parts = parts;
        }

        @Override
        public boolean test(Recipe r) {
            for (RecipeFilter f : parts) {
                if (!f.test(r)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public boolean usesOutputs() {
            return parts.stream().anyMatch(RecipeFilter::usesOutputs);
        }
    }

    private static final class Any extends RecipeFilter {
        final List<RecipeFilter> parts;

        Any(List<RecipeFilter> parts) {
            this.parts = parts;
        }

        @Override
        public boolean test(Recipe r) {
            for (RecipeFilter f : parts) {
                if (f.test(r)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean usesOutputs() {
            return parts.stream().anyMatch(RecipeFilter::usesOutputs);
        }

        @Override
        public List<String> plainIds() {
            List<String> ids = new ArrayList<>();
            for (RecipeFilter f : parts) {
                List<String> p = f.plainIds();
                if (p == null) {
                    return null;
                }
                ids.addAll(p);
            }
            return ids;
        }
    }

    /** Parses a list of filters (each entry a filter) or a single filter into one that matches any of them. */
    public static RecipeFilter anyOf(JsonArray filters) {
        return parse(filters);
    }
}
