package dev.ultrasmooth;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import org.lwjgl.glfw.GLFW;

import java.util.Arrays;

public class UltraSmoothClient implements ClientModInitializer {
    private static final int SAMPLE_COUNT = 120;
    private static final double[] FRAME_TIMES = new double[SAMPLE_COUNT];
    private static int sampleIndex = 0;
    private static int samplesRecorded = 0;
    private static long lastFrameNanos = 0L;
    private static boolean visible = true;
    private static boolean toggleWasDown = false;

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register(this::renderHud);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.getWindow() == null) return;
            boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_F8) == GLFW.GLFW_PRESS;
            if (down && !toggleWasDown) visible = !visible;
            toggleWasDown = down;
        });
    }

    private void renderHud(MatrixStack matrices, float tickDelta) {
        long now = System.nanoTime();
        if (lastFrameNanos != 0L) {
            double ms = (now - lastFrameNanos) / 1_000_000.0;
            if (ms > 0.0 && ms < 1000.0) {
                FRAME_TIMES[sampleIndex] = ms;
                sampleIndex = (sampleIndex + 1) % SAMPLE_COUNT;
                if (samplesRecorded < SAMPLE_COUNT) samplesRecorded++;
            }
        }
        lastFrameNanos = now;

        if (!visible) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client == null || client.textRenderer == null) return;

        double average = averageFrameTime();
        double worst = worstFrameTime();
        int fps = client.getCurrentFps();

        String line1 = "UltraSmooth | F8: hide";
        String line2 = "FPS: " + fps + " | Frame: " + format(average) + " ms avg";
        String line3 = "Worst recent frame: " + format(worst) + " ms";

        int x = 6;
        int y = 6;
        client.textRenderer.drawWithShadow(matrices, line1, x, y, 0xFFFFFF);
        client.textRenderer.drawWithShadow(matrices, line2, x, y + 11, 0xFFFFFF);
        client.textRenderer.drawWithShadow(matrices, line3, x, y + 22, 0xFFCC66);
    }

    private static double averageFrameTime() {
        if (samplesRecorded == 0) return 0.0;
        double total = 0.0;
        for (int i = 0; i < samplesRecorded; i++) total += FRAME_TIMES[i];
        return total / samplesRecorded;
    }

    private static double worstFrameTime() {
        if (samplesRecorded == 0) return 0.0;
        double worst = 0.0;
        for (int i = 0; i < samplesRecorded; i++) worst = Math.max(worst, FRAME_TIMES[i]);
        return worst;
    }

    private static String format(double value) {
        return String.format(java.util.Locale.ROOT, "%.1f", value);
    }
}
