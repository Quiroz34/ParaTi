package com.pregunta.especial.game;

public final class LockCode {
    public static final String VALUE = "435";

    private LockCode() {
    }

    public static boolean isValid(String input) {
        return VALUE.equals(input);
    }
}
