package com.mintmachine.tweaks.storage.client;

import com.mintmachine.tweaks.storage.StorageContent;
import net.minecraft.world.item.Item;
import net.p3pp3rf1y.sophisticatedbackpacks.compat.curios.BackpackCurioRenderer;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;

/** Loaded only with Curios. */
final class WornBackpacks {
    private WornBackpacks() {}

    static void register() {
        for (Item backpack : StorageContent.items(StorageContent.Storage::backpackItem)) {
            CuriosRendererRegistry.register(backpack, BackpackCurioRenderer::new);
        }
    }
}
