package services;

import dtos.Inventory;
import java.util.HashMap;
import java.util.Map;

public class InventoryService {
    private Map<String, Inventory> inventory = new HashMap<>();

    public synchronized void addStock(String productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Invalid quantity");
        }

        inventory.putIfAbsent(productId, new Inventory(productId, 0));
        inventory.get(productId).addAvailableQuantity(quantity);
    }

    public synchronized boolean reserveStock(Map<String, Integer> requestedItems) {
        for (Map.Entry<String, Integer> entry : requestedItems.entrySet()) {
            Inventory item = inventory.get(entry.getKey());
            if (item == null || item.getAvailableQuantity() < entry.getValue()) {
                return false;
            }
        }

        for (Map.Entry<String, Integer> entry : requestedItems.entrySet()) {
            inventory.get(entry.getKey()).reserveQuantity(entry.getValue());
        }

        return true;
    }

    public synchronized void releaseReservation(Map<String, Integer> items) {
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            inventory.get(entry.getKey()).releaseReservedQuantity(entry.getValue());
        }
    }

    public synchronized void commitReservation(Map<String, Integer> items) {
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            inventory.get(entry.getKey()).commitReservedQuantity(entry.getValue());
        }
    }

    public synchronized void restock(Map<String, Integer> items) {
        for (Map.Entry<String, Integer> entry : items.entrySet()) {
            inventory.get(entry.getKey()).addAvailableQuantity(entry.getValue());
        }
    }

    public synchronized int getAvailableQuantity(String productId) {
        Inventory item = inventory.get(productId);
        return item == null ? 0 : item.getAvailableQuantity();
    }
}