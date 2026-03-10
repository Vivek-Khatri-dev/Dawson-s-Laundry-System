package service;

import db.FileDatabase;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.Bill;
import model.BillItem;
import model.Product;

public class BillingService {

    public static void createBill() {

        Scanner sc = new Scanner(System.in);

        System.out.print("\nEnter Customer Name: ");
        String customer = sc.nextLine();

        LocalDate createDate   = LocalDate.now();
        LocalDate deliveryDate = createDate.plusDays(5);

        List<BillItem> items = collectItems(sc);

        if (items.isEmpty()) {
            System.out.println("No items added. Bill cancelled.");
            return;
        }

        double total = calcTotal(items);
        Bill bill = new Bill(0, customer, createDate, deliveryDate, total, "PENDING", items);
        int receiptNo = FileDatabase.saveBill(bill);

        ReceiptPrinter.printOrSave(receiptNo, customer, createDate, deliveryDate, items, total);
    }

    public static void editBill() {

        Scanner sc = new Scanner(System.in);

        System.out.print("\nEnter Receipt Number to Edit: ");
        int receiptNo = sc.nextInt();
        sc.nextLine();

        Bill bill = FileDatabase.loadBill(receiptNo);

        if (bill == null) {
            System.out.println("Receipt #" + receiptNo + " not found.");
            return;
        }

        if (bill.getStatus().equals("PAID")) {
            System.out.println("Cannot edit a PAID bill.");
            return;
        }

        System.out.println("Editing Bill #" + receiptNo + " for: " + bill.getCustomerName());
        System.out.println("Please re-enter all items:");

        List<BillItem> newItems = collectItems(sc);

        if (newItems.isEmpty()) {
            System.out.println("No items entered. Edit cancelled.");
            return;
        }

        double newTotal = calcTotal(newItems);
        boolean success = FileDatabase.editBill(receiptNo, newItems, newTotal);

        if (success) {
            System.out.println("Bill #" + receiptNo + " updated successfully!");
            System.out.printf("New Total: Rs %.2f%n", newTotal);
        } else {
            System.out.println("Could not update bill.");
        }
    }

    public static List<BillItem> collectItems(Scanner sc) {

        List<BillItem> items = new ArrayList<>();

        while (true) {
            ProductService.showProducts();
            System.out.print("\nEnter Product Number (0 to finish): ");
            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 0) break;

            Product product = ProductService.getProductById(choice);

            if (product == null) {
                System.out.println("Invalid product! Try again.");
                continue;
            }

            System.out.print("Enter Quantity: ");
            int qty = sc.nextInt();
            sc.nextLine();

            items.add(new BillItem(product.getName(), qty, product.getPrice()));
            System.out.println(product.getName() + " added.");
        }

        return items;
    }

    public static double calcTotal(List<BillItem> items) {
        double total = 0;
        for (BillItem i : items) total += i.getSubtotal();
        return total;
    }
}