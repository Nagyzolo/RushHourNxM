package org.example.game;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.example.model.Move;
import org.example.model.Orientation;
import org.example.model.Position;
import org.example.model.Vehicle;

public class Board {
    private final int rows;
    private final int cols;
    private final Map<Character, Vehicle> vehicles;

    public Board(int rows, int cols, Collection<Vehicle> vehicles) {
        if (rows < 1 || cols < 1) {
            throw new IllegalArgumentException("A tábla mérete legalább 1x1: " + rows + "x" + cols);
        }
        this.rows = rows;
        this.cols = cols;

        Map<Character, Vehicle> map = new LinkedHashMap<>();
        Set<Position> used = new HashSet<>();
        for (Vehicle vehicle : vehicles) {
            if (map.containsKey(vehicle.id())) {
                throw new IllegalArgumentException("Kétszer szerepel a jármű: " + vehicle.id());
            }
            if (vehicle.isHero() && vehicle.orientation() != Orientation.HORIZONTAL) {
                throw new IllegalArgumentException("A céljárműnek vízszintesnek kell lennie: "
                        + vehicle.id());
            }
            for (Position cell : vehicle.occupiedCells()) {
                if (!isInside(cell.row(), cell.col())) {
                    throw new IllegalArgumentException("A jármű lelóg a tábláról: " + vehicle);
                }
                if (!used.add(cell)) {
                    throw new IllegalArgumentException("Két jármű fedi egymást itt: " + cell);
                }
            }
            map.put(vehicle.id(), vehicle);
        }
        this.vehicles = Collections.unmodifiableMap(map);
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public List<Vehicle> getVehicles() {
        return List.copyOf(vehicles.values());
    }

    public Optional<Vehicle> getVehicle(char id) {
        return Optional.ofNullable(vehicles.get(id));
    }

    private boolean isInside(int row, int col) {
        return row >= 0 && row < rows && col >= 0 && col < cols;
    }

    public Optional<Vehicle> vehicleAt(Position position) {
        for (Vehicle vehicle : vehicles.values()) {
            if (vehicle.occupiedCells().contains(position)) {
                return Optional.of(vehicle);
            }
        }
        return Optional.empty();
    }

    private boolean isFree(int row, int col) {
        return isInside(row, col) && vehicleAt(new Position(row, col)).isEmpty();
    }

    public boolean isValidMove(Move move) {
        Optional<Vehicle> found = getVehicle(move.vehicleId());
        if (found.isEmpty()) {
            return false;
        }
        Vehicle vehicle = found.get();
        int direction = move.steps() > 0 ? 1 : -1;
        int distance = Math.abs(move.steps());

        for (int i = 1; i <= distance; i++) {
            int row;
            int col;
            if (vehicle.orientation() == Orientation.HORIZONTAL) {
                row = vehicle.start().row();
                col = direction > 0
                        ? vehicle.start().col() + vehicle.length() - 1 + i
                        : vehicle.start().col() - i;
            } else {
                col = vehicle.start().col();
                row = direction > 0
                        ? vehicle.start().row() + vehicle.length() - 1 + i
                        : vehicle.start().row() - i;
            }
            if (!isFree(row, col)) {
                return false;
            }
        }
        return true;
    }

    public Board applyMove(Move move) {
        if (!isValidMove(move)) {
            throw new IllegalArgumentException("Érvénytelen lépés: " + move);
        }
        List<Vehicle> newVehicles = new ArrayList<>();
        for (Vehicle vehicle : vehicles.values()) {
            if (vehicle.id() == move.vehicleId()) {
                newVehicles.add(vehicle.moveBy(move.steps()));
            } else {
                newVehicles.add(vehicle);
            }
        }
        return new Board(rows, cols, newVehicles);
    }

    public List<Move> possibleMoves(char id) {
        List<Move> moves = new ArrayList<>();
        if (getVehicle(id).isEmpty()) {
            return moves;
        }
        for (int direction : new int[] {1, -1}) {
            int steps = direction;
            while (isValidMove(new Move(id, steps))) {
                moves.add(new Move(id, steps));
                steps += direction;
            }
        }
        return moves;
    }

    public boolean hasWon(char heroId) {
        Optional<Vehicle> found = getVehicle(heroId);
        if (found.isEmpty()) {
            return false;
        }
        Vehicle hero = found.get();
        if (heroId == Vehicle.HUMAN_HERO) {
            return hero.start().col() + hero.length() - 1 == cols - 1;
        }
        if (heroId == Vehicle.COMPUTER_HERO) {
            return hero.start().col() == 0;
        }
        return false;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("   ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append('\n');
        for (int r = 0; r < rows; r++) {
            sb.append(String.format("%2d ", r + 1));
            for (int c = 0; c < cols; c++) {
                Optional<Vehicle> vehicle = vehicleAt(new Position(r, c));
                sb.append(vehicle.map(Vehicle::id).orElse('.')).append(' ');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}