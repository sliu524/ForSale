package forsale;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class Deck {
    private final List<Integer> drawPile = new ArrayList<>();

    public Deck(int minValue, int maxValue, Random random) {
        for (int value = minValue; value <= maxValue; value++) {
            drawPile.add(value);
        }
        Collections.shuffle(drawPile, random);
    }

    /**
     * Draws `count` cards from the top of the deck and returns them as a list.
     * The drawn cards are removed from the internal draw pile.
     *
     * @throws IllegalStateException if there are not enough cards remaining
     */
    public List<Integer> draw(int count) {
        if (drawPile.size() < count) {
            throw new IllegalStateException("Not enough cards left in deck.");
        }
        List<Integer> hand = new ArrayList<>(drawPile.subList(0, count));
        drawPile.subList(0, count).clear();
        return hand;
    }
}
