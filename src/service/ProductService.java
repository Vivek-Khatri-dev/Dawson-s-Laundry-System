package service;

import db.FileDatabase;
import model.Product;

import java.util.List;

public class ProductService {

    public static List<Product> getProducts() {
        return FileDatabase.loadProducts();
    }

    public static void showProducts() {
        System.out.println("\n----- Product List -----");
        for (Product p : getProducts()) {
            System.out.printf("%2d. %-25s Rs %d%n", p.getId(), p.getName(), p.getPrice());
        }
    }

    public static Product getProductById(int id) {
        for (Product p : getProducts()) {
            if (p.getId() == id) return p;
        }
        return null;
    }
}