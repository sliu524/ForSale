package forsale;

/**
 * Represents a player's secret sale choice: which card they sold.
 */
public final class SaleChoice {
	private final String playerName;
	private final int card;

	public SaleChoice(String playerName, int card) {
		this.playerName = playerName;
		this.card = card;
	}

	public String playerName() { return playerName; }
	public int card() { return card; }
}
