package com.mintmachine.tweaks.threads.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;

/**
 * Adds nothing itself: it names the classes for {@link SharedListsPlugin}, which makes their lists safe for several
 * threads. The fields are in {@link com.mintmachine.tweaks.threads.SharedListsTable}. Interfaces go to
 * {@link SharedListsInterfaceMixin}: a single one here and Mixin leaves out the whole mixin.
 */
@Pseudo
@Mixin(
        targets = {
            "com.vomiter.sophisticatedairtank.common.BackpackForgeEvent",
            "noobanidus.mods.lootr.common.api.replacement.BlockReplacementMap",
            "com.tacz.guns.entity.sync.core.DataHolder",
            "com.tacz.guns.util.HitboxHelper",
            "org.antarcticgardens.cna.content.electricity.network.NetworkTicker",
            "com.mrh0.createaddition.energy.network.WireGraph",
            "dev.khloeleclair.create.additionallogistics.common.content.kinetics.lazy.base.AbstractLowEntityKineticBlockEntity",
            "com.jesz.createdieselgenerators.events.GameEvents",
            "moth.boxxed.panels.api.network.ModulesNetworkManager",
            "net.liukrast.deployer.lib.logistics.board.PanelUpdateQueue",
            "net.liukrast.deployer.lib.logistics.packagerLink.LogisticsGenericManager",
            "plus.dragons.createenchantmentindustry.integration.apothic_enchanting.common.processing.infuser.InfuserBlockEntity",
            "plus.dragons.createdragonsplus.integration.simulated.common.fluids.tank.FragileFluidTankImpactDispatcher",
            "com.pedrorok.hypertube.core.travel.TravelManager",
            "com.hlysine.create_power_loader.content.ChunkLoadManager",
            "ace.flight.redstone.ProxySignalAggregation",
            "com.mred231.aeroworks.content.gyroscope.GyroscopeController",
            "org.patryk3211.powergrid.electricity.transformer.NetherTransformerBlockEntity",
            "org.patryk3211.powergrid.electricity.transformer.TransformerCoreBlock",
            "org.patryk3211.powergrid.electricity.wire.EntityWireInteraction",
            "org.patryk3211.powergrid.electricity.wire.JunctionWireEndpoint",
            "net.multyfora.sta.pipe.PipePressure",
            "net.multyfora.sta.pipe.SteamNetwork",
            "net.multyfora.sta.cable.CableShock",
            "net.multyfora.sta.reactor.HydrogenClouds",
            "net.multyfora.sta.burns.SteamBurns",
            "net.multyfora.sta.siren.NukeWarnings",
            "net.multyfora.sta.nuke.NukeEffects",
            "net.multyfora.sta.compat.sable.SableThrust",
            "com.hollingsworth.arsnouveau.common.block.tile.BrazierRelayTile",
            "com.hollingsworth.arsnouveau.api.ritual.RitualEventQueue",
            "com.hollingsworth.arsnouveau.api.recipe.MultiRecipeWrapper",
            "com.hollingsworth.arsnouveau.api.ArsNouveauAPI",
            "alexthw.ars_elemental.common.glyphs.MethodCarianPhalanx",
            "alexthw.starbunclemania.common.block.fluids.FluidSourcelinkTile",
            "com.mintmachine.facio.work.ReflectRunners",
            "com.appliedastralsorcery.gateway.GatewayWorkBudget",
            "alabaster.hearthandharvest.common.block.entity.ScarecrowBlockEntity",
            "com.leclowndu93150.heavier_weapons.knockback.KnockbackDelayManager",
            "com.leclowndu93150.heavier_weapons.stun.StunManager",
            "net.silentchaos512.gear.gear.material.MaterialInstance",
            "net.silentchaos512.gear.gear.material.MaterialCategories",
            "net.silentchaos512.gear.api.part.PartType",
            "com.Apothic0n.MoltenVents.core.objects.ActiveMoltenBlockEntity",
            "com.mcwfences.kikoz.objects.MetalFence",
            "com.mcwfences.kikoz.objects.MetalFenceMiddle",
            "de.cristelknight.doapi.common.util.ChairUtil",
            "com.radaeli.sophisticatedbackpacksdigitalstoragesexpansion.upgrade.AlchemyService",
            "org.moddingx.libx.impl.BlockEntityUpdateQueue"
        },
        remap = false)
abstract class SharedListsMixin {}
