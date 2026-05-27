package forsale;

import java.util.List;
import java.util.Scanner;

/**
 * Coordinates the two main phases of the game: bidding then selling.
 * Instances are created with the player list and the input scanner
 * and `play()` runs the full game flow.
 */
public final class Game {
    private final List<Player> players;
    private final Scanner in;

    public Game(List<Player> players, Scanner in) {
        this.players = players;
        this.in = in;
    }

    public void play() {
        // Run bidding phase to produce player states (with cards and funds)
        BiddingPhase bidding = new BiddingPhase(players, in);
        List<PlayerState> states = bidding.play();

        System.out.println();
        System.out.println("  === Bidding complete — starting selling phase ===");

        // Run selling phase using the resolved player states
        new SellingPhase(states, in).play();
    }
}
