package com.exemplo.cutsceneia;

import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

import java.util.Random;

public class Cena {
    public final SoundEvent som;
    public final String[] falas;

    private Cena(SoundEvent som, String... falas) {
        this.som = som;
        this.falas = falas;
    }

    // Adicione suas cenas aqui! Formato: som, fala 1, fala 2, fala 3...
    private static final Cena[] CENAS = {
        new Cena(SoundEvents.ENTITY_VILLAGER_NO,
                "Aldeão: A gente precisa conversar.",
                "Steve: Agora? Eu tô minerando.",
                "Aldeão: Você nunca tem tempo pra mim!"),
        new Cena(SoundEvents.ENTITY_PIG_AMBIENT,
                "Porco: Eu vi o que você comeu ontem.",
                "Steve: Eu posso explicar...",
                "Porco: Era o meu primo, Steve."),
        new Cena(SoundEvents.ENTITY_CREEPER_PRIMED,
                "Creeper: Calma, só vim pedir açúcar.",
                "Steve: Então por que você tá chiando?",
                "Creeper: É ansiedade.")
    };

    public static Cena sortear(Random random) {
        return CENAS[random.nextInt(CENAS.length)];
    }
}
