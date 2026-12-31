package dev.vrview;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record State(String text, boolean inventory) implements CustomPacketPayload {
    public static final Type<State> TYPE = new Type<>(Identifier.fromNamespaceAndPath("vrview", "state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, State> CODEC = StreamCodec.composite(
        ByteBufCodecs.STRING_UTF8, State::text, ByteBufCodecs.BOOL, State::inventory, State::new);
    @Override public Type<State> type() { return TYPE; }
}
