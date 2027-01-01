package com.mintmachine.tweaks;

import com.mintmachine.tweaks.bosses.BossArenas;
import com.mintmachine.tweaks.bosses.BossFights;
import com.mintmachine.tweaks.client.GearPowersClient;
import com.mintmachine.tweaks.compat.Firearms;
import com.mintmachine.tweaks.compat.TaczGunBalance;
import com.mintmachine.tweaks.compat.bows.BowBalance;
import com.mintmachine.tweaks.endgame.Endgame;

import org.slf4j.Logger;

import com.mintmachine.tweaks.gear.GearContent;
import com.mintmachine.tweaks.gear.GearPowers;
import com.mintmachine.tweaks.gear.KnifeCleaver;
import com.mintmachine.tweaks.gear.MetalPowers;
import com.mojang.logging.LogUtils;

import com.mintmachine.tweaks.client.BlockNotices;
import com.mintmachine.tweaks.client.ElytraKey;
import com.mintmachine.tweaks.client.hud.HudTrackers;
import com.mintmachine.tweaks.client.ExtraTooltips;
import com.mintmachine.tweaks.compat.AbilityItems;
import com.mintmachine.tweaks.compat.AccessoriesResend;
import com.mintmachine.tweaks.compat.GogglesSlot;
import com.mintmachine.tweaks.compat.RingOfGrudgedBonus;
import com.mintmachine.tweaks.compat.SplitTheAtomBrine;
import com.mintmachine.tweaks.compat.TwilightForestGameRules;
import com.mintmachine.tweaks.loot.StripItemsModifier;
import com.mintmachine.tweaks.modules.BeltGrinderCopies;
import com.mintmachine.tweaks.modules.CreateSaCleanup;
import com.mintmachine.tweaks.modules.CreateSaHidden;
import com.mintmachine.tweaks.modules.CuttingBoardSharing;
import com.mintmachine.tweaks.modules.EveryCompatShapes;
import com.mintmachine.tweaks.modules.LetsDoCreate;
import com.mintmachine.tweaks.quests.QuestBookUpdate;
import com.mintmachine.tweaks.recipe.RecipePass;
import com.mintmachine.tweaks.storage.SophisticatedMods;
import com.mintmachine.tweaks.storage.StoragePaths;
import com.mintmachine.tweaks.tags.TagPass;
import com.mintmachine.tweaks.terrain.TerrainPacks;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;

/**
 * Create: Mint &amp; Machine - Pack Tweaks: the modpack's recipe and list tweaks in Java, in place of KubeJS scripts
 * whose recipe event made KubeJS re-read every recipe in the pack on each world load. The recipe work happens in one
 * pass over the recipes' JSON before the game reads them ({@link com.mintmachine.tweaks.recipe.RecipeEdits} and the
 * recipe modules in {@link com.mintmachine.tweaks.recipe.RecipePass}). Tag additions happen as the tags load
 * ({@link com.mintmachine.tweaks.tags.TagEdits} files and the modules in {@link TagPass}). Also: the JEI plugin
 * {@link com.mintmachine.tweaks.compat.JeiKeepPlugin}, the ring fix {@link RingOfGrudgedBonus}, the extra
 * tooltip lines {@link ExtraTooltips}, the messages when a block is used {@link BlockNotices}, the key that turns the
 * elytra off {@link ElytraKey} and Twilight Forest's game rules on the main thread
 * ({@link TwilightForestGameRules}). Loot modifier files of type mintmachine_tweaks:strip_items ({@link
 * StripItemsModifier}) take items out of all loot. {@link QuestBookUpdate} brings an existing world's BRNQuest book up
 * to date when the pack's book changes. {@link SplitTheAtomBrine} leaves Split the Atom's brinelogged block property
 * out (about 840,000 fewer block states). {@link Endgame}: the Seals, the Sovereign, and the creative recipes it opens.
 * {@link TerrainPacks}: the pack's Overworld terrain and Minecraft's springs follow the Tectonic and Streams Reflowing
 * switches. {@link AbilityItems}: Farmer's Delight's "any axe" cutting-board tool lists its items once, not once per
 * recipe. {@link com.mintmachine.tweaks.compat.TaczGunPackFolders}: TaCZ also loads gun packs from the shaderpacks and
 * resourcepacks folders, where the CurseForge app installs gun packs that a modpack lists.
 * {@link com.mintmachine.tweaks.compat.Firearms}: the {@code /firearms} command for operators (TaCZ block breaking,
 * burning, the Blasting Protocol refit) and the {@code firearms_setting} recipe condition.
 * <p>
 * {@link com.mintmachine.tweaks.compat.TaczGunBalance}: the pack's numbers for TaCZ guns, set as TaCZ loads its gun
 * data, and less bullet damage to bosses.
 * {@link com.mintmachine.tweaks.compat.bows.BowBalance}: the pack's numbers for bows.
 * {@link com.mintmachine.tweaks.bosses.BossFights}: a limit on what one hit does to a boss, and Ash Of Sin's scaling by
 * nearby players put right ({@link com.mintmachine.tweaks.bosses.AshOfSinScaling}).
 * {@link com.mintmachine.tweaks.bosses.BossArenas}: bosses with an arena return to it after a time, with a countdown.
 * {@link com.mintmachine.tweaks.gear.GearPowers}: what the perks of Ignitium, Cursium, Manasteel, Elementium,
 * Terrasteel and Gaia Spirit do on gear built from parts. {@link com.mintmachine.tweaks.gear.GearContent}: the scythe
 * as a shape for Silent Gear. {@link com.mintmachine.tweaks.gear.MetalPowers}: flight for awakened supremium,
 * knightmetal's and forgotten metal's bonuses. {@link com.mintmachine.tweaks.gear.KnifeCleaver}: kitchen knives do a
 * cleaver's jobs. {@link StoragePaths}: chests, barrels, limited barrels, shulker boxes, tanks and backpacks after
 * netherite.
 */
@Mod(PackTweaks.MOD_ID)
public final class PackTweaks {
    public static final String MOD_ID = "mintmachine_tweaks";
    public static final Logger LOG = LogUtils.getLogger();

    public PackTweaks(IEventBus modBus, ModContainer container) {
        // In the order the pack's KubeJS scripts ran (by file name), after the recipe edit files
        RecipePass.MODULES.add(new CreateSaCleanup());
        RecipePass.MODULES.add(new CuttingBoardSharing()); // before LetsDoCreate, which reads what it shares
        RecipePass.MODULES.add(new LetsDoCreate());
        RecipePass.MODULES.add(new BeltGrinderCopies());
        RecipePass.MODULES.add(new EveryCompatShapes());
        TagPass.MODULES.add(new CreateSaHidden());
        StripItemsModifier.register(modBus);
        if (ModList.get().isLoaded("brnquest")) {
            QuestBookUpdate.register();
        }
        if (ModList.get().isLoaded("accessories")) {
            RingOfGrudgedBonus.register();
            AccessoriesResend.register();
            if (ModList.get().isLoaded("create")) {
                GogglesSlot.register();
            }
        }
        if (ModList.get().isLoaded("sta")) {
            SplitTheAtomBrine.register(modBus);
        }
        if (ModList.get().isLoaded("twilightforest")) {
            TwilightForestGameRules.register(modBus);
        }
        if (ModList.get().isLoaded("farmersdelight")) {
            AbilityItems.register();
        }
        Firearms.register(modBus);
        if (ModList.get().isLoaded("tacz")) {
            TaczGunBalance.register();
        }
        BowBalance.register();
        if (ModList.get().isLoaded("silentgear")) {
            GearContent.register(modBus);
        }
        GearPowers.register(modBus);
        MetalPowers.register(modBus);
        if (ModList.get().isLoaded("hearthandharvest")) {
            KnifeCleaver.register();
        }
        BossFights.register(modBus);
        BossArenas.register(container);
        Endgame.register(modBus, FMLEnvironment.dist == Dist.CLIENT);
        TerrainPacks.register(modBus);
        if (SophisticatedMods.areInstalled()) {
            StoragePaths.register(modBus, container, FMLEnvironment.dist == Dist.CLIENT);
        }
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ExtraTooltips.register(modBus);
            BlockNotices.register(modBus);
            ElytraKey.register(modBus, container);
            HudTrackers.register(modBus, container);
            if (ModList.get().isLoaded("silentgear")) {
                GearPowersClient.register();
            }
        }
    }
}
