package org.example;

import java.io.IOException;
import java.nio.file.Path;
import org.example.game.Board;
import org.example.game.BoardFileHandler;
import org.example.model.Move;

public class Main {
    public static void main(String[] args) throws IOException {
        BoardFileHandler fileHandler = new BoardFileHandler();

        Board board = fileHandler.loadOrDefault(Path.of("palya.txt"));

        System.out.println("Betöltött pálya:");
        System.out.println(board);

        Move move = new Move('A', 1);
        if (board.isValidMove(move)) {
            board = board.applyMove(move);
            System.out.println("A +1 után:");
            System.out.println(board);
        } else {
            System.out.println("Az A +1 lépés most nem szabályos.");
        }

        fileHandler.save(board, Path.of("mentes.txt"));
        System.out.println("Az állás elmentve a mentes.txt fájlba.");
    }
}