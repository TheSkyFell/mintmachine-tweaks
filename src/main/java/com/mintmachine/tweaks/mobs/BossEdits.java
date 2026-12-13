package com.mintmachine.tweaks.mobs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Boss edit files, data/&lt;namespace&gt;/mintmachine_tweaks/boss_edits/*.json (format in {@link BossEditRules}): raise a
 * mob's max health, set the experience it drops and give it a boss bar like the Wither's. Made for Friends&amp;Foes'
 * Wildfire, which has none. The bar's title is the mob's own name, so resource packs that restyle boss bars by name
 * (Enhanced Boss Bars) can match it.
 */
public final class BossEdits extends SimpleJsonResourceReloadListener {
    public static final String FOLDER = "mintmachine_tweaks/boss_edits";
    /** Persistent-data key: the max health last applied, so a reload or a changed file is noticed. */
    private static final String APPLIED = PackTweaks.MOD_ID + ":boss_max_health";

    private record Applied(double maxHealth, int experience, BossEditRules.Bar bar) {}

    private record Tracked(LivingEntity mob, ServerBossEvent bar, double range) {}

    private static volatile Map<EntityType<?>, Applied> edits = Map.of();
    /** Mobs with a bar, by UUID. Server thread only. */
    private static final Map<UUID, Tracked> BARS = new HashMap<>();

    private BossEdits() {
        super(new Gson(), FOLDER);
    }

    public static void register() {
        NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(new BossEdits()));
        NeoForge.EVENT_BUS.addListener(EntityJoinLevelEvent.class, BossEdits::onJoin);
        NeoForge.EVENT_BUS.addListener(EntityLeaveLevelEvent.class, BossEdits::onLeave);
        NeoForge.EVENT_BUS.addListener(EntityTickEvent.Post.class, BossEdits::onTick);
        NeoForge.EVENT_BUS.addListener(LivingExperienceDropEvent.class, BossEdits::onExperience);
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, e -> clearBars());
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager resources, ProfilerFiller profiler) {
        Map<EntityType<?>, Applied> out = new HashMap<>();
        List<String> names = new ArrayList<>();
        for (Map.Entry<ResourceLocation, JsonElement> f : files.entrySet()) {
            try {
                BossEditRules.Edit edit = BossEditRules.parse(f.getKey().toString(), f.getValue().getAsJsonObject());
                if (!edit.requiresMods().stream().allMatch(ModList.get()::isLoaded)) {
                    continue;
                }
                for (String id : edit.entities()) {
                    ResourceLocation rl = ResourceLocation.parse(id);
                    if (!BuiltInRegistries.ENTITY_TYPE.containsKey(rl)) {
                        PackTweaks.LOG.warn("[Pack Tweaks] boss edit {}: no entity {}", f.getKey(), id);
                        continue;
                    }
                    out.put(BuiltInRegistries.ENTITY_TYPE.get(rl), new Applied(edit.maxHealth(), edit.experience(), edit.bar()));
                    names.add(id);
                }
            } catch (Exception ex) {
                PackTweaks.LOG.error("[Pack Tweaks] boss edit file {} skipped: {}", f.getKey(), ex.toString());
            }
        }
        edits = Map.copyOf(out);
        PackTweaks.LOG.info("[Pack Tweaks] boss edits for {} mob(s): {}", names.size(), names);
    }

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof LivingEntity mob)) {
            return;
        }
        Applied edit = edits.get(mob.getType());
        if (edit == null) {
            return;
        }
        if (edit.maxHealth() > 0) {
            AttributeInstance max = mob.getAttribute(Attributes.MAX_HEALTH);
            double done = mob.getPersistentData().getDouble(APPLIED);
            if (max != null && (done != edit.maxHealth() || max.getBaseValue() != edit.maxHealth())) {
                double oldMax = mob.getMaxHealth();
                max.setBaseValue(edit.maxHealth());
                mob.setHealth(BossEditRules.scaledHealth(mob.getHealth(), oldMax, mob.getMaxHealth()));
                mob.getPersistentData().putDouble(APPLIED, edit.maxHealth());
            }
        }
        if (edit.bar() != null && mob.isAlive()) {
            ServerBossEvent bar = new ServerBossEvent(mob.getDisplayName(),
                    BossEvent.BossBarColor.byName(edit.bar().color()),
                    BossEvent.BossBarOverlay.byName(edit.bar().overlay()));
            bar.setProgress(BossEditRules.progress(mob.getHealth(), mob.getMaxHealth()));
            Tracked old = BARS.put(mob.getUUID(), new Tracked(mob, bar, edit.bar().range()));
            if (old != null) {
                old.bar().removeAllPlayers();
            }
        }
    }

    private static void onLeave(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide() || BARS.isEmpty()) {
            return;
        }
        Tracked t = BARS.get(event.getEntity().getUUID());
        if (t != null && t.mob() == event.getEntity()) {
            BARS.remove(event.getEntity().getUUID());
            t.bar().removeAllPlayers();
        }
    }

    private static void onTick(EntityTickEvent.Post event) {
        if (BARS.isEmpty() || event.getEntity().level().isClientSide()) {
            return;
        }
        Tracked t = BARS.get(event.getEntity().getUUID());
        if (t == null || t.mob() != event.getEntity()) {
            return;
        }
        LivingEntity mob = t.mob();
        t.bar().setProgress(BossEditRules.progress(mob.getHealth(), mob.getMaxHealth()));
        if (!mob.isAlive()) {
            t.bar().removeAllPlayers();
            return;
        }
        if (mob.tickCount % 10 != 0 || !(mob.level() instanceof ServerLevel level)) {
            return;
        }
        if (mob.tickCount % 40 == 0) {
            t.bar().setName(mob.getDisplayName());
        }
        double r2 = t.range() * t.range();
        for (ServerPlayer p : new ArrayList<>(t.bar().getPlayers())) {
            if (p.level() != level || p.distanceToSqr(mob) > r2 || p.isRemoved()) {
                t.bar().removePlayer(p);
            }
        }
        for (ServerPlayer p : level.players()) {
            if (p.distanceToSqr(mob) <= r2 && !t.bar().getPlayers().contains(p)) {
                t.bar().addPlayer(p);
            }
        }
    }

    private static void onExperience(LivingExperienceDropEvent event) {
        Applied edit = edits.get(event.getEntity().getType());
        if (edit != null && edit.experience() >= 0) {
            event.setDroppedExperience(edit.experience());
        }
    }

    private static void clearBars() {
        BARS.values().forEach(t -> t.bar().removeAllPlayers());
        BARS.clear();
    }
}
