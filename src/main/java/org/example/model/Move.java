package org.example.model;

public record Move(char vehicleId, int steps) {
    public Move {
        if (steps == 0) {
            throw new IllegalArgumentException("A lépésszám nem lehet 0");
        }
    }

    @Override
    public String toString() {
        return vehicleId + " " + (steps > 0 ? "+" : "") + steps;
    }
}