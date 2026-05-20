package forsale;

import java.util.ArrayList;
import java.util.List;

/**
 * All bids are in $1,000 steps.
 * Humans: opening $1,000+; raises at least +$1,000, up to +$5,000 above highest.
 * AI: always opens at $1,000; raises exactly +$1,000.
 */
public final class BidRules {
    public static final int BID_STEP = 1_000;
    public static final int MIN_OPENING_BID = 1_000;
    public static final int AI_OPENING_BID = 1_000;
    public static final int AI_RAISE_INCREMENT = 1_000;
    public static final int HUMAN_MIN_RAISE_INCREMENT = 1_000;
    public static final int HUMAN_MAX_RAISE_INCREMENT = 5_000;
    public static final int MAX_BID = 18_000;

    private BidRules() {}

    public static boolean isValidAmount(int amount) {
        return amount > 0 && amount % BID_STEP == 0;
    }

    public static int raiseIncrement(int amount, int highestBid) {
        return amount - highestBid;
    }

    public static int aiRaiseTotal(int highestBid) {
        return highestBid + AI_RAISE_INCREMENT;
    }

    /** Lowest legal total bid for a human (opening or raise). */
    public static int minimumHumanBidTotal(int highestBid) {
        if (highestBid == 0) {
            return MIN_OPENING_BID;
        }
        return highestBid + HUMAN_MIN_RAISE_INCREMENT;
    }

    public static List<Integer> legalHumanRaiseTotals(int highestBid, int playerFunds) {
        List<Integer> totals = new ArrayList<>();
        for (int increment = HUMAN_MIN_RAISE_INCREMENT;
                increment <= HUMAN_MAX_RAISE_INCREMENT;
                increment += BID_STEP) {
            int total = highestBid + increment;
            if (total <= MAX_BID && total <= playerFunds) {
                totals.add(total);
            }
        }
        return totals;
    }

    public static String formatHumanRaiseOptions(int highestBid, int playerFunds) {
        List<Integer> totals = legalHumanRaiseTotals(highestBid, playerFunds);
        if (totals.isEmpty()) {
            return "(none — cannot afford a legal raise)";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < totals.size(); i++) {
            int total = totals.get(i);
            int inc = raiseIncrement(total, highestBid);
            if (i > 0) {
                sb.append(" | ");
            }
            sb.append(String.format("$%,d (+$%,d)", total, inc));
        }
        return sb.toString();
    }

    public static String validateHuman(int amount, int highestBid, int playerFunds) {
        String common = validateCommon(amount, playerFunds);
        if (common != null) {
            return common;
        }
        if (highestBid == 0) {
            if (amount < MIN_OPENING_BID) {
                return "Opening bid must be at least $1,000.";
            }
            return null;
        }
        if (amount <= highestBid) {
            return String.format("Bid must be higher than the current highest ($%,d).", highestBid);
        }
        return validateHumanRaiseIncrement(raiseIncrement(amount, highestBid));
    }

    public static String validateAi(int amount, int highestBid, int playerFunds) {
        String common = validateCommon(amount, playerFunds);
        if (common != null) {
            return common;
        }
        if (highestBid == 0) {
            if (amount != AI_OPENING_BID) {
                return "AI always opens at $1,000.";
            }
            return null;
        }
        if (amount != aiRaiseTotal(highestBid)) {
            return String.format(
                    "AI raises by $1,000 only (expected $%,d).", aiRaiseTotal(highestBid));
        }
        return null;
    }

    private static String validateCommon(int amount, int playerFunds) {
        if (!isValidAmount(amount)) {
            return "Bids must be in $1,000 steps (1,000 · 2,000 · 3,000 …).";
        }
        if (amount > MAX_BID) {
            return "Bid cannot be greater than $18,000.";
        }
        if (amount > playerFunds) {
            return String.format("Bid cannot exceed your funds ($%,d).", playerFunds);
        }
        if (amount <= 0) {
            return "Bid must be positive.";
        }
        return null;
    }

    private static String validateHumanRaiseIncrement(int increment) {
        if (increment % BID_STEP != 0) {
            return "Raise must be in $1,000 steps above the current highest.";
        }
        if (increment < HUMAN_MIN_RAISE_INCREMENT) {
            return String.format(
                    "Raise must be at least $%,d above the current highest (you raised $%,d).",
                    HUMAN_MIN_RAISE_INCREMENT, increment);
        }
        if (increment > HUMAN_MAX_RAISE_INCREMENT) {
            return String.format(
                    "Raise cannot be more than $%,d above the current highest (you raised $%,d).",
                    HUMAN_MAX_RAISE_INCREMENT, increment);
        }
        return null;
    }
}
