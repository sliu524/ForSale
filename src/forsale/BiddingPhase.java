package forsale;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Handles the bidding phase of the game: creates a deck, runs several
 * `AuctionRound`s and returns the resulting `PlayerState`s for selling.
 */
public final class BiddingPhase {
    private static final int DECK_MIN = 1;
    private static final int DECK_MAX = 20;

    private final List<PlayerState> playerStates;
    private final Scanner in;
    private final Random random;

    public BiddingPhase(List<Player> players, Scanner in) {
        this.in = in;
        this.random = new Random();
        this.playerStates = new ArrayList<>();
        for (Player p : players) {
            playerStates.add(new PlayerState(p, GameRules.STARTING_MONEY));
        }
    }

    public List<PlayerState> play() {
        // Inform the players of bidding rules, then run all auction rounds
        GameRules.printBiddingRules();

        Deck deck = new Deck(DECK_MIN, DECK_MAX, random);
        int startingPlayerIndex = 0;

        for (int round = 1; round <= GameRules.TOTAL_ROUNDS; round++) {
            List<Integer> cards = deck.draw(AuctionRound.CARDS_PER_ROUND);
            AuctionRound auction = new AuctionRound(round, cards, playerStates, in, startingPlayerIndex);
            auction.play();
            
            // Next round starts with the player who won the highest card this round
            String winner = auction.getHighestCardWinner();
            for (int i = 0; i < playerStates.size(); i++) {
                if (playerStates.get(i).name().equals(winner)) {
                    startingPlayerIndex = i;
                    break;
                }
            }
        }

        printBiddingComplete();
        return playerStates;
    }

    private void printBiddingComplete() {
        System.out.println();
        System.out.println("  === Bidding phase complete ===");
        System.out.println("  Property cards are hidden (humans see theirs in the selling phase).");
        System.out.println();
        System.out.println("  Funds:");
        for (PlayerState p : playerStates) {
            System.out.printf("    %s: $%,d%n", p.name(), p.money());
            if (p.type() == Player.PlayerType.HUMAN) {
                CardDisplay.showHumanHand(p);
            }
        }
        System.out.println();
    }
}
