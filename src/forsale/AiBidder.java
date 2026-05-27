package forsale;

import java.util.Collections;
import java.util.List;
import java.util.Random;

/** AI always opens at $1,000 and raises by exactly +$1,000. */
public final class AiBidder {
    public enum ActionType {
        BID,
        TAKE_LOWEST
    }

    /**
     * Simple data holder for an AI action: either a bid (with amount) or take-lowest.
     */
    public static final class Action {
        private final ActionType type;
        private final int bidAmount;

        public Action(ActionType type, int bidAmount) {
            this.type = type;
            this.bidAmount = bidAmount;
        }

        public ActionType type() { return type; }
        public int bidAmount() { return bidAmount; }
    }

    private final Random random = new Random();

    public Action decide(
            PlayerState self,
            int highestBid,
            String highestBidderName,
            List<Integer> remainingCards,
            int activePlayers) {
        // Delegate to the player's assigned strategy
        AiStrategy strategy = self.getAiStrategy();
        if (strategy != null) {
            return strategy.decide(self, highestBid, highestBidderName, remainingCards, activePlayers);
        }

        // Fallback to balanced strategy if none assigned
        return AiStrategy.BALANCED.decide(self, highestBid, highestBidderName, remainingCards, activePlayers);
    }
}
