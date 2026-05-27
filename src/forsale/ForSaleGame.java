package forsale;

import java.util.List;
import java.util.Scanner;

/**
 * Entry point for the For Sale command-line game.
 *
 * Responsibilities:
 * - Display a short banner and rules summary
 * - Collect players via `ConsoleSetup`
 * - Start the main `Game` loop
 */
public class ForSaleGame {
    public static void main(String[] args) {
        // show a simple title and brief instructions
        printBanner();

        try (Scanner in = new Scanner(System.in)) {
            List<Player> players = ConsoleSetup.promptPlayers(in);
            ConsoleSetup.printLobby(players);
            new Game(players, in).play();
        }
    }

    private static void printBanner() {
        System.out.println();
        System.out.println("  ================================");
        System.out.println("           FOR SALE");
        System.out.println("  ================================");
        System.out.println();
        System.out.println("  Bid on properties, then sell them");
        System.out.println("  for the best price.");
        System.out.println();
        System.out.println("  Rules are shown once before the game starts.");
    }
}
