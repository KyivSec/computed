package dev.propulsionteam.computed.content.blocks;

import dev.propulsionteam.computed.content.ComputedRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ComputerBlockEntity extends BlockEntity {
    private static final String GRAPH_TAG = "graph";

    private final int[] outputs = new int[6];
    private byte[] graphData = new byte[0];

    public ComputerBlockEntity(BlockPos pos, BlockState state) {
        super(ComputedRegistries.COMPUTER_BLOCK_ENTITY.get(), pos, state);
    }

    public byte[] graphData() {
        return graphData;
    }

    public void setGraphData(byte[] data) {
        graphData = data.clone();
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putByteArray(GRAPH_TAG, graphData);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        graphData = tag.getByteArray(GRAPH_TAG);
    }

    public void applyOutputs(int[] next) {
        boolean changed = false;
        for (int i = 0; i < outputs.length; i++) {
            if (outputs[i] != next[i]) {
                outputs[i] = next[i];
                changed = true;
            }
        }
        if (changed && level != null) {
            level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        }
    }

    public int output(Direction side) {
        return outputs[side.get3DDataValue()];
    }

    public boolean isCreative() {
        return getBlockState().is(ComputedRegistries.CREATIVE_COMPUTER_BLOCK.get());
    }

    public void runCommand(String text) {
        if (!isCreative() || text == null || text.isBlank() || !(level instanceof ServerLevel serverLevel)) {
            return;
        }
        String command = text.startsWith("/") ? text.substring(1) : text;
        if (command.isBlank()) {
            return;
        }
        MinecraftServer server = serverLevel.getServer();
        var source = server.createCommandSourceStack()
                .withLevel(serverLevel)
                .withPosition(Vec3.atCenterOf(worldPosition))
                .withPermission(4)
                .withSuppressedOutput();
        server.getCommands().performPrefixedCommand(source, command);
    }
}
