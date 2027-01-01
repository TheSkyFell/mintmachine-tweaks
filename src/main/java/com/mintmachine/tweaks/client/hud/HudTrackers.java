package com.mintmachine.tweaks.client.hud;

import java.util.List;

import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.client.ElytraKey;
import com.mintmachine.tweaks.compat.BossesRiseRolls;
import com.mintmachine.tweaks.compat.ParCoolStaminaGauge;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Small HUD trackers in the pack's HUD theme (brass, walnut, mint; sprites drawn by tools/hud_trackers.py), placed
 * around Raven's RPG Resource Orbs when it's installed (see {@link TrackerLayout}):
 * <ul>
 * <li>ParCool's stamina as a glass gauge beside the food orb, in place of ParCool's own bar. It shows and fades when
 * ParCool's bar would ({@link ParCoolStaminaGauge}): mint, red while exhausted, gold with Inexhaustible, and the Long
 * Jump or Charge Jump build-up as a bright band.</li>
 * <li>Bosses'Rise's dodge charges as lamps above the food orb, one per charge, each filling as it recharges. Its own
 * counter is hidden only while these can be drawn ({@link BossesRiseRolls}), so it comes back if that ever fails.</li>
 * <li>A badge above the health orb that lights up while the elytra key ({@link ElytraKey}) has the elytra on, shown
 * while something that glides is worn.</li>
 * </ul>
 * Client only. Each can be switched off or moved in mintmachine_tweaks-hud-client.toml.
 */
public final class HudTrackers {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue STAMINA;
    private static final ModConfigSpec.BooleanValue DODGES;
    private static final ModConfigSpec.BooleanValue ELYTRA;
    private static final ModConfigSpec.IntValue STAMINA_X;
    private static final ModConfigSpec.IntValue STAMINA_Y;
    private static final ModConfigSpec.IntValue DODGES_X;
    private static final ModConfigSpec.IntValue DODGES_Y;
    private static final ModConfigSpec.IntValue ELYTRA_X;
    private static final ModConfigSpec.IntValue ELYTRA_Y;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("trackers");
        STAMINA = b.comment("ParCool's stamina as a gauge beside the food orb. While on, ParCool's own bar is hidden.")
                .define("staminaGauge", true);
        DODGES = b.comment("Bosses'Rise's dodge charges as lamps above the food orb. While on, its own counter is"
                + " hidden.").define("dodgeLamps", true);
        ELYTRA = b.comment("A badge above the health orb that lights up while the elytra key has the elytra on."
                + " Shown while something that glides is worn.").define("elytraBadge", true);
        b.comment("Moves each tracker, in GUI pixels (right and down are positive).").push("offsets");
        STAMINA_X = b.defineInRange("staminaX", 0, -400, 400);
        STAMINA_Y = b.defineInRange("staminaY", 0, -400, 400);
        DODGES_X = b.defineInRange("dodgesX", 0, -400, 400);
        DODGES_Y = b.defineInRange("dodgesY", 0, -400, 400);
        ELYTRA_X = b.defineInRange("elytraX", 0, -400, 400);
        ELYTRA_Y = b.defineInRange("elytraY", 0, -400, 400);
        b.pop(2);
        SPEC = b.build();
    }

    private static final ResourceLocation LAYER = id("hud_trackers");
    private static final ResourceLocation GAUGE = id("hud/stamina_gauge");
    private static final ResourceLocation GLASS = id("hud/stamina_glass");
    private static final ResourceLocation FILL = id("hud/stamina_fill");
    private static final ResourceLocation FILL_EXHAUSTED = id("hud/stamina_fill_exhausted");
    private static final ResourceLocation FILL_INEXHAUSTIBLE = id("hud/stamina_fill_inexhaustible");
    private static final ResourceLocation CHARGE = id("hud/stamina_charge");
    private static final ResourceLocation PLATE = id("hud/dodge_plate");
    private static final ResourceLocation LAMP_EMPTY = id("hud/dodge_lamp_empty");
    private static final ResourceLocation LAMP_LIT = id("hud/dodge_lamp_lit");
    private static final ResourceLocation LAMP_FILL = id("hud/dodge_lamp_fill");
    private static final ResourceLocation ELYTRA_ON = id("hud/elytra_on");
    private static final ResourceLocation ELYTRA_OFF = id("hud/elytra_off");

    /** Fill area of the gauge sprite and the glass of a lamp sprite. */
    private static final int TUBE_X = 3;
    private static final int TUBE_Y = 6;
    private static final int TUBE_W = 5;
    private static final int TUBE_H = 40;
    private static final int LAMP_GLASS = 5;

    private static final boolean ORBS = ModList.get().isLoaded("dynamic_resource_bars");
    private static final boolean BOSSES_RISE = ModList.get().isLoaded("block_factorys_bosses");
    private static final ResourceLocation CAELUS_GLIDE = ResourceLocation.fromNamespaceAndPath("caelus", "fall_flying");
    private static Holder<Attribute> caelusGlide;
    private static boolean lookedForCaelus;

    private HudTrackers() {
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, path);
    }

    public static void register(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC, PackTweaks.MOD_ID + "-hud-client.toml");
        modBus.addListener(RegisterGuiLayersEvent.class,
                e -> e.registerAbove(VanillaGuiLayers.HOTBAR, LAYER, HudTrackers::render));
        if (ModList.get().isLoaded("parcool")) {
            ParCoolStaminaGauge.register();
        }
    }

    private static boolean on(ModConfigSpec.BooleanValue value) {
        return !SPEC.isLoaded() || value.get();
    }

    private static int get(ModConfigSpec.IntValue value) {
        return SPEC.isLoaded() ? value.get() : 0;
    }

    /** Whether the stamina gauge replaces ParCool's bar. */
    public static boolean showsStamina() {
        return on(STAMINA);
    }

    /** Whether the dodge lamps replace Bosses'Rise's counter: on, and its charges can be read. */
    public static boolean drawsDodgeLamps() {
        return BOSSES_RISE && on(DODGES) && BossesRiseRolls.works();
    }

    /** The layer for the dodge lamps and the elytra badge. */
    private static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || player.isSpectator() || mc.options.hideGui) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        RenderSystem.enableBlend();
        if (drawsDodgeLamps()) {
            List<Float> cooldowns = BossesRiseRolls.cooldowns(player);
            if (cooldowns != null && !cooldowns.isEmpty()) {
                drawDodges(graphics, TrackerLayout.plate(ORBS, width, height, cooldowns.size()),
                        DodgeLamps.lit(cooldowns));
            }
        }
        if (on(ELYTRA) && canGlide(player)) {
            TrackerLayout.Spot spot = TrackerLayout.badge(ORBS, width, height);
            graphics.blitSprite(ElytraKey.isEnabled() ? ELYTRA_ON : ELYTRA_OFF, spot.x() + get(ELYTRA_X),
                    spot.y() + get(ELYTRA_Y), TrackerLayout.BADGE, TrackerLayout.BADGE);
        }
        RenderSystem.disableBlend();
    }

    private static void drawDodges(GuiGraphics graphics, TrackerLayout.Spot spot, float[] lamps) {
        int x0 = spot.x() + get(DODGES_X);
        int y0 = spot.y() + get(DODGES_Y);
        graphics.blitSprite(PLATE, x0, y0, TrackerLayout.plateWidth(lamps.length), TrackerLayout.PLATE_H);
        for (int i = 0; i < lamps.length; i++) {
            int x = x0 + 4 + 10 * i;
            int y = y0 + 2;
            if (lamps[i] >= 1) {
                graphics.blitSprite(LAMP_LIT, x, y, 9, 9);
                continue;
            }
            graphics.blitSprite(LAMP_EMPTY, x, y, 9, 9);
            int rows = DodgeLamps.rows(lamps[i], LAMP_GLASS);
            if (rows > 0) {
                graphics.blitSprite(LAMP_FILL, LAMP_GLASS, LAMP_GLASS, 0, LAMP_GLASS - rows, x + 2,
                        y + 2 + LAMP_GLASS - rows, LAMP_GLASS, rows);
            }
        }
    }

    /**
     * Draws the stamina gauge; called by {@link ParCoolStaminaGauge} when ParCool would draw its bar.
     *
     * @param share stamina left, 0 to 1
     * @param charge the Long Jump or Charge Jump build-up, 0 to 1
     */
    public static void drawStamina(GuiGraphics graphics, float share, boolean exhausted, boolean inexhaustible,
            boolean justFilled, float charge) {
        TrackerLayout.Spot spot = TrackerLayout.gauge(ORBS, graphics.guiWidth(), graphics.guiHeight());
        int x = spot.x() + get(STAMINA_X);
        int y = spot.y() + get(STAMINA_Y);
        RenderSystem.enableBlend();
        graphics.blitSprite(GAUGE, x, y, TrackerLayout.GAUGE_W, TrackerLayout.GAUGE_H);
        int rows = Math.round(share * TUBE_H);
        if (rows > 0) {
            ResourceLocation fill = inexhaustible ? FILL_INEXHAUSTIBLE : exhausted ? FILL_EXHAUSTED : FILL;
            graphics.blitSprite(fill, TUBE_W, TUBE_H, 0, 0, x + TUBE_X, y + TUBE_Y + TUBE_H - rows, TUBE_W, rows);
        }
        int band = justFilled ? TUBE_H : Math.round(charge * TUBE_H);
        if (band > 0) {
            graphics.blitSprite(CHARGE, TUBE_W, TUBE_H, 0, TUBE_H - band, x + TUBE_X, y + TUBE_Y + TUBE_H - band,
                    TUBE_W, band);
        }
        graphics.blitSprite(GLASS, x, y, TrackerLayout.GAUGE_W, TrackerLayout.GAUGE_H);
        RenderSystem.disableBlend();
    }

    /** Whether the player wears something that glides: a chest item that can, or Caelus's glide (accessory slots). */
    static boolean canGlide(Player player) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.isEmpty() && chest.canElytraFly(player)) {
            return true;
        }
        if (!lookedForCaelus) {
            lookedForCaelus = true;
            caelusGlide = BuiltInRegistries.ATTRIBUTE.getHolder(CAELUS_GLIDE).orElse(null);
        }
        return caelusGlide != null && player.getAttributes().hasAttribute(caelusGlide)
                && player.getAttributeValue(caelusGlide) >= 1;
    }
}
