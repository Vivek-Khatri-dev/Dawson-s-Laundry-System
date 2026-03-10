package service;

import db.FileDatabase;
import model.Product;

import java.util.List;
import java.util.Scanner;

public class ProductManagerService {

    public static void manageProducts() {

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n===== Manage Products =====");
            System.out.println("1. View All Products");
            System.out.println("2. Add New Product");
            System.out.println("3. Edit Product Price");
            System.out.println("4. Delete Product");
            System.out.println("5. Back to Main Menu");
            System.out.print("Choose: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: viewProducts();        break;
                case 2: addProduct(sc);        break;
                case 3: editProductPrice(sc);  break;
                case 4: deleteProduct(sc);     break;
                case 5: return;
                default: System.out.println("Invalid option.");
            }
        }
    }

    private static void viewProducts() {

        List<Product> products = FileDatabase.loadProducts();

        System.out.println("\n================================");
        System.out.println("         PRODUCT LIST");
        System.out.println("================================");
        System.out.printf("%-4s %-25s %s%n", "No.", "Product Name", "Price");
        System.out.println("--------------------------------");

        for (Product p : products) {
            System.out.printf("%-4d %-25s Rs %d%n", p.getId(), p.getName(), p.getPrice());
        }

        System.out.println("================================");
    }

    private static void addProduct(Scanner sc) {

        List<Product> products = FileDatabase.loadProducts();

        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Price (Rs): ");
        int price = sc.nextInt();
        sc.nextLine();

        int newId = products.stream().mapToInt(Product::getId).max().orElse(0) + 1;
        products.add(new Product(newId, name, price));

        FileDatabase.saveProducts(products);
        System.out.println("Product '" + name + "' added successfully!");
    }

    private static void editProductPrice(Scanner sc) {

        viewProducts();
        List<Product> products = FileDatabase.loadProducts();

        System.out.print("Enter Product Number to Edit: ");
        int id = sc.nextInt();
        sc.nextLine();

        for (Product p : products) {
            if (p.getId() == id) {
                System.out.println("Current Price of '" + p.getName() + "': Rs " + p.getPrice());
                System.out.print("Enter New Price: ");
                int newPrice = sc.nextInt();
                sc.nextLine();
                p.setPrice(newPrice);
                FileDatabase.saveProducts(products);
                System.out.println("Price updated to Rs " + newPrice);
                return;
            }
        }

        System.out.println("Product not found.");
    }

    private static void deleteProduct(Scanner sc) {

        viewProducts();
        List<Product> products = FileDatabase.loadProducts();

        System.out.print("Enter Product Number to Delete: ");
        int id = sc.nextInt();
        sc.nextLine();

        Product toRemove = null;
        for (Product p : products) {
            if (p.getId() == id) {
                toRemove = p;
                break;
            }
        }

        if (toRemove == null) {
            System.out.println("Product not found.");
            return;
        }

        System.out.print("Delete '" + toRemove.getName() + "'? (yes/no): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            products.remove(toRemove);
            FileDatabase.saveProducts(products);
            System.out.println("Product deleted.");
        } else {
            System.out.println("Cancelled.");
        }
    }
}