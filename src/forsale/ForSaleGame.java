package forsale;

import java.util.List;
import java.util.Scanner;

public class ForSaleGame {
    public static void main(String[] args) {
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
