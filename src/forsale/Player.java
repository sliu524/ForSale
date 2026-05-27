package forsale;

/**
 * Immutable player descriptor used during setup and throughout the game.
 *
 * `seat` is the player's seating order, `name` is display name, and
 * `type` distinguishes human vs AI players.
 */
public final class Player {
    private final int seat;
    private final String name;
    private final PlayerType type;

    public Player(int seat, String name, PlayerType type) {
        this.seat = seat;
        this.name = name;
        this.type = type;
    }

    public int seat() { return seat; }
    public String name() { return name; }
    public PlayerType type() { return type; }

    public enum PlayerType {
        HUMAN("Human"),
        AI("AI");

        private final String label;

        PlayerType(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }
}
