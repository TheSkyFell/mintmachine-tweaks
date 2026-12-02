package com.mintmachine.tweaks.client;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.tags.TagEdits;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Extra gray tooltip lines from resource pack files: assets/&lt;namespace&gt;/mintmachine_tweaks/tooltips/*.json (the
 * pack's are in kubejs/assets). Client only. Was season_tooltips.js and navigation_tooltips.js.
 * <pre>
 * {
 *   "requires_mods": ["sereneseasons", "create_winery"],   // skip the file unless these are loaded (optional)
 *   "items": ["create_winery:red_grapes"],
 *   "lines": ["Grows from early spring to late autumn"]
 * }
 * </pre>
 */
public final class ExtraTooltips extends SimpleJsonResourceReloadListener {
    public static final String FOLDER = "mintmachine_tweaks/tooltips";

    /** Keyed by item, so a tooltip needs no id lookup and an id written without "minecraft:" still matches. */
    private static volatile Map<Item, List<Component>> lines = Map.of();

    private ExtraTooltips() {
        super(new Gson(), FOLDER);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(RegisterClientReloadListenersEvent.class,
                e -> e.registerReloadListener(new ExtraTooltips()));
        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, ExtraTooltips::onTooltip);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
        Map<Item, List<Component>> out = new HashMap<>();
        int count = 0;
        for (Map.Entry<ResourceLocation, JsonElement> f : files.entrySet()) {
            try {
                JsonObject o = f.getValue().getAsJsonObject();
                boolean loaded = true;
                for (String mod : TagEdits.strings(o.get("requires_mods"))) {
                    loaded &= ModList.get().isLoaded(mod);
                }
                if (!loaded) {
                    continue;
                }
                List<Component> add = new ArrayList<>();
                for (String line : TagEdits.strings(o.get("lines"))) {
                    add.add(Component.literal(line).withStyle(ChatFormatting.GRAY));
                }
                for (String item : TagEdits.strings(o.get("items"))) {
                    ResourceLocation id = ResourceLocation.parse(item);
                    if (!BuiltInRegistries.ITEM.containsKey(id)) {
                        continue;
                    }
                    out.computeIfAbsent(BuiltInRegistries.ITEM.get(id), k -> new ArrayList<>()).addAll(add);
                    count++;
                }
            } catch (Exception ex) {
                PackTweaks.LOG.error("[Pack Tweaks] tooltip file {} skipped: {}", f.getKey(), ex.toString());
            }
        }
        lines = Map.copyOf(out);
        PackTweaks.LOG.info("[Pack Tweaks] extra tooltip lines for {} item(s) from {} file(s)", count, files.size());
    }

    private static void onTooltip(ItemTooltipEvent event) {
        Map<Item, List<Component>> map = lines;
        if (map.isEmpty() || event.getItemStack().isEmpty()) {
            return;
        }
        List<Component> add = map.get(event.getItemStack().getItem());
        if (add != null) {
            event.getToolTip().addAll(add);
        }
    }
}
