package dev.propulsionteam.computed.network;

import java.io.IOException;

import dev.propulsionteam.computed.content.blocks.ComputerBlockEntity;
import dev.propulsionteam.computed.graph.GraphCodec;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ComputedNetworking {
    private static final String PROTOCOL = "1";
    public static final int MAX_GRAPH_BYTES = 256 * 1024;
    private static final double MAX_EDIT_DISTANCE_SQ = 8.0 * 8.0;

    private ComputedNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(PROTOCOL);
        registrar.playToClient(OpenComputerPayload.TYPE, OpenComputerPayload.CODEC, ClientPayloadHandler::handleOpen);
        registrar.playToServer(SaveGraphPayload.TYPE, SaveGraphPayload.CODEC, ComputedNetworking::handleSave);
    }

    private static void handleSave(SaveGraphPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)) {
                return;
            }
            var level = player.level();
            if (!level.isLoaded(payload.pos())
                    || player.distanceToSqr(payload.pos().getCenter()) > MAX_EDIT_DISTANCE_SQ
                    || !(level.getBlockEntity(payload.pos()) instanceof ComputerBlockEntity computer)) {
                return;
            }
            try {
                GraphCodec.decode(payload.graph());
            } catch (IOException | RuntimeException e) {
                return;
            }
            computer.setGraphData(payload.graph());
        });
    }
}
