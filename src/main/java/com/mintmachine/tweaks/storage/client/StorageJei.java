package com.mintmachine.tweaks.storage.client;

import com.mintmachine.tweaks.PackTweaks;
import com.mintmachine.tweaks.storage.StorageContent;
import com.mintmachine.tweaks.storage.SophisticatedMods;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.p3pp3rf1y.sophisticatedstorage.item.StorageBlockItem;
import net.p3pp3rf1y.sophisticatedstorage.item.WoodStorageBlockItem;

/** Lists chests and barrels of every wood and colour as items of their own. JEI finds this class by itself. */
@JeiPlugin
public class StorageJei implements IModPlugin {
    private static final ISubtypeInterpreter<ItemStack> WOOD_AND_COLOURS = new ISubtypeInterpreter<>() {
        @Override
        public Object getSubtypeData(ItemStack stack, UidContext context) {
            Optional<String> wood = WoodStorageBlockItem.getWoodType(stack).map(WoodType::name);
            return List.of(
                    wood,
                    StorageBlockItem.getMainColorFromComponentHolder(stack),
                    StorageBlockItem.getAccentColorFromComponentHolder(stack));
        }

        @Override
        public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
            return getSubtypeData(stack, context).toString();
        }
    };

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "storage");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        if (!SophisticatedMods.areInstalled()) {
            return;
        }
        for (StorageContent.Storage storage : StorageContent.all()) {
            registration.registerSubtypeInterpreter(storage.chestItem().get(), WOOD_AND_COLOURS);
            registration.registerSubtypeInterpreter(storage.barrelItem().get(), WOOD_AND_COLOURS);
        }
        for (Item item : StorageContent.limitedBarrelItems()) {
            registration.registerSubtypeInterpreter(item, WOOD_AND_COLOURS);
        }
        // Shulker boxes have no wood, only colours
        for (Item item : StorageContent.shulkerBoxItems()) {
            registration.registerSubtypeInterpreter(item, WOOD_AND_COLOURS);
        }
    }
}
