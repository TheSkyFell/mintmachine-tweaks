package com.mintmachine.tweaks.compat;

import java.io.Reader;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;

import org.slf4j.Logger;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The pack's numbers for TaCZ (Timeless and Classics Zero) guns, applied as TaCZ loads its gun data.
 * <p>
 * Data files {@code mintmachine_tweaks/gun_balance/*.json} hold {@code "guns"}: gun id (as in a gun's item, for example
 * {@code create_armorer:rifle_assult_crane}) to the values to set ({@link GunBalanceRules}). The gun's data file is
 * {@code <namespace>:<path>_data}, as in TaCZ's packs. {@code TaczGunDataMixin} hands TaCZ's gun data to
 * {@link #applyTo} before TaCZ parses it and before it builds the copy it sends to players, so the server and every
 * client use the same numbers, and {@code /reload} re-reads them. The gun packs' own files are not changed or copied.
 * <p>
 * The same files may set {@code "boss_bullet_multiplier"} (default 1) and {@code "boss_tag"} (default
 * {@code c:bosses}): TaCZ bullet damage (damage type tag {@code tacz:bullets}) to an entity in that tag is multiplied by
 * it. Bullets skip the target's hit cooldown, so every shot lands; this keeps melee worth using on bosses.
 */
public final class TaczGunBalance {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final FileToIdConverter FILES = FileToIdConverter.json("mintmachine_tweaks/gun_balance");
    private static final TagKey<DamageType> BULLETS = TagKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath("tacz", "bullets"));
    private static volatile float bossMultiplier = 1.0F;
    private static volatile TagKey<EntityType<?>> bossTag = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("c", "bosses"));

    private TaczGunBalance() {
    }

    /** Called from the mod constructor when TaCZ is installed. */
    public static void register() {
        NeoForge.EVENT_BUS.addListener(TaczGunBalance::onIncomingDamage);
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        float multiplier = bossMultiplier;
        if (multiplier != 1.0F && event.getSource().is(BULLETS) && event.getEntity().getType().is(bossTag)) {
            event.setAmount(event.getAmount() * multiplier);
        }
    }

    /** Applies the balance files in {@code resources} to TaCZ's gun data files (id to JSON), in place. */
    public static void applyTo(Map<ResourceLocation, JsonElement> guns, ResourceManager resources) {
        Map<String, JsonObject> entries = new LinkedHashMap<>();
        float multiplier = 1.0F;
        String tag = "c:bosses";
        for (Map.Entry<ResourceLocation, Resource> file : FILES.listMatchingResources(resources).entrySet()) {
            try (Reader reader = file.getValue().openAsReader()) {
                JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
                if (root.get("guns") instanceof JsonObject list) {
                    for (Map.Entry<String, JsonElement> e : list.entrySet()) {
                        if (e.getValue() instanceof JsonObject o) {
                            entries.put(e.getKey(), o);
                        }
                    }
                }
                Double m = GunBalanceRules.number(root, "boss_bullet_multiplier");
                if (m != null) {
                    multiplier = m.floatValue();
                }
                if (root.has("boss_tag")) {
                    tag = root.get("boss_tag").getAsString();
                }
            } catch (Exception e) {
                LOGGER.error("Pack Tweaks: couldn't read gun balance file {}: {}", file.getKey(), e.toString());
            }
        }
        bossMultiplier = multiplier;
        bossTag = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse(tag));
        int changed = 0;
        for (Map.Entry<String, JsonObject> e : entries.entrySet()) {
            ResourceLocation gun = ResourceLocation.tryParse(e.getKey());
            ResourceLocation dataId = gun == null ? null : gun.withSuffix("_data");
            JsonElement data = dataId == null ? null : guns.get(dataId);
            if (!(data instanceof JsonObject json)) {
                LOGGER.warn("Pack Tweaks: gun balance names {}, but TaCZ has no gun data {}", e.getKey(), dataId);
                continue;
            }
            List<String> changes = GunBalanceRules.patch(json, e.getValue());
            LOGGER.debug("Pack Tweaks: {}: {}", e.getKey(), String.join(", ", changes));
            changed++;
        }
        LOGGER.info("Pack Tweaks: balanced {} of {} TaCZ guns; bullets x{} on {}", changed, guns.size(), multiplier, tag);
    }
}
