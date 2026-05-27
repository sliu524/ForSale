package forsale;

import java.util.Collections;
import java.util.List;

/**
 * Enum representing different AI bidding strategies.
 * Each strategy affects how AI players decide to bid or pass.
 */
public enum AiStrategy {
    /**
     * Risk-taker: aggressive bidding, willing to spend more, higher chance to bid.
     * Focuses on securing cards even at high costs.
     */
    RISK_TAKER {
        @Override
        public AiBidder.Action decide(PlayerState self, int highestBid, String highestBidderName,
                                      List<Integer> remainingCards, int activePlayers) {
            int maxCard = Collections.max(remainingCards);
            int spread = maxCard - Collections.min(remainingCards);
            int funds = self.money();

            int nextBid = highestBid == 0 ? BidRules.AI_OPENING_BID : BidRules.aiRaiseTotal(highestBid);

            if (nextBid > funds || nextBid > BidRules.MAX_BID) {
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            // Risk-taker: more aggressive valuation
            int valueCeiling = maxCard * 1100 + spread * 300;

            if (highestBidderName != null && self.name().equals(highestBidderName)) {
                // Currently leading: more likely to continue
                if (activePlayers <= 2 && nextBid <= valueCeiling) {
                    return new AiBidder.Action(AiBidder.ActionType.BID, nextBid);
                }
                if (spread <= 5 || self.currentBid() > maxCard * 800) {
                    return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
                }
                if (nextBid <= funds * 0.5) {
                    return new AiBidder.Action(AiBidder.ActionType.BID, nextBid);
                }
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            // Willing to bid more aggressively
            if (nextBid > valueCeiling || nextBid > funds * 0.7) {
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            if (spread <= 2 && highestBid >= 2_000) {
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            // High chance (80%) to bid
            if (self.nextRandom().nextInt(100) < 80) {
                return new AiBidder.Action(AiBidder.ActionType.BID, nextBid);
            }
            return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
        }
    },

    /**
     * Conservative: careful bidding, preserves funds, lower chance to bid.
     * Focuses on good value-to-price ratio.
     */
    CONSERVATIVE {
        @Override
        public AiBidder.Action decide(PlayerState self, int highestBid, String highestBidderName,
                                      List<Integer> remainingCards, int activePlayers) {
            int maxCard = Collections.max(remainingCards);
            int spread = maxCard - Collections.min(remainingCards);
            int funds = self.money();

            int nextBid = highestBid == 0 ? BidRules.AI_OPENING_BID : BidRules.aiRaiseTotal(highestBid);

            if (nextBid > funds || nextBid > BidRules.MAX_BID) {
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            // Conservative: more stringent valuation
            int valueCeiling = maxCard * 700 + spread * 100;

            if (highestBidderName != null && self.name().equals(highestBidderName)) {
                // Currently leading: cautious about continuing
                if (activePlayers <= 2 && nextBid <= valueCeiling) {
                    return new AiBidder.Action(AiBidder.ActionType.BID, nextBid);
                }
                if (spread <= 3 || self.currentBid() > maxCard * 600) {
                    return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
                }
                if (nextBid <= funds * 0.3) {
                    return new AiBidder.Action(AiBidder.ActionType.BID, nextBid);
                }
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            // Less willing to overspend
            if (nextBid > valueCeiling || nextBid > funds * 0.5) {
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            if (spread <= 4 && highestBid >= 1_500) {
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            // Lower chance (50%) to bid
            if (self.nextRandom().nextInt(100) < 50) {
                return new AiBidder.Action(AiBidder.ActionType.BID, nextBid);
            }
            return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
        }
    },

    /**
     * Balanced: moderate bidding strategy, mixed risk/conservative approach.
     */
    BALANCED {
        @Override
        public AiBidder.Action decide(PlayerState self, int highestBid, String highestBidderName,
                                      List<Integer> remainingCards, int activePlayers) {
            int maxCard = Collections.max(remainingCards);
            int spread = maxCard - Collections.min(remainingCards);
            int funds = self.money();

            int nextBid = highestBid == 0 ? BidRules.AI_OPENING_BID : BidRules.aiRaiseTotal(highestBid);

            if (nextBid > funds || nextBid > BidRules.MAX_BID) {
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            int valueCeiling = maxCard * 900 + spread * 200;

            if (highestBidderName != null && self.name().equals(highestBidderName)) {
                if (activePlayers <= 2 && nextBid <= valueCeiling) {
                    return new AiBidder.Action(AiBidder.ActionType.BID, nextBid);
                }
                if (spread <= 4 || self.currentBid() > maxCard * 700) {
                    return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
                }
                if (nextBid <= funds * 0.4) {
                    return new AiBidder.Action(AiBidder.ActionType.BID, nextBid);
                }
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            if (nextBid > valueCeiling || nextBid > funds * 0.6) {
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            if (spread <= 3 && highestBid >= 2_000) {
                return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
            }

            // Medium chance (65%) to bid
            if (self.nextRandom().nextInt(100) < 65) {
                return new AiBidder.Action(AiBidder.ActionType.BID, nextBid);
            }
            return new AiBidder.Action(AiBidder.ActionType.TAKE_LOWEST, 0);
        }
    };

    public abstract AiBidder.Action decide(PlayerState self, int highestBid, String highestBidderName,
                                           List<Integer> remainingCards, int activePlayers);
}
