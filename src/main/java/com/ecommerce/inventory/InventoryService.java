package com.ecommerce.inventory;

import com.ecommerce.exception.DuplicateProductException;
import com.ecommerce.exception.InvalidProductDataException;
import com.ecommerce.models.Product;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class InventoryService {
    private final List<Product> inventory = new ArrayList<>();

    public void addProduct(String name, String description, double price, int quantity)
            throws InvalidProductDataException, DuplicateProductException {
        String id = UUID.randomUUID().toString();
        Product product = new Product(id, name, description, price, quantity);

        Predicate<Product> isValid = p -> p.getPrice() > 0 && p.getQuantity() > 0;
        if (!isValid.test(product)) {
            throw new InvalidProductDataException("Invalid product data provided: Price and quantity must be positive.");
        }

        boolean duplicate = inventory.stream().anyMatch(p -> p.getId().equals(id));
        if (duplicate) {
            throw new DuplicateProductException("Duplicate ID detected. Cannot add product.");
        }

        inventory.add(product); // Method reference could also be used
        System.out.println("Product added: " + product);
    }

    public List<Product> getProductsSortedByPrice() {
        return inventory.stream()
                .sorted(Comparator.comparingDouble(Product::getPrice))
                .collect(Collectors.toList());
    }

    public List<Product> getProductsBelowPrice(double priceLimit) {
        if (priceLimit < 0) return Collections.emptyList();
        return inventory.stream()
                .filter(p -> p.getPrice() < priceLimit)
                .map(Product::new)
                .collect(Collectors.toList());
    }

    public void updateProduct(String id, double newPrice, int newQuantity)
            throws InvalidProductDataException {
        Predicate<double[]> validUpdate = arr -> arr[0] > 0 && arr[1] >= 0;
        if (!validUpdate.test(new double[]{newPrice, newQuantity})) {
            throw new InvalidProductDataException("Invalid update data: Price must be positive, and quantity cannot be negative.");
        }

        Product product = inventory.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product with ID: " + id + " not found."));

        product.setPrice(newPrice);
        product.setQuantity(newQuantity);
        System.out.println("Product updated: " + product);
    }

    public void deleteProduct(String id) {
        boolean exists = inventory.stream().anyMatch(p -> p.getId().equals(id));
        if (!exists) throw new IllegalArgumentException("Product with ID: " + id + " not found.");
        inventory.removeIf(p -> p.getId().equals(id));
        System.out.println("Product deleted with ID: " + id);
    }

    public double calculateTotalInventoryValue() {
        return inventory.stream()
                .mapToDouble(p -> p.getPrice() * p.getQuantity())
                .sum();
    }
}
