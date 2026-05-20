package forsale;

import java.util.List;
import java.util.Scanner;

public final class Game {
    private final List<Player> players;
    private final Scanner in;

    public Game(List<Player> players, Scanner in) {
        this.players = players;
        this.in = in;
    }

    public void play() {
        BiddingPhase bidding = new BiddingPhase(players, in);
        List<PlayerState> states = bidding.play();

        System.out.println();
        System.out.println("  === Bidding complete — starting selling phase ===");

        new SellingPhase(states, in).play();
    }
}
