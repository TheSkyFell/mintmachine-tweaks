package com.mintmachine.tweaks.threads;

import java.util.HashMap;
import java.util.Map;

/**
 * The lists of other mods that Tessellate's threads may use at the same moment: one line a class, with the fields it
 * fills (ArsNouveauAPI fills one of another class). A plus means the map's own lists, sets and maps need it too. Found
 * on 2026-12-31 in two ways: a stress world that stops a thread right before it touches a collection and notes who else
 * comes by, and a search of the mods with an open licence for plain static lists that ticking blocks and mobs change.
 * The ones Tessellate patches itself (Create, Sable, AE2 and others) are not here.
 *
 * <p>A class named here must also be a target of {@link com.mintmachine.tweaks.threads.mixin.SharedListsMixin}, or
 * of SharedListsInterfaceMixin there if it is an interface.
 */
public final class SharedListsTable {
    private static final String TABLE = """
            # Sophisticated Air Tank: every block update adds to it
            com.vomiter.sophisticatedairtank.common.BackpackForgeEvent delayedTasks
            # Lootr: which block replaces which
            noobanidus.mods.lootr.common.api.replacement.BlockReplacementMap ignoredBlocks replacements
            # TaCZ: an entity's gun data (see also TaczChangedEntitiesMixin)
            com.tacz.guns.entity.sync.core.DataHolder dataMap
            # TaCZ: where players were, for bullets
            com.tacz.guns.util.HitboxHelper PLAYER_POSITION
            # Create: New Age
            org.antarcticgardens.cna.content.electricity.network.NetworkTicker networks+
            # Create Crafts & Additions
            com.mrh0.createaddition.energy.network.WireGraph GRAPHS
            # Create: Additional Logistics
            dev.khloeleclair.create.additionallogistics.common.content.kinetics.lazy.base.AbstractLowEntityKineticBlockEntity dirtyPositions
            # Create: Diesel Generators
            com.jesz.createdieselgenerators.events.GameEvents toExplode+
            # Dash Panels
            moth.boxxed.panels.api.network.ModulesNetworkManager ALL+
            # Deployer
            net.liukrast.deployer.lib.logistics.board.PanelUpdateQueue QUEUES
            net.liukrast.deployer.lib.logistics.packagerLink.LogisticsGenericManager SUMMARIES ACCURATE_SUMMARIES
            # Create: Enchantment Industry
            plus.dragons.createenchantmentindustry.integration.apothic_enchanting.common.processing.infuser.InfuserBlockEntity CACHED_RECIPES
            # Create: Dragons Plus
            plus.dragons.createdragonsplus.integration.simulated.common.fluids.tank.FragileFluidTankImpactDispatcher PENDING+
            # Create: Hypertubes
            com.pedrorok.hypertube.core.travel.TravelManager travelDataMap
            # Create: Power Loader
            com.hlysine.create_power_loader.content.ChunkLoadManager unforceQueue savedForcedChunks
            # Create: Flight Control
            ace.flight.redstone.ProxySignalAggregation TARGETS+
            # Aeroworks
            com.mred231.aeroworks.content.gyroscope.GyroscopeController INSTANCES
            # Create: Power Grid
            org.patryk3211.powergrid.electricity.transformer.NetherTransformerBlockEntity TRANSFORMERS
            org.patryk3211.powergrid.electricity.transformer.TransformerCoreBlock SCHEDULED_TRANSFORMATIONS
            org.patryk3211.powergrid.electricity.wire.EntityWireInteraction DATA TOUCHING
            org.patryk3211.powergrid.electricity.wire.JunctionWireEndpoint JUNCTION_NODES
            # Split the Atom
            net.multyfora.sta.pipe.PipePressure CONNECTIONS
            net.multyfora.sta.pipe.SteamNetwork LEVELS
            net.multyfora.sta.cable.CableShock NEXT_TOUCH
            net.multyfora.sta.reactor.HydrogenClouds CLOUDS+
            net.multyfora.sta.burns.SteamBurns ZONES+ EXPOSURE
            net.multyfora.sta.siren.NukeWarnings THREATS+
            net.multyfora.sta.nuke.NukeEffects ACTIVE RECENT
            net.multyfora.sta.compat.sable.SableThrust PUSHES+
            # Ars Nouveau
            com.hollingsworth.arsnouveau.common.block.tile.BrazierRelayTile relayingTraversed
            com.hollingsworth.arsnouveau.api.ritual.RitualEventQueue posMap+
            com.hollingsworth.arsnouveau.api.recipe.MultiRecipeWrapper RECIPE_CACHE
            com.hollingsworth.arsnouveau.api.ArsNouveauAPI RECIPE_CACHE
            # Ars Elemental
            alexthw.ars_elemental.common.glyphs.MethodCarianPhalanx PLAYER_PHALANX_MAP+
            # Starbuncle Mania
            alexthw.starbunclemania.common.block.fluids.FluidSourcelinkTile cache
            # Ars Facio
            com.mintmachine.facio.work.ReflectRunners CACHE
            # Applied Astral Sorcery
            com.appliedastralsorcery.gateway.GatewayWorkBudget FORMATTING SEARCHING CHUNKS
            # The Aether
            com.aetherteam.aether.block.FreezingBlock cachedBlocks cachedResults
            # Hearth and Harvest
            alabaster.hearthandharvest.common.block.entity.ScarecrowBlockEntity HAUNTED+ SCARECROWS+
            # Heavier Weapons
            com.leclowndu93150.heavier_weapons.knockback.KnockbackDelayManager held
            com.leclowndu93150.heavier_weapons.stun.StunManager states
            # Silent Gear
            net.silentchaos512.gear.gear.material.MaterialInstance QUICK_CACHE
            net.silentchaos512.gear.gear.material.MaterialCategories CACHE
            net.silentchaos512.gear.api.part.PartType ITEM_CACHE
            # Molten Vents
            com.Apothic0n.MoltenVents.core.objects.ActiveMoltenBlockEntity readBlocks conductiveMap convertibleMap
            # Macaw's Fences
            com.mcwfences.kikoz.objects.MetalFence SHAPE_CACHE COLLISION_SHAPE_CACHE
            com.mcwfences.kikoz.objects.MetalFenceMiddle SHAPE_CACHE COLLISION_SHAPE_CACHE
            # Let's Do API
            de.cristelknight.doapi.common.util.ChairUtil CHAIRS+
            # Sophisticated Backpacks Digital Storages Expansion
            com.radaeli.sophisticatedbackpacksdigitalstoragesexpansion.upgrade.AlchemyService ACTIVE
            # LibX
            org.moddingx.libx.impl.BlockEntityUpdateQueue updateQueue+
            """;

    private static final Map<String, Map<String, Boolean>> FIELDS = read();

    private SharedListsTable() {}

    private static Map<String, Map<String, Boolean>> read() {
        Map<String, Map<String, Boolean>> fields = new HashMap<>();
        TABLE.lines().filter(line -> !line.startsWith("#")).forEach(line -> {
            String[] words = line.split(" ");
            Map<String, Boolean> ofClass = fields.computeIfAbsent(words[0], name -> new HashMap<>());
            for (int i = 1; i < words.length; i++) {
                boolean deep = words[i].endsWith("+");
                ofClass.put(deep ? words[i].substring(0, words[i].length() - 1) : words[i], deep);
            }
        });
        return fields;
    }

    /** Class name to its fields; the value says whether what is in the map is shared too. */
    public static Map<String, Map<String, Boolean>> fields() {
        return FIELDS;
    }
}
