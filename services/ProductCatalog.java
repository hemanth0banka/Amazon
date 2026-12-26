package services;

import dtos.Product;
import java.util.*;

public class ProductCatalog {
    private Map<String, Product> products = new HashMap<>();

    public void addProduct(Product product) {
        products.put(product.getId(), product);
    }

    public Product getProduct(String productId) {
        Product product = products.get(productId);

        if (product == null) {
            throw new RuntimeException("Product not found");
        }

        return product;
    }

    public List<Product> search(String keyword) {
        List<Product> result = new ArrayList<>();

        for (Product product : products.values()) {
            if (product.getName().toLowerCase()
                    .contains(keyword.toLowerCase())) {
                result.add(product);
            }
        }

        return result;
    }

    public List<Product> getAllProducts() {
        return new ArrayList<>(products.values());
    }
}