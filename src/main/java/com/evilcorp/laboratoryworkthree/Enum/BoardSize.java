package com.evilcorp.laboratoryworkthree.Enum;

public enum BoardSize {
    SMALL(2),
    MEDIUM(4);

    private final int size;

    BoardSize(int size) {
        this.size = size;
    }

    public int getSize() {
        return size;
    }

    @Override
    public String toString() {
        return size + "x" + size;
    }
}
