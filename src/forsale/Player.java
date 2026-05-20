package forsale;

public record Player(int seat, String name, PlayerType type) {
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
