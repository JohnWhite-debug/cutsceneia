package com.exemplo.cutsceneia;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.util.Random;

public class CutsceneScreen extends Screen {
    private static final Identifier PRINT = new Identifier("cutsceneia", "print");
    private static final long TEMPO_FALA = 3000; // milissegundos

    private final NativeImageBackedTexture textura;
    private final Cena cena;
    private final Random random = new Random();
    private long inicio = -1;
    private int ultimaFala = -1;

    public CutsceneScreen(NativeImage print, Cena cena) {
        super(new LiteralText("Cutscene"));
        this.textura = new NativeImageBackedTexture(print);
        this.cena = cena;
    }

    @Override
    public void render(MatrixStack matrices, int mouseX, int mouseY, float delta) {
        if (inicio < 0) {
            inicio = Util.getMeasuringTimeMs();
            client.getTextureManager().registerTexture(PRINT, textura);
        }
        long passado = Util.getMeasuringTimeMs() - inicio;
        int fala = (int) (passado / TEMPO_FALA);
        if (fala >= cena.falas.length) {
            onClose();
            return;
        }

        // Zoom que vai aumentando
        float progresso = (float) passado / (TEMPO_FALA * cena.falas.length);
        float zoom = 1.05f + progresso * 0.8f;
        int w = (int) (width * zoom);
        int h = (int) (height * zoom);
        int x = (width - w) / 2;
        int y = (height - h) / 2;

        // Tremida no comeco de cada fala
        if (passado % TEMPO_FALA < 400) {
            x += random.nextInt(9) - 4;
            y += random.nextInt(9) - 4;
        }

        fill(matrices, 0, 0, width, height, 0xFF000000);
        client.getTextureManager().bindTexture(PRINT);
        drawTexture(matrices, x, y, w, h, 0, 0, 1, 1, 1, 1);

        // Faixas pretas de cinema
        int faixa = height / 7;
        fill(matrices, 0, 0, width, faixa, 0xFF000000);
        fill(matrices, 0, height - faixa, width, height, 0xFF000000);

        String texto = cena.falas[fala];
        textRenderer.drawWithShadow(matrices, texto,
                (width - textRenderer.getWidth(texto)) / 2f, height - faixa / 2f - 4, 0xFFFF55);
        textRenderer.drawWithShadow(matrices, "IA ASSUMIU O CONTROLE", 8, faixa / 2f - 4, 0xFF5555);

        // O som toca depois que o jogo ja pausou, senao ele seria pausado junto
        if (fala != ultimaFala && passado % TEMPO_FALA > 150) {
            ultimaFala = fala;
            client.getSoundManager().play(
                    PositionedSoundInstance.master(cena.som, 0.8f + random.nextFloat() * 0.4f));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public void removed() {
        textura.close();
    }
}
