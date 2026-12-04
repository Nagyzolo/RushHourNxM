package org.example.model;

public record Position(int row, int col) {
    public Position {
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException(
                    "A sor és az oszlop nem lehet negatív: " + row + ", " + col);
        }
    }

    public Position shift(int rowDelta, int colDelta) {
        return new Position(row + rowDelta, col + colDelta);
    }

    @Override
    public String toString() {
        char columnLetter = (char) ('a' + col);
        return "" + columnLetter + (row + 1);
    }
}