package com.pregunta.especial.game;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class MemoryDeck {
    private MemoryDeck() {
    }

    public static String[] shuffled(Random random) {
        List<String> values = new ArrayList<>();
        values.add("Risa");
        values.add("Risa");
        values.add("Paz");
        values.add("Paz");
        values.add("Tu");
        values.add("Tu");
        Collections.shuffle(values, random);
        return values.toArray(new String[0]);
    }
}
