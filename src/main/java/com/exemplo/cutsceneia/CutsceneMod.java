package com.exemplo.cutsceneia;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.InputUtil;
import net.minecraft.client.util.ScreenshotUtils;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class CutsceneMod implements ClientModInitializer {
    // Intervalo entre invasoes, em segundos
    private static final int MINIMO = 60;
    private static final int MAXIMO = 180;

    private final Random random = new Random();
    private int ticksRestantes;

    @Override
    public void onInitializeClient() {
        sortearTempo();

        KeyBinding teste = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.cutsceneia.teste", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_K, "category.cutsceneia"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean apertou = false;
            while (teste.wasPressed()) apertou = true;

            // So conta o tempo quando voce esta jogando, sem menu aberto
            if (client.world == null || client.player == null || client.currentScreen != null) return;

            if (apertou || --ticksRestantes <= 0) {
                invadir(client);
                sortearTempo();
            }
        });
    }

    private void sortearTempo() {
        ticksRestantes = (MINIMO + random.nextInt(MAXIMO - MINIMO + 1)) * 20;
    }

    private void invadir(MinecraftClient client) {
        NativeImage print = ScreenshotUtils.takeScreenshot(
                client.getWindow().getFramebufferWidth(),
                client.getWindow().getFramebufferHeight(),
                client.getFramebuffer());
        client.openScreen(new CutsceneScreen(print, Cena.sortear(random)));
    }
}
