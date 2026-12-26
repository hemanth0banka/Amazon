package dtos;

public class Inventory{
    private String productId;
    private int availableQuantity;
    private int reservedQuantity;

    public Inventory(String productId,int quantity){
        this.productId = productId;
        this.availableQuantity = quantity;
        this.reservedQuantity = 0;
    }

     public String getProductId() {
        return productId;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }

    public void addAvailableQuantity(int quantity) {
        availableQuantity += quantity;
    }

    public void reserveQuantity(int quantity) {
        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    public void releaseReservedQuantity(int quantity) {
        availableQuantity += quantity;
        reservedQuantity -= quantity;
    }

    public void commitReservedQuantity(int quantity) {
        reservedQuantity -= quantity;
    }

}