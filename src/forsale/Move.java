package forsale;

public record Move(
        int round,
        String playerName,
        MoveType type,
        int bidAmount,
        int moneyPaid,
        Integer cardTaken,
        String summary) {

    public enum MoveType {
        BID,
        TAKE_LOWEST,
        WIN_HIGHEST
    }
}
