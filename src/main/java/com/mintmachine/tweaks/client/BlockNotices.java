package com.mintmachine.tweaks.client;

import java.util.HashMap;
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
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * A short gold message above the hotbar when the player uses or punches a listed block, from resource pack files:
 * assets/&lt;namespace&gt;/mintmachine_tweaks/block_notices/*.json (the pack's are in kubejs/assets). Client only, and
 * the click itself isn't touched. For blocks that already stand in worlds, where {@link ExtraTooltips} isn't seen.
 * <pre>
 * {
 *   "requires_mods": ["storagedrawers"],            // skip the file unless these are loaded (optional)
 *   "blocks": ["storagedrawers:controller"],
 *   "message": "Drawers leave the pack in the next update",
 *   "every_seconds": 60                             // shown at most this often per file (optional)
 * }
 * </pre>
 */
public final class BlockNotices extends SimpleJsonResourceReloadListener {
    public static final String FOLDER = "mintmachine_tweaks/block_notices";
    private static final int EVERY_SECONDS = 60;

    private static volatile Map<Block, Notice> notices = Map.of();

    private BlockNotices() {
        super(new Gson(), FOLDER);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener(RegisterClientReloadListenersEvent.class,
                e -> e.registerReloadListener(new BlockNotices()));
        // Cancelled clicks too: Storage Drawers cancels the punch that takes items out.
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, true, PlayerInteractEvent.RightClickBlock.class,
                BlockNotices::onClick);
        NeoForge.EVENT_BUS.addListener(EventPriority.NORMAL, true, PlayerInteractEvent.LeftClickBlock.class,
                BlockNotices::onClick);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
        Map<Block, Notice> out = new HashMap<>();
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
                Notice notice = new Notice(
                        Component.literal(GsonHelper.getAsString(o, "message")).withStyle(ChatFormatting.GOLD),
                        GsonHelper.getAsInt(o, "every_seconds", EVERY_SECONDS) * 1000L);
                for (String block : TagEdits.strings(o.get("blocks"))) {
                    BuiltInRegistries.BLOCK.getOptional(ResourceLocation.parse(block))
                            .ifPresent(b -> out.put(b, notice));
                }
            } catch (Exception ex) {
                PackTweaks.LOG.error("[Pack Tweaks] block notice file {} skipped: {}", f.getKey(), ex.toString());
            }
        }
        notices = Map.copyOf(out);
        PackTweaks.LOG.info("[Pack Tweaks] messages for {} block(s) from {} file(s)", out.size(), files.size());
    }

    /** In single player the server's thread posts the same event; only the client's shows the message. */
    private static void onClick(PlayerInteractEvent event) {
        Map<Block, Notice> map = notices;
        if (map.isEmpty() || !event.getLevel().isClientSide()) {
            return;
        }
        Notice notice = map.get(event.getLevel().getBlockState(event.getPos()).getBlock());
        if (notice != null && notice.due(System.currentTimeMillis())) {
            event.getEntity().displayClientMessage(notice.message, true);
        }
    }

    private static final class Notice {
        private final Component message;
        private final long every;
        private long next;

        private Notice(Component message, long every) {
            this.message = message;
            this.every = every;
        }

        private boolean due(long now) {
            if (now < next) {
                return false;
            }
            next = now + every;
            return true;
        }
    }
}
