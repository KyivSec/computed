package dev.propulsionteam.computed.network;

import dev.propulsionteam.computed.client.ClientScreens;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ClientPayloadHandler {
    private ClientPayloadHandler() {}

    public static void handleOpen(OpenComputerPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> ClientScreens.openComputerEditor(payload.pos(), payload.graph()));
    }
}
