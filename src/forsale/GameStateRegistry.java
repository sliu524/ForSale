package forsale;

import java.util.function.BiConsumer;

/**
 * Central registry for publishing game state updates (available cards, rewards, etc.)
 * so UI components can display them in real time.
 */
public final class GameStateRegistry {
    private static BiConsumer<String, Object> listener;

    private GameStateRegistry() {}

    public static synchronized void publishAvailableCards(java.util.List<Integer> cards) {
        if (listener != null) {
            listener.accept("CARDS", cards);
        }
    }

    public static synchronized void publishRewards(int[] rewards) {
        if (listener != null) {
            listener.accept("REWARDS", rewards);
        }
    }

    public static synchronized void setListener(BiConsumer<String, Object> l) {
        listener = l;
    }
}
