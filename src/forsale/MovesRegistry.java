package forsale;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Central registry for recording moves so UI components can display them.
 */
public final class MovesRegistry {
    private static final List<Move> moves = new ArrayList<>();
    private static Consumer<Move> listener;

    private MovesRegistry() {}

    public static synchronized void record(Move m) {
        moves.add(m);
        if (listener != null) {
            listener.accept(m);
        }
    }

    public static synchronized List<Move> all() {
        return List.copyOf(moves);
    }

    public static synchronized void setListener(Consumer<Move> l) {
        listener = l;
    }
}
