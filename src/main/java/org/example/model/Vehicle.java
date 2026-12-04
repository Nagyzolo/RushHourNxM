package org.example.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public record Vehicle(char id, Position start, int length, Orientation orientation) {
    public static final char HUMAN_HERO = 'A';

    public static final char COMPUTER_HERO = 'B';

    public Vehicle {
        if (!Character.isLetter(id)) {
            throw new IllegalArgumentException("A jármű jele csak betű lehet: " + id);
        }
        Objects.requireNonNull(start, "A kezdőpozíció nem lehet null");
        Objects.requireNonNull(orientation, "Az irány nem lehet null");
        if (length < 1) {
            throw new IllegalArgumentException("A hossz legalább 1 kell legyen: " + length);
        }
    }

    public List<Position> occupiedCells() {
        List<Position> cells = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                cells.add(start.shift(0, i));
            } else {
                cells.add(start.shift(i, 0));
            }
        }
        return cells;
    }

    public Vehicle moveBy(int steps) {
        Position newStart;
        if (orientation == Orientation.HORIZONTAL) {
            newStart = start.shift(0, steps);
        } else {
            newStart = start.shift(steps, 0);
        }
        return new Vehicle(id, newStart, length, orientation);
    }

    public boolean isHero() {
        return id == HUMAN_HERO || id == COMPUTER_HERO;
    }

    @Override
    public String toString() {
        String direction = orientation == Orientation.HORIZONTAL ? "vízszintes" : "függőleges";
        return id + " (" + start + ", hossz: " + length + ", " + direction + ")";
    }
}