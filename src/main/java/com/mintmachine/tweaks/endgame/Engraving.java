package com.mintmachine.tweaks.endgame;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** What a Sovereign is engraved with: the name of the player who struck it and the in-game day ({@link GameDays}). */
public record Engraving(String name, long day) {
    public static final Codec<Engraving> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(Engraving::name),
            Codec.LONG.fieldOf("day").forGetter(Engraving::day)).apply(i, Engraving::new));

    public static final StreamCodec<ByteBuf, Engraving> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, Engraving::name,
            ByteBufCodecs.VAR_LONG, Engraving::day,
            Engraving::new);
}
