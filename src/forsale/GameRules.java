package forsale;

public final class GameRules {
    public static final int TOTAL_ROUNDS = 5;
    public static final int STARTING_MONEY = 18_000;

    private GameRules() {}

    public static void printBiddingRules() {
        System.out.println();
        System.out.println("  PHASE 1 — BIDDING");
        System.out.println("  ─────────────────────────────────────");
        System.out.printf("  • %d rounds. Four property cards (1–20) per round.%n", TOTAL_ROUNDS);
        System.out.printf("  • Start with $%,d; funds carry through the whole game.%n", STARTING_MONEY);
        System.out.println("  • BID or PASS. Cards you win are hidden from other players.");
        System.out.println("  • PASS: take lowest card, pay half your bid.");
        System.out.println("  • Last in the auction wins the highest card, pays full bid.");
        System.out.println();
    }
}
