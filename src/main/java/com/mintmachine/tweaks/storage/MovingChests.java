package com.mintmachine.tweaks.storage;

import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries;
import java.util.stream.Stream;
import net.minecraft.world.level.block.Block;
import net.p3pp3rf1y.sophisticatedstorage.block.ChestBlock;
import net.p3pp3rf1y.sophisticatedstorage.init.ModBlocks;

/**
 * Sophisticated's Create add-on already carries our storage, and Botania's, on contraptions. Only how the two halves of
 * a double chest turn and mirror with one it sets for its own chests alone; the others get the same. Loaded only with
 * Create.
 */
final class MovingChests {
    private MovingChests() {}

    static void register() {
        var transformers = MovedBlockTransformerRegistries.BLOCK_TRANSFORMERS;
        var likeNetherite = transformers.get(ModBlocks.NETHERITE_CHEST.get());
        if (likeNetherite == null) {
            return; // without the add-on
        }
        Stream<Block> botanias = Stream.concat(
                        Stream.of(StorageFamily.MANASTEEL),
                        Stream.of(StorageMetal.values())
                                .filter(StorageMetal::isBotanias)
                                .map(StorageFamily::of))
                .map(family -> family.block("chest"));
        Stream.concat(Stream.of(StorageContent.blocks(StorageContent.Storage::chest)), botanias)
                .filter(chest -> chest instanceof ChestBlock && transformers.get(chest) == null)
                .forEach(chest -> transformers.register(chest, likeNetherite));
    }
}
