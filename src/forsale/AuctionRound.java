package forsale;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * Represents a single auction round where players bid for property cards.
 *
 * This class manages turn order, bidding logic, AI decisions, and
 * awarding of the highest and lowest cards as players bid or pass.
 */
public final class AuctionRound {
    public static final int STARTING_MONEY = GameRules.STARTING_MONEY;
    public static final int MAX_BID = BidRules.MAX_BID;
    public static final int CARDS_PER_ROUND = 4;

    private final int roundNumber;
    private final List<PlayerState> players;
    private final List<Integer> tableCards;
    private final List<Integer> remainingCards;
    private final List<Move> moves = new ArrayList<>();
    private final Scanner in;

    private final AiBidder aiBidder = new AiBidder();

    private int highestBid;
    private String highestBidderName;
    private int turnIndex;
    private String highestCardWinner;

    public AuctionRound(
            int roundNumber,
            List<Integer> cards,
            List<PlayerState> players,
            Scanner in) {
        this(roundNumber, cards, players, in, 0);
    }

    public AuctionRound(
            int roundNumber,
            List<Integer> cards,
            List<PlayerState> players,
            Scanner in,
            int startingPlayerIndex) {
        this.roundNumber = roundNumber;
        this.tableCards = List.copyOf(cards);
        this.remainingCards = new ArrayList<>(cards);
        this.players = players;
        this.in = in;
        this.turnIndex = startingPlayerIndex;

        for (PlayerState p : players) {
            p.resetForAuction();
        }
    }

    public List<Move> play() {
        // Show round header then iterate turns until only one active player remains
        printRoundHeader();

        while (activeCount() > 1) {
            PlayerState current = nextActivePlayer();
            if (current == null) {
                break;
            }

            if (current.type() == Player.PlayerType.AI) {
                playAiTurn(current);
            } else {
                playHumanTurn(current);
            }
        }

        // Finalize the round: award the remaining highest card and summarize
        awardHighestCard();
        printRoundSummary();
        return List.copyOf(moves);
    }

    public String getHighestCardWinner() {
        return highestCardWinner;
    }

    public List<Integer> getAvailableCards() {
        return List.copyOf(tableCards);
    }

    private void playHumanTurn(PlayerState current) {
        printTurnContext(current);

        while (true) {
            System.out.println("  [1] Bid   [2] Pass (take lowest card, pay half your bid)");
            System.out.print("  Choice: ");
            String choice = in.nextLine().trim();

            if (choice.equals("1")) {
                while (!tryBid(current, readBidTotal(current), true)) {
                    // re-prompt
                }
                return;
            }
            if (choice.equals("2")) {
                if (tryPass(current, true)) {
                    return;
                }
            } else {
                System.out.println("  Enter 1 or 2.");
            }
        }
    }

    private void playAiTurn(PlayerState current) {
        System.out.printf("%n--- %s (AI) ---%n", current.name());

        // Pause for 1 second to make AI moves more interactive
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        AiBidder.Action action = aiBidder.decide(
                current,
                highestBid,
                highestBidderName,
                List.copyOf(remainingCards),
                activeCount());

        if (action.type() == AiBidder.ActionType.BID) {
            if (!tryBid(current, action.bidAmount(), false)) {
                tryPass(current, false);
            }
        } else {
            tryPass(current, false);
        }
    }

    private int readBidTotal(PlayerState current) {
        while (true) {
            if (highestBid == 0) {
                System.out.printf("  Minimum bid: $%,d%n", BidRules.MIN_OPENING_BID);
            } else {
                int minTotal = BidRules.minimumHumanBidTotal(highestBid);
                System.out.printf("  Minimum bid: $%,d (current highest $%,d + $1,000)%n",
                        minTotal, highestBid);
            }
            System.out.printf("  Your funds: $%,d%n", current.money());
            System.out.print("  Enter total bid amount: ");
            String line = in.nextLine().trim().replace(",", "");
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("  Enter a number (total bid, not the increase).");
            }
        }
    }

    private boolean tryBid(PlayerState current, int amount, boolean showErrors) {
        String error = validateBid(current, amount);
        if (error != null) {
            if (showErrors) {
                System.out.println("  " + error);
            }
            return false;
        }

        current.setCurrentBid(amount);
        highestBid = amount;
        highestBidderName = current.name();

        String summary = String.format("%s bid $%,d", current.name(), amount);
        logAndShow(summary, new Move(
                roundNumber, current.name(), Move.MoveType.BID, amount, null, summary));
        return true;
    }

    private boolean tryPass(PlayerState current, boolean showErrors) {
        if (!current.isActiveInAuction()) {
            if (showErrors) {
                System.out.println("  You already passed.");
            }
            return false;
        }

        int card = Collections.min(remainingCards);
        remainingCards.remove(Integer.valueOf(card));

        int bid = current.currentBid();
        // Half the bid is returned when a player passes, rounded down to the
        // nearest $1,000 as per GUI rule change (e.g. bid 9,000 -> half 4,500 -> 4,000).
        int paid = bid / 2;
        paid = (paid / BidRules.BID_STEP) * BidRules.BID_STEP;
        current.pay(paid);
        current.takeCard(card);
        current.dropOutOfAuction();
        current.setCurrentBid(0);

        String summary = String.format("%s passed, took card %d", current.name(), card);
        logAndShow(summary, new Move(
                roundNumber, current.name(), Move.MoveType.TAKE_LOWEST, paid, card, summary));
        return true;
    }

    private void awardHighestCard() {
        PlayerState winner = players.stream()
                .filter(PlayerState::isActiveInAuction)
                .findFirst()
                .orElseThrow();

        int card = Collections.max(remainingCards);
        remainingCards.clear();

        int paid = winner.currentBid();
        winner.pay(paid);
        winner.takeCard(card);
        winner.dropOutOfAuction();
        winner.setCurrentBid(0);
        this.highestCardWinner = winner.name();

        String summary = String.format("%s won card %d", winner.name(), card);
        logAndShow(summary, new Move(
                roundNumber, winner.name(), Move.MoveType.WIN_HIGHEST, paid, card, summary));
    }

    private void logAndShow(String summary, Move move) {
        moves.add(move);
        // Publish to registry so GUI can display move history
        MovesRegistry.record(move);
        System.out.println("  >> " + summary);
        printFunds();
    }

    private String validateBid(PlayerState current, int amount) {
        if (!current.isActiveInAuction()) {
            return "You are no longer in this auction.";
        }
        if (current.type() == Player.PlayerType.AI) {
            return BidRules.validateAi(amount, highestBid, current.money());
        }
        return BidRules.validateHuman(amount, highestBid, current.money());
    }

    private PlayerState nextActivePlayer() {
        int checked = 0;
        while (checked < players.size()) {
            PlayerState candidate = players.get(turnIndex);
            turnIndex = (turnIndex + 1) % players.size();
            checked++;
            if (candidate.isActiveInAuction()) {
                return candidate;
            }
        }
        return null;
    }

    private int activeCount() {
        return (int) players.stream().filter(PlayerState::isActiveInAuction).count();
    }

    private void printRoundHeader() {
        System.out.println();
        System.out.println("════════════════════════════════════════");
        System.out.printf("  ROUND %d / %d%n", roundNumber, GameRules.TOTAL_ROUNDS);
        System.out.printf("  Cards: %s%n", tableCards);
        System.out.println("════════════════════════════════════════");
        // Publish available cards to GUI
        GameStateRegistry.publishAvailableCards(tableCards);
        printFunds();
    }

    private void printTurnContext(PlayerState current) {
        System.out.println();
        System.out.printf("--- Round %d / %d — %s's turn ---%n",
                roundNumber, GameRules.TOTAL_ROUNDS, current.name());
        System.out.printf("  Cards left: %s%n", sortedCopy(remainingCards));
        if (highestBid > 0) {
            System.out.printf("  Highest bid: $%,d (%s)%n", highestBid, highestBidderName);
        }
        printFunds();
    }

    private void printFunds() {
        System.out.println("  Funds:");
        for (PlayerState p : players) {
            String inAuction = p.isActiveInAuction() ? "in" : "out";
            System.out.printf("    %s: $%,d (%s)", p.name(), p.money(), inAuction);
            if (p.currentBid() > 0) {
                System.out.printf("  bid: $%,d", p.currentBid());
            }
            System.out.println();
        }
    }

    private void printRoundSummary() {
        System.out.println();
        System.out.printf("  --- End of round %d / %d ---%n", roundNumber, GameRules.TOTAL_ROUNDS);
        for (PlayerState p : players) {
            System.out.printf("    %s: funds $%,d%n", p.name(), p.money());
            if (p.type() == Player.PlayerType.HUMAN) {
                CardDisplay.showHumanHand(p);
            }
        }
    }

    private static List<Integer> sortedCopy(List<Integer> cards) {
        List<Integer> copy = new ArrayList<>(cards);
        Collections.sort(copy);
        return copy;
    }
}
