package com.mintmachine.tweaks.compat.bows;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * The pack's numbers for bows, from data files {@code mintmachine_tweaks/bow_balance/*.json} ({@link BowBalanceRules}).
 * <p>
 * A weaker bow's hits are scaled as they land, so that enchantments shrink with them. A stronger one's arrows get more
 * base damage as they're shot, so that enchantments add no more to it than to any other bow. Only arrows that remember
 * the bow they came from count.
 */
public final class BowBalance {
    private static final FileToIdConverter FILES = FileToIdConverter.json("mintmachine_tweaks/bow_balance");
    static volatile BowBalanceRules.Balance balance = BowBalanceRules.Balance.NONE;

    private BowBalance() {
    }

    /** Called from the mod constructor. */
    public static void register() {
        NeoForge.EVENT_BUS.addListener((AddReloadListenerEvent event) ->
                event.addListener((ResourceManagerReloadListener) BowBalance::load));
        NeoForge.EVENT_BUS.addListener(BowBalance::onArrowShot);
        NeoForge.EVENT_BUS.addListener(BowBalance::onIncomingDamage);
    }

    private static void load(ResourceManager resources) {
        Map<String, JsonObject> files = new TreeMap<>();
        for (Map.Entry<ResourceLocation, Resource> file : FILES.listMatchingResources(resources).entrySet()) {
            try (Reader reader = file.getValue().openAsReader()) {
                files.put(file.getKey().toString(), JsonParser.parseReader(reader).getAsJsonObject());
            } catch (Exception e) {
                PackTweaks.LOG.error("Pack Tweaks: couldn't read bow balance file {}: {}", file.getKey(), e.toString());
            }
        }
        List<String> problems = new ArrayList<>();
        balance = BowBalanceRules.merge(files, problems);
        problems.forEach(problem -> PackTweaks.LOG.warn("Pack Tweaks: bow balance: {}", problem));
        if (!files.isEmpty()) {
            PackTweaks.LOG.info("Pack Tweaks: bow balance for {} weapons from {} file(s)", balance.weapons().size(),
                    files.size());
        }
    }

    private static double factor(AbstractArrow arrow) {
        if (balance.weapons().isEmpty()) {
            return 1.0;
        }
        ItemStack weapon = arrow.getWeaponItem();
        return weapon == null || weapon.isEmpty() ? 1.0
                : balance.weapon(BuiltInRegistries.ITEM.getKey(weapon.getItem()).toString());
    }

    private static void onArrowShot(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()
                && !event.loadedFromDisk()
                && event.getEntity() instanceof AbstractArrow arrow) {
            double factor = factor(arrow);
            if (factor > 1.0) {
                arrow.setBaseDamage(arrow.getBaseDamage() * factor);
            }
        }
    }

    private static void onIncomingDamage(LivingIncomingDamageEvent event) {
        if (event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            double factor = factor(arrow);
            if (factor < 1.0) {
                event.setAmount((float) (event.getAmount() * factor));
            }
        }
    }
}
