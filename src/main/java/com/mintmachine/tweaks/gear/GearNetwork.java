package com.mintmachine.tweaks.gear;

import com.mintmachine.tweaks.PackTweaks;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Tells the server that a player swung a blade or pressed Cataclysm's helmet or boots key. The server decides what
 * happens.
 */
public final class GearNetwork {
    public static final int SWING = 0;
    public static final int HELMET = 1;
    public static final int BOOTS = 2;

    public record Act(int what) implements CustomPacketPayload {
        public static final Type<Act> TYPE =
                new Type<>(ResourceLocation.fromNamespaceAndPath(PackTweaks.MOD_ID, "gear_act"));
        static final StreamCodec<ByteBuf, Act> CODEC =
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Act::what, Act::new);

        @Override
        public Type<Act> type() {
            return TYPE;
        }
    }

    private GearNetwork() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener(RegisterPayloadHandlersEvent.class, event -> event.registrar("1").optional()
                .playToServer(Act.TYPE, Act.CODEC, (act, context) -> {
                    if (!(context.player() instanceof ServerPlayer player) || !player.isAlive()) {
                        return;
                    }
                    switch (act.what()) {
                        case SWING -> {
                            if (ModList.get().isLoaded("botania")) {
                                BotaniaPowers.beam(player);
                            }
                        }
                        case HELMET -> GearPowers.helmetKey(player);
                        case BOOTS -> GearPowers.bootsKey(player);
                        default -> {
                        }
                    }
                }));
    }
}
