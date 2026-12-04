package org.example.game;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.example.model.Orientation;
import org.example.model.Position;
import org.example.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BoardFileHandler {
    private static final Logger LOGGER = LoggerFactory.getLogger(BoardFileHandler.class);

    private static final char EMPTY = '.';

    public static final List<String> DEFAULT_LAYOUT = List.of(
            "....C...DDD.",
            "....C....E..",
            "AA..C.F..E..",
            "..G...F...BB",
            "..G.HH..I...",
            "........I..."
    );

    public Board load(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        return parse(lines);
    }

    public Board loadOrDefault(Path path) {
        if (!Files.exists(path)) {
            LOGGER.info("Nincs pályafájl ({}), az alapértelmezett pálya indul", path);
            return defaultBoard();
        }
        try {
            Board board = load(path);
            LOGGER.info("Pálya betöltve: {}", path);
            return board;
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.warn("Hibás pályafájl ({}): {}, az alapértelmezett pálya indul",
                    path, e.getMessage());
            return defaultBoard();
        }
    }

    public Board defaultBoard() {
        return parse(DEFAULT_LAYOUT);
    }

    public void save(Board board, Path path) throws IOException {
        Files.write(path, toLines(board), StandardCharsets.UTF_8);
        LOGGER.info("Állás elmentve: {}", path);
    }

    public Board parse(List<String> rawLines) {
        List<String> lines = new ArrayList<>();
        for (String line : rawLines) {
            if (!line.isBlank()) {
                lines.add(line.strip());
            }
        }
        if (lines.isEmpty()) {
            throw new IllegalArgumentException("A pálya üres");
        }

        int rows = lines.size();
        int cols = lines.get(0).length();

        Map<Character, List<Position>> cellsById = new LinkedHashMap<>();
        for (int r = 0; r < rows; r++) {
            String line = lines.get(r);
            if (line.length() != cols) {
                throw new IllegalArgumentException("A(z) " + (r + 1)
                        + ". sor hossza eltér az elsőétől");
            }
            for (int c = 0; c < cols; c++) {
                char ch = line.charAt(c);
                if (ch == EMPTY) {
                    continue;
                }
                if (!Character.isLetter(ch)) {
                    throw new IllegalArgumentException("Ismeretlen jel a pályán: " + ch);
                }
                cellsById.computeIfAbsent(ch, key -> new ArrayList<>()).add(new Position(r, c));
            }
        }

        List<Vehicle> vehicles = new ArrayList<>();
        for (Map.Entry<Character, List<Position>> entry : cellsById.entrySet()) {
            vehicles.add(toVehicle(entry.getKey(), entry.getValue()));
        }
        return new Board(rows, cols, vehicles);
    }

    private Vehicle toVehicle(char id, List<Position> cells) {
        if (cells.size() < 2) {
            throw new IllegalArgumentException("A(z) " + id + " jármű legalább 2 hosszú kell legyen");
        }
        Position first = cells.get(0);
        Orientation orientation = first.row() == cells.get(1).row()
                ? Orientation.HORIZONTAL
                : Orientation.VERTICAL;
        Vehicle vehicle = new Vehicle(id, first, cells.size(), orientation);

        if (!vehicle.occupiedCells().equals(cells)) {
            throw new IllegalArgumentException("A(z) " + id + " jármű nem egyenes vagy nem egybefüggő");
        }
        return vehicle;
    }

    private List<String> toLines(Board board) {
        List<String> lines = new ArrayList<>();
        for (int r = 0; r < board.getRows(); r++) {
            StringBuilder sb = new StringBuilder();
            for (int c = 0; c < board.getCols(); c++) {
                sb.append(board.vehicleAt(new Position(r, c)).map(Vehicle::id).orElse(EMPTY));
            }
            lines.add(sb.toString());
        }
        return lines;
    }
}