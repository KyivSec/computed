package dev.propulsionteam.computed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.propulsionteam.computed.content.monitors.MonitorBlockEntity;
import dev.propulsionteam.computed.ScreenMetrics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import org.joml.Matrix4f;

public class MonitorBlockEntityRenderer implements BlockEntityRenderer<MonitorBlockEntity> {

    private static final float BACKGROUND_FORWARD_OFFSET = 0.0020f;

    public MonitorBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {}

    @Override
    public void render(MonitorBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource bufferSource,
                       int packedLight, int packedOverlay) {
        if (be.getXIndex() != 0 || be.getYIndex() != 0) return;

        int blocksW = be.getWidth();
        int blocksH = be.getHeight();
        Direction facing = be.getFront();
        Direction right = be.getRight();
        Direction gridDown = be.getDown();

        float cx = 0.5f
                + (blocksW - 1) * 0.5f * right.getStepX()
                + (blocksH - 1) * 0.5f * gridDown.getStepX()
                + 0.5f * facing.getStepX();
        float cy = 0.5f
                + (blocksW - 1) * 0.5f * right.getStepY()
                + (blocksH - 1) * 0.5f * gridDown.getStepY()
                + 0.5f * facing.getStepY();
        float cz = 0.5f
                + (blocksW - 1) * 0.5f * right.getStepZ()
                + (blocksH - 1) * 0.5f * gridDown.getStepZ()
                + 0.5f * facing.getStepZ();

        pose.pushPose();
        pose.translate(cx, cy, cz);

        applyScreenRotation(pose, right, gridDown, facing);

        float inset = ScreenMetrics.BEZEL_MODEL_PIXELS / (float) ScreenMetrics.MODEL_PIXELS_PER_BLOCK;
        float usableW = Math.max(0.001f, blocksW - inset * 2f);
        float usableH = Math.max(0.001f, blocksH - inset * 2f);
        pose.translate(-blocksW / 2f + inset, -blocksH / 2f + inset, 0f);
        Matrix4f screenMat = new Matrix4f(pose.last().pose());
        VertexConsumer bgConsumer = bufferSource.getBuffer(RenderType.gui());
        fillBlockSpace(layer(screenMat, BACKGROUND_FORWARD_OFFSET), bgConsumer, 0, 0, usableW, usableH, 0xFF000000);

        pose.popPose();
    }

    private static Matrix4f layer(Matrix4f mat, float forwardOffset) {
        return new Matrix4f(mat).translate(0f, 0f, -forwardOffset);
    }

    private static void applyScreenRotation(PoseStack pose, Direction right, Direction gridDown, Direction facing) {

        float rx = right.getStepX(),    ry = right.getStepY(),    rz = right.getStepZ();
        float dx = -gridDown.getStepX(), dy = -gridDown.getStepY(), dz = -gridDown.getStepZ();
        float fx = -facing.getStepX(),  fy = -facing.getStepY(),  fz = -facing.getStepZ();
        Matrix4f rot = new Matrix4f().set(new float[] {
                rx, ry, rz, 0f,
                dx, dy, dz, 0f,
                fx, fy, fz, 0f,
                0f, 0f, 0f, 1f
        });
        pose.mulPose(rot);
    }

    private static void fillBlockSpace(Matrix4f mat, VertexConsumer vc, float x1, float y1, float x2, float y2, int argb) {
        emitQuad(mat, vc, x1, y1, x2, y2, argb);
    }

    private static void emitQuad(Matrix4f mat, VertexConsumer vc, float x1, float y1, float x2, float y2, int argb) {
        float a = ((argb >> 24) & 0xFF) / 255f;
        float r = ((argb >> 16) & 0xFF) / 255f;
        float g = ((argb >>  8) & 0xFF) / 255f;
        float b = ((argb      ) & 0xFF) / 255f;
        if (a == 0f) return;
        vc.addVertex(mat, x1, y2, 0).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y2, 0).setColor(r, g, b, a);
        vc.addVertex(mat, x2, y1, 0).setColor(r, g, b, a);
        vc.addVertex(mat, x1, y1, 0).setColor(r, g, b, a);
    }
}
