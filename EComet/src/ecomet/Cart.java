package ecomet;

import java.util.*;

public class Cart {
    // uses List<CartItem> internally
    private final List<CartItem> items = new ArrayList<>();
    private static final Cart INSTANCE = new Cart();

    private Cart() {}

    public static Cart getInstance() { return INSTANCE; }

    // All mutating operations are synchronized to be thread-safe
    public synchronized void addToCart(CartItem item) {
        // if product exists, increase qty (polymorphic behavior not needed here)
        for (CartItem it : items) {
            if (it.getProduct().getId() == item.getProduct().getId()) {
                it.setQty(it.getQty() + item.getQty());
                return;
            }
        }
        items.add(item);
    }

    public synchronized void removeFromCart(int productId) {
        items.removeIf(it -> it.getProduct().getId() == productId);
    }

    public synchronized List<CartItem> getItems() {
        // return a copy to avoid external sync issues (defensive copy)
        return new ArrayList<>(items);
    }

    public synchronized boolean isEmpty() { return items.isEmpty(); }

    public synchronized void clear() { items.clear(); }

    public synchronized double calculateTotal() {
        double t = 0;
        for (CartItem it : items) t += it.getQty() * it.getProduct().getPrice();
        return t;
    }
}
