package forsale;

/**
 * Immutable value object recording a single action taken during an auction round.
 * Kept simple: round, player, type, amount (bid or paid), card (if taken), summary.
 */
public final class Move {
    private final int round;
    private final String playerName;
    private final MoveType type;
    private final int amount;
    private final Integer card;
    private final String summary;

    public Move(int round,
                String playerName,
                MoveType type,
                int amount,
                Integer card,
                String summary) {
        this.round = round;
        this.playerName = playerName;
        this.type = type;
        this.amount = amount;
        this.card = card;
        this.summary = summary;
    }

    public int round() { return round; }
    public String playerName() { return playerName; }
    public MoveType type() { return type; }
    public int amount() { return amount; }
    public Integer card() { return card; }
    public String summary() { return summary; }

    public enum MoveType {
        BID,
        TAKE_LOWEST,
        WIN_HIGHEST
    }
}
