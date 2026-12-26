package dtos;

import enums.Category;
import java.math.BigDecimal;
public class Product{
    private String id;
    private String name;
    private String description;
    private BigDecimal price;
    private Category category;

    public Product(String id, String name, String description,
                   BigDecimal price, Category category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public String getDescription() {
        return description;
    }

    public Category getCategory() {
        return category;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String toString() {
        return name + " - Rs. " + price;
    }
}