package dev.vrfound;

import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public final class Net {
    public record Hello(boolean vr) implements CustomPacketPayload {
        public static final Type<Hello> TYPE = new Type<>(Identifier.fromNamespaceAndPath("vrfound", "hello"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Hello> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, Hello::vr, Hello::new);
        @Override public Type<Hello> type() { return TYPE; }
    }

    public record VrList(List<UUID> players) implements CustomPacketPayload {
        public static final Type<VrList> TYPE = new Type<>(Identifier.fromNamespaceAndPath("vrfound", "list"));
        public static final StreamCodec<RegistryFriendlyByteBuf, VrList> CODEC =
            StreamCodec.composite(UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs.list()), VrList::players, VrList::new);
        @Override public Type<VrList> type() { return TYPE; }
    }
}
