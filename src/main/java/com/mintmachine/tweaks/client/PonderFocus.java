package com.mintmachine.tweaks.client;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import com.mintmachine.tweaks.compat.PonderFocusRules;
import com.mojang.logging.LogUtils;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import org.slf4j.Logger;

/**
 * Opens Ponder on the lesson for the gun or round that was hovered ({@link PonderFocusRules}), instead of the first of
 * all twelve guns' (or six rounds') lessons. Called by {@code PonderUIFocusMixin} with the screen {@code PonderUI.of}
 * just built. Ponder's fields are reached by name ({@code scenes}, {@code index}, {@code lazyIndex}; Ponder is MIT), so
 * the pack needs no compile-time Ponder; if they ever change, this does nothing and logs it once.
 */
public final class PonderFocus {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static Field scenes;
    private static Field index;
    private static Field lazyIndex;
    private static Method getId;
    private static Method startWithValue;
    private static boolean broken;

    private PonderFocus() {
    }

    public static void focus(Object ui, ItemStack stack) {
        if (broken || ui == null || stack == null || stack.isEmpty()) {
            return;
        }
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        if (custom == null) {
            return;
        }
        CompoundTag tag = custom.copyTag();
        String wanted = PonderFocusRules.wanted(BuiltInRegistries.ITEM.getKey(stack.getItem()).toString(),
                k -> tag.contains(k, Tag.TAG_STRING) ? tag.getString(k) : null);
        if (wanted == null) {
            return;
        }
        try {
            if (scenes == null) {
                Class<?> c = ui.getClass();
                while (c != null && !hasField(c, "scenes")) {
                    c = c.getSuperclass();
                }
                if (c == null) {
                    throw new NoSuchFieldException("scenes");
                }
                scenes = open(c.getDeclaredField("scenes"));
                index = open(c.getDeclaredField("index"));
                lazyIndex = open(c.getDeclaredField("lazyIndex"));
            }
            List<?> list = (List<?>) scenes.get(ui);
            List<String> paths = new ArrayList<>(list.size());
            for (Object scene : list) {
                if (getId == null) {
                    getId = scene.getClass().getMethod("getId");
                }
                paths.add(((ResourceLocation) getId.invoke(scene)).getPath());
            }
            int i = PonderFocusRules.indexOf(paths, wanted);
            if (i <= 0) {
                return;
            }
            index.setInt(ui, i);
            Object lerp = lazyIndex.get(ui);
            if (startWithValue == null) {
                startWithValue = lerp.getClass().getMethod("startWithValue", double.class);
            }
            startWithValue.invoke(lerp, (double) i);
        } catch (ReflectiveOperationException | RuntimeException e) {
            broken = true;
            LOGGER.warn(
                    "[Pack Tweaks] Couldn't open Ponder on the hovered item's own lesson; it opens on the first one",
                    e);
        }
    }

    private static boolean hasField(Class<?> c, String name) {
        for (Field f : c.getDeclaredFields()) {
            if (f.getName().equals(name)) {
                return true;
            }
        }
        return false;
    }

    private static Field open(Field f) {
        f.setAccessible(true);
        return f;
    }
}
