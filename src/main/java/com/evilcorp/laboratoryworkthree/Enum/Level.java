package com.evilcorp.laboratoryworkthree.Enum;

public enum Level {
    EASY(1),
    MEDIUM(3),
    HARD(5);

    private final int depth;

    Level(int depth) {
        this.depth = depth;
    }

    public int getDepth() {
        return depth;
    }

    @Override
    public String toString() {
        return this.name();
    }
}
