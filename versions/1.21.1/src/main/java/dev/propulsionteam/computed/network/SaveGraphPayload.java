package dev.propulsionteam.computed.network;

import dev.propulsionteam.computed.Computed;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SaveGraphPayload(BlockPos pos, byte[] graph) implements CustomPacketPayload {
    public static final Type<SaveGraphPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Computed.MOD_ID, "save_graph"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SaveGraphPayload> CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, SaveGraphPayload::pos,
            ByteBufCodecs.byteArray(ComputedNetworking.MAX_GRAPH_BYTES), SaveGraphPayload::graph,
            SaveGraphPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
