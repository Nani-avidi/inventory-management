package com.ecommerce;

import com.ecommerce.exception.DuplicateProductException;
import com.ecommerce.exception.InvalidProductDataException;
import com.ecommerce.inventory.InventoryService;
import com.ecommerce.models.Product;

import java.util.List;
import java.util.Scanner; 

public class InventoryManagementApp {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        InventoryService inventoryService = new InventoryService();

        while (true) {
            printMenu();
            System.out.print("Enter your choice: ");
            String input = scanner.nextLine();

            int choice;
            try {
                choice = Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid choice. Please enter a number between 1 and 7.\n");
                continue;
            }

            try {
                switch (choice) {
                    case 1 : addProduct(inventoryService, scanner); break;
                    case 2 : getProductsSortedByPrice(inventoryService); break;
                    case 3 : getProductsBelowSpecificPrice(inventoryService, scanner); break;
                    case 4 : updateProduct(inventoryService, scanner); break;
                    case 5 : deleteProduct(inventoryService, scanner); break;
                    case 6 : calculateTotalInventoryValue(inventoryService); break;
                    case 7 : {
                        System.out.println("Exiting application. Goodbye!");
                        return;
                    }
                    default : System.out.println("Invalid choice. Please enter a number between 1 and 7.\n"); break;
                }
            
            }
            catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            } catch (Exception e) {
                System.out.println("An unexpected error occurred: " + e.getMessage());
            }
            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("\n=== E-Commerce Warehouse Console ===");
        System.out.println("1. Add Product");
        System.out.println("2. Get Products Sorted by Price");
        System.out.println("3. Get Products Below Specific Price");
        System.out.println("4. Update Product");
        System.out.println("5. Delete Product");
        System.out.println("6. Calculate Total Inventory Value");
        System.out.println("7. Exit");
    }

    private static void addProduct(InventoryService service, Scanner scanner) {
        try {
            System.out.print("Enter product name: ");
            String name = scanner.nextLine();
            System.out.print("Enter product description: ");
            String desc = scanner.nextLine();
            System.out.print("Enter product price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter product quantity: ");
            int qty = Integer.parseInt(scanner.nextLine().trim());

            service.addProduct(name, desc, price, qty);
        } catch (InvalidProductDataException | DuplicateProductException e) {
            System.out.println("Error adding product: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error adding product: Invalid number format.");
        }
    }

    private static void getProductsSortedByPrice(InventoryService service) {
        System.out.println("Products sorted by price:");
        List<Product> list = service.getProductsSortedByPrice();
        if (list.isEmpty()) {
            System.out.println("(no products)");
        } else list.forEach(System.out::println);
    }

    private static void getProductsBelowSpecificPrice(InventoryService service, Scanner scanner) {
        try {
            System.out.print("Enter price limit: ");
            double limit = Double.parseDouble(scanner.nextLine().trim());
            System.out.println("Products below price " + limit + ":");
            List<Product> list = service.getProductsBelowPrice(limit);
            if (list.isEmpty()) {
                System.out.println("(no matching products)");
            } else list.forEach(System.out::println);
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format for price limit.");
        }
    }

    private static void updateProduct(InventoryService service, Scanner scanner) {
        try {
            System.out.print("Enter product ID to update: ");
            String id = scanner.nextLine();
            System.out.print("Enter new price: ");
            double price = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter new quantity: ");
            int qty = Integer.parseInt(scanner.nextLine().trim());
            service.updateProduct(id, price, qty);
        } catch (InvalidProductDataException e) {
            System.out.println("Error updating product: " + e.getMessage());
        }catch (NumberFormatException e) {
            System.out.println("Error updating product: Invalid number format.");
        }
        
        catch (IllegalArgumentException e) {
            System.out.println("Error updating product: " + e.getMessage());
        } 
    }

    private static void deleteProduct(InventoryService service, Scanner scanner) {
        try {
            System.out.print("Enter product ID to delete: ");
            String id = scanner.nextLine();
            service.deleteProduct(id);
        } catch (IllegalArgumentException e) {
            System.out.println("Error deleting product: " + e.getMessage());
        }
    }

    private static void calculateTotalInventoryValue(InventoryService service) {
        double total = service.calculateTotalInventoryValue();
        System.out.println("Total inventory value: " + total);
    }
}
