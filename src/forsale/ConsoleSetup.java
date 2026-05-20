package forsale;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.Set;

public final class ConsoleSetup {
    private static final int PLAYER_COUNT = 4;

    private ConsoleSetup() {}

    public static List<Player> promptPlayers(Scanner in) {
        System.out.println();
        System.out.println("Set up " + PLAYER_COUNT + " players.");
        System.out.println();

        List<Player> players = new ArrayList<>(PLAYER_COUNT);
        Set<String> usedNames = new HashSet<>();

        for (int seat = 1; seat <= PLAYER_COUNT; seat++) {
            System.out.println("--- Player " + seat + " ---");

            String name = readName(in, seat, usedNames);
            Player.PlayerType type = readType(in);

            players.add(new Player(seat, name, type));
            usedNames.add(name.toLowerCase(Locale.ROOT));
            System.out.println();
        }

        return players;
    }

    private static String readName(Scanner in, int seat, Set<String> usedNames) {
        while (true) {
            System.out.print("Name: ");
            String name = in.nextLine().trim();
            if (name.isEmpty()) {
                System.out.println("  Name cannot be empty.");
                continue;
            }
            String key = name.toLowerCase(Locale.ROOT);
            if (usedNames.contains(key)) {
                System.out.println("  That name is already taken. Pick another.");
                continue;
            }
            return name;
        }
    }

    private static Player.PlayerType readType(Scanner in) {
        while (true) {
            System.out.print("Type — [1] Human  [2] AI: ");
            String line = in.nextLine().trim();
            if (line.equals("1")) {
                return Player.PlayerType.HUMAN;
            }
            if (line.equals("2")) {
                return Player.PlayerType.AI;
            }
            System.out.println("  Enter 1 for Human or 2 for AI.");
        }
    }

    public static void printLobby(List<Player> players) {
        System.out.println("Players ready:");
        System.out.println();
        for (Player p : players) {
            System.out.printf("  %d. %s (%s)%n", p.seat(), p.name(), p.type().label());
        }
        System.out.println();
        System.out.println();
    }
}
