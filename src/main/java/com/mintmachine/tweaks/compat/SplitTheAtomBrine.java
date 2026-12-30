package com.mintmachine.tweaks.compat;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import com.mintmachine.tweaks.PackTweaks;

import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

/**
 * Split the Atom 0.7.1 adds a {@code brinelogged} property to every block that has {@code waterlogged}, so that its
 * Mineral Brine can fill slabs, stairs and machines the way water does. That doubles the states of every
 * waterloggable block in the game: in this pack about 840,000 extra block states (2.17 million instead of 1.33
 * million), which costs start-up time (models, caches) and memory. This leaves the property out again. Split the Atom
 * checks {@code hasProperty} everywhere it uses it, so it keeps working; brine just can't go into those blocks.
 * Mineral Brine itself and brine + lava making pegmatite don't depend on it. A block saved as brine-filled loads as
 * water-filled.
 * <p>
 * To keep Split the Atom's behaviour, start the game with {@code -Dmintmachine.keepBrinelogged=true}.
 */
public final class SplitTheAtomBrine {
    private static final String NAME = "brinelogged";
    private static final boolean KEEP = Boolean.getBoolean("mintmachine.keepBrinelogged");
    private static final AtomicInteger LEFT_OUT = new AtomicInteger();

    private SplitTheAtomBrine() {
    }

    /** Called for every block as it builds its state definition, with the properties it has collected. */
    public static void beforeStatesAreMade(Map<String, Property<?>> properties) {
        if (KEEP) {
            return;
        }
        Property<?> brine = properties.get(NAME);
        // Only Split the Atom's: a boolean named "brinelogged" on a block that also has "waterlogged"
        if (brine instanceof BooleanProperty
                && properties.get(BlockStateProperties.WATERLOGGED.getName()) == BlockStateProperties.WATERLOGGED) {
            properties.remove(NAME);
            LEFT_OUT.incrementAndGet();
        }
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((FMLCommonSetupEvent event) -> {
            if (KEEP) {
                PackTweaks.LOG.info(
                        "[Pack Tweaks] Split the Atom: brinelogging kept (-Dmintmachine.keepBrinelogged=true)");
            } else {
                PackTweaks.LOG.info(
                        "[Pack Tweaks] Split the Atom: left the brinelogged property out of {} waterloggable "
                                + "block(s)",
                        LEFT_OUT.get());
            }
        });
    }
}
