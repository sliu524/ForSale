package forsale;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class PlayerState {
    private final Player player;
    private int money;
    private int currentBid;
    private boolean activeInAuction;
    private final List<Integer> propertyCards = new ArrayList<>();

    public PlayerState(Player player, int startingMoney) {
        this.player = player;
        this.money = startingMoney;
        this.activeInAuction = true;
    }

    public Player player() {
        return player;
    }

    public String name() {
        return player.name();
    }

    public int seat() {
        return player.seat();
    }

    public Player.PlayerType type() {
        return player.type();
    }

    public int money() {
        return money;
    }

    public int currentBid() {
        return currentBid;
    }

    public boolean isActiveInAuction() {
        return activeInAuction;
    }

    public List<Integer> propertyCards() {
        return Collections.unmodifiableList(propertyCards);
    }

    /** Resets auction state only; funds carry over between rounds. */
    public void resetForAuction() {
        currentBid = 0;
        activeInAuction = true;
    }

    public void setCurrentBid(int amount) {
        currentBid = amount;
    }

    public void pay(int amount) {
        money -= amount;
    }

    public void takeCard(int card) {
        propertyCards.add(card);
    }

    public boolean removeCard(int card) {
        return propertyCards.remove(Integer.valueOf(card));
    }

    public boolean hasCard(int card) {
        return propertyCards.contains(card);
    }

    public void addMoney(int amount) {
        money += amount;
    }

    public void dropOutOfAuction() {
        activeInAuction = false;
    }
}
