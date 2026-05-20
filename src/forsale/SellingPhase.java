package forsale;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public final class SellingPhase {
    private static final int CHECK_TOP_PREMIUM = 10_000;
    private static final int CHECK_LOW = 2_000;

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

    /** Four checks per round (thousands). Only one round has $10,000 on top. */
    private int[] checksForRound(int round) {
        if (round == premiumRound) {
            return new int[] {10_000, 8_000, 4_000, CHECK_LOW};
        }
        return new int[] {8_000, 6_000, 4_000, CHECK_LOW};
    }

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

    /** Rank 0–3 map to checks[0–3]; 3rd+4th tie → both receive checks[2]. */
    private int payoutForRank(int rank, int tiedCount) {
        if (rank >= currentChecks.length) {
            return CHECK_LOW;
        }
        if (rank == 2 && tiedCount >= 2) {
            return currentChecks[2];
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
        System.out.printf("    2nd:                $%,d%n", currentChecks[1]);
        System.out.printf("    3rd:                $%,d%n", currentChecks[2]);
        System.out.printf("    4th:                $%,d%n", currentChecks[3]);
        System.out.printf("    (3rd & 4th can tie — both receive $%,d)%n", currentChecks[2]);
        System.out.println();
    }

    private void printSellingRules() {
        System.out.println();
        System.out.println("  === SELLING PHASE ===");
        System.out.println("  ─────────────────────────────────────");
        System.out.printf("  • %d rounds — each player secretly sells one property card.%n",
                GameRules.TOTAL_ROUNDS);
        System.out.println("  • You only see your own cards.");
        System.out.printf("  • The $%,d top check appears in exactly one round (not revealed which).%n",
                CHECK_TOP_PREMIUM);
        System.out.println("  • Other rounds use lower top checks ($8,000 down to $2,000).");
        System.out.println("  • Highest card wins the top check; 3rd & 4th can tie.");
        System.out.println();
    }

    private void printFinalStandings() {
        System.out.println();
        System.out.println("  === GAME OVER ===");
        System.out.println();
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
    }
}
