package com.mintmachine.tweaks.mixin;

import java.util.Map;

import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.Property;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The properties a {@link StateDefinition.Builder} has collected so far, by name (a plain, changeable map). */
@Mixin(StateDefinition.Builder.class)
public interface StateDefinitionBuilderAccessor {
    @Accessor("properties")
    Map<String, Property<?>> mintmachine_tweaks$properties();
}
