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

    public record Action(ActionType type, int bidAmount) {}

    private final Random random = new Random();

    public Action decide(
            PlayerState self,
            int highestBid,
            String highestBidderName,
            List<Integer> remainingCards,
            int activePlayers) {
        int maxCard = Collections.max(remainingCards);
        int spread = maxCard - Collections.min(remainingCards);
        int funds = self.money();
        int myBid = self.currentBid();

        int nextBid = highestBid == 0 ? BidRules.AI_OPENING_BID : BidRules.aiRaiseTotal(highestBid);

        if (nextBid > funds || nextBid > BidRules.MAX_BID) {
            return new Action(ActionType.TAKE_LOWEST, 0);
        }

        int valueCeiling = maxCard * 900 + spread * 200;

        if (highestBidderName != null && self.name().equals(highestBidderName)) {
            if (activePlayers <= 2 && nextBid <= valueCeiling) {
                return new Action(ActionType.BID, nextBid);
            }
            if (spread <= 4 || myBid > maxCard * 700) {
                return new Action(ActionType.TAKE_LOWEST, 0);
            }
            if (nextBid <= funds * 0.4) {
                return new Action(ActionType.BID, nextBid);
            }
            return new Action(ActionType.TAKE_LOWEST, 0);
        }

        if (nextBid > valueCeiling || nextBid > funds * 0.6) {
            return new Action(ActionType.TAKE_LOWEST, 0);
        }

        if (spread <= 3 && highestBid >= 2_000) {
            return new Action(ActionType.TAKE_LOWEST, 0);
        }

        if (random.nextInt(100) < 70) {
            return new Action(ActionType.BID, nextBid);
        }
        return new Action(ActionType.TAKE_LOWEST, 0);
    }
}
