package dev.propulsionteam.computed.client;

import dev.propulsionteam.computed.client.editor.ComputerEditorScreen;
import dev.propulsionteam.computed.network.SaveGraphPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ClientScreens {
    private ClientScreens() {}

    public static void openComputerEditor(BlockPos pos, byte[] graph) {
        Minecraft.getInstance().setScreen(new ComputerEditorScreen(graph,
                data -> PacketDistributor.sendToServer(new SaveGraphPayload(pos, data))));
    }
}
