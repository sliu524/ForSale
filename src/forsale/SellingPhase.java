package forsale;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Handles the secret selling rounds where players choose a property card
 * to sell each round and checks (payouts) are allocated based on rank.
 */
public final class SellingPhase {
    private static final int CHECK_TOP_MAX = 10_000;
    private static final int CHECK_TOP_MIN = 6_000;
    private static final int CHECK_LOW = 2_000;
    private static final int MIN_FIRST_SECOND_GAP = 2_000;
    private static final int CHECK_STEP = 1_000;

    private final List<PlayerState> players;
    private final Scanner in;
    private final Random random = new Random();
    /** The one round (1–5) where the $10,000 top check is available. */
    private final int premiumRound;
    private int[] currentChecks = new int[4];

    public SellingPhase(List<PlayerState> players, Scanner in) {
        this.players = players;
        this.in = in;
        this.premiumRound = random.nextInt(GameRules.TOTAL_ROUNDS) + 1;
    }

    public void play() {
        printSellingRules();

        for (int round = 1; round <= GameRules.TOTAL_ROUNDS; round++) {
            playSellingRound(round);
        }

        printFinalStandings();
    }

    private void playSellingRound(int round) {
        currentChecks = checksForRound(round);

        System.out.println();
        System.out.println("════════════════════════════════════════");
        System.out.printf("  SELLING — Round %d / %d%n", round, GameRules.TOTAL_ROUNDS);
        if (round == premiumRound) {
            System.out.println("  ★ This round includes the $10,000 top check!");
        }
        System.out.println("════════════════════════════════════════");
        printRoundChecks();
        // Publish rewards only for the first selling round
        if (round == 1) {
            GameStateRegistry.publishRewards(currentChecks);
        }
        System.out.println("  Pick one card to sell (others cannot see your choice).");

        List<SaleChoice> choices = collectSecretChoices();

        System.out.println();
        System.out.println("  --- All choices revealed ---");
        for (SaleChoice c : choices) {
            System.out.printf("    %s sold card %d%n", c.playerName(), c.card());
        }

        allocateChecks(choices);
        printFunds();
    }

    /** Four checks: top $6k–$10k (one round $10k), 1st–2nd gap ≥ $2k; 3rd/4th may differ or match. */
    /**
     * Generate and return four check values for the given selling round.
     * The top check may be the premium $10,000 in exactly one random round.
     */
    private int[] checksForRound(int round) {
        int top = round == premiumRound
                ? CHECK_TOP_MAX
                : CHECK_TOP_MIN + random.nextInt(4) * CHECK_STEP;

        List<Integer> validSeconds = new ArrayList<>();
        for (int second = top - MIN_FIRST_SECOND_GAP; second > CHECK_LOW; second -= CHECK_STEP) {
            validSeconds.add(second);
        }
        int second = validSeconds.get(random.nextInt(validSeconds.size()));

        List<Integer> validThirds = new ArrayList<>();
        for (int third = second - CHECK_STEP; third >= CHECK_LOW; third -= CHECK_STEP) {
            validThirds.add(third);
        }
        if (validThirds.isEmpty()) {
            validThirds.add(CHECK_LOW);
        }
        int third = validThirds.get(random.nextInt(validThirds.size()));

        List<Integer> validFourths = new ArrayList<>();
        for (int fourth = third; fourth >= CHECK_LOW; fourth -= CHECK_STEP) {
            validFourths.add(fourth);
        }
        int fourth = validFourths.get(random.nextInt(validFourths.size()));

        return new int[] {top, second, third, fourth};
    }

    /**
     * Prompt each player (or decide for AI) which card to sell this round.
     * Humans are prompted interactively, AI picks automatically.
     */
    private List<SaleChoice> collectSecretChoices() {
        List<SaleChoice> choices = new ArrayList<>();

        for (PlayerState p : players) {
            if (p.propertyCards().isEmpty()) {
                System.out.printf("  %s has no cards left — skips.%n", p.name());
                continue;
            }

            int card;
            if (p.type() == Player.PlayerType.HUMAN) {
                card = promptHumanCard(p);
            } else {
                card = pickAiCard(p);
                System.out.printf("  %s has chosen a card to sell.%n", p.name());
            }

            if (!p.removeCard(card)) {
                throw new IllegalStateException(p.name() + " did not have card " + card);
            }
            choices.add(new SaleChoice(p.name(), card));
        }

        return choices;
    }

    private int promptHumanCard(PlayerState player) {
        System.out.println();
        System.out.printf("--- %s — choose a card to sell ---%n", player.name());
        CardDisplay.showHumanHand(player);

        List<Integer> cards = new ArrayList<>(player.propertyCards());
        while (true) {
            System.out.print("  Enter card number to sell: ");
            String line = in.nextLine().trim();
            try {
                int card = Integer.parseInt(line);
                if (player.hasCard(card)) {
                    return card;
                }
                System.out.println("  You don't have that card. Your cards: " + cards);
            } catch (NumberFormatException e) {
                System.out.println("  Enter the card number from your hand.");
            }
        }
    }

    private int pickAiCard(PlayerState player) {
        List<Integer> cards = player.propertyCards();
        int best = cards.get(0);
        for (int c : cards) {
            if (c > best) {
                best = c;
            }
        }
        if (random.nextInt(100) < 25 && cards.size() > 1) {
            return cards.get(random.nextInt(cards.size()));
        }
        return best;
    }

    private void allocateChecks(List<SaleChoice> choices) {
        if (choices.isEmpty()) {
            return;
        }

        List<SaleChoice> ranked = new ArrayList<>(choices);
        ranked.sort(Comparator.comparingInt(SaleChoice::card).reversed());

        System.out.println();
        System.out.println("  --- Check payouts ---");

        int rank = 0;
        int i = 0;
        while (i < ranked.size()) {
            int cardValue = ranked.get(i).card();
            int tieCount = 1;
            while (i + tieCount < ranked.size()
                    && ranked.get(i + tieCount).card() == cardValue) {
                tieCount++;
            }

            int payout = payoutForRank(rank, tieCount);
            for (int j = 0; j < tieCount; j++) {
                SaleChoice choice = ranked.get(i + j);
                PlayerState state = findPlayer(choice.playerName());
                state.addMoney(payout);
                System.out.printf(
                        "    %s — card %d (rank %d) → check $%,d | funds $%,d%n",
                        choice.playerName(), choice.card(), rank + 1, payout, state.money());
            }

            rank += tieCount;
            i += tieCount;
        }
    }

    /** Rank 0–3 → checks[0–3]; tied for 3rd/4th → both receive the 3rd-place check. */
    private int payoutForRank(int rank, int tiedCount) {
        if (rank == 2 && tiedCount >= 2) {
            return currentChecks[2];
        }
        if (rank >= currentChecks.length) {
            return CHECK_LOW;
        }
        return currentChecks[rank];
    }

    private PlayerState findPlayer(String name) {
        for (PlayerState p : players) {
            if (p.name().equals(name)) {
                return p;
            }
        }
        throw new IllegalArgumentException("Unknown player: " + name);
    }

    private void printFunds() {
        System.out.println();
        System.out.println("  Funds:");
        for (PlayerState p : players) {
            int cardCount = p.propertyCards().size();
            System.out.printf("    %s: $%,d (%d cards left)%n", p.name(), p.money(), cardCount);
        }
    }

    private void printRoundChecks() {
        System.out.println();
        System.out.println("  Checks this round:");
        System.out.printf("    1st (highest card): $%,d%n", currentChecks[0]);
        System.out.printf("    2nd:                $%,d  ($%,d below 1st)%n",
                currentChecks[1], currentChecks[0] - currentChecks[1]);
        System.out.printf("    3rd:                $%,d%n", currentChecks[2]);
        System.out.printf("    4th:                $%,d%n", currentChecks[3]);
        if (currentChecks[2] == currentChecks[3]) {
            System.out.println("    (3rd & 4th checks are the same this round)");
        }
        System.out.println();
    }

    private void printSellingRules() {
        System.out.println();
        System.out.println("  === SELLING PHASE ===");
        System.out.println("  ─────────────────────────────────────");
        System.out.printf("  • %d rounds — each player secretly sells one property card.%n",
                GameRules.TOTAL_ROUNDS);
        System.out.println("  • You only see your own cards.");
        System.out.printf("  • Top check $%,d–$%,d (thousands); $%,d appears in exactly one round.%n",
                CHECK_TOP_MIN, CHECK_TOP_MAX, CHECK_TOP_MAX);
        System.out.println("  • 1st and 2nd checks are at least $2,000 apart.");
        System.out.println("  • 3rd and 4th may differ or match (e.g. $4,000 / $2,000 or both $2,000).");
        System.out.println();
    }

    private void printFinalStandings() {
        System.out.println();
        System.out.println("  === GAME OVER ===");
        System.out.println();
        
        // Determine the winner (highest money)
        PlayerState winner = players.stream()
                .max(java.util.Comparator.comparingInt(PlayerState::money))
                .orElse(null);
        
        // Display all standings
        for (PlayerState p : players) {
            List<Integer> cards = p.propertyCards();
            System.out.printf("  %s — funds $%,d", p.name(), p.money());
            if (p.type() == Player.PlayerType.HUMAN && !cards.isEmpty()) {
                System.out.printf(" | cards left: %s", cards);
            } else if (!cards.isEmpty()) {
                System.out.printf(" | %d cards left (hidden)", cards.size());
            }
            System.out.println();
        }
        System.out.println();
        
        // Congratulate the winner
        if (winner != null) {
            System.out.println("════════════════════════════════════════");
            System.out.printf("  🎉 CONGRATULATIONS 🎉%n");
            System.out.printf("  %s WINS with $%,d!%n", winner.name(), winner.money());
            System.out.println("════════════════════════════════════════");
            System.out.println();
        }
    }
}
