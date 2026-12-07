package me.josh.cubits.menus.shopkeepers;

public class ShopOffer {
    private final int cost;
    private final int amount;

    public ShopOffer(int cost, int amount) {
        this.cost = Math.max(0, cost);
        this.amount = Math.max(1, amount);
    }

    public int getCost() {
        return cost;
    }

    public int getAmount() {
        return amount;
    }
}