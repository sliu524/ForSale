package forsale;

import java.util.List;

/** Shows property cards only to human players. */
public final class CardDisplay {
    private CardDisplay() {}

    public static void showHumanHand(PlayerState player) {
        if (player.type() != Player.PlayerType.HUMAN) {
            return;
        }
        List<Integer> cards = player.propertyCards();
        if (cards.isEmpty()) {
            System.out.println("  You have no cards.");
            return;
        }
        System.out.printf("  Your cards: %s%n", cards);
    }
}
