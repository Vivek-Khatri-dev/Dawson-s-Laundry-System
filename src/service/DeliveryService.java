package service;

import db.FileDatabase;
import model.Bill;
import model.BillItem;

import java.util.Scanner;

public class DeliveryService {

    public static void deliverBill() {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Receipt Number: ");
        int receiptNo = sc.nextInt();
        sc.nextLine();

        Bill bill = FileDatabase.loadBill(receiptNo);

        if (bill == null) {
            System.out.println("Receipt #" + receiptNo + " not found.");
            return;
        }

        printBillDetails(bill);

        if (bill.getStatus().equals("PAID")) {
            System.out.println("This bill is already PAID.");
            return;
        }

        System.out.print("\nMark as Delivered / PAID? (yes/no): ");
        String ans = sc.nextLine();

        if (ans.equalsIgnoreCase("yes")) {
            FileDatabase.updateBillStatus(receiptNo, "PAID");
            System.out.println("Bill #" + receiptNo + " marked as PAID.");
        }
    }

    public static void printBillDetails(Bill bill) {

        System.out.println("\n================================");
        System.out.printf("Receipt No  : #%03d%n",      bill.getReceiptNo());
        System.out.println("Customer    : " + bill.getCustomerName());
        System.out.println("Date        : " + bill.getCreateDate());
        System.out.println("Delivery    : " + bill.getDeliveryDate());
        System.out.println("Status      : " + bill.getStatus());
        System.out.println("--------------------------------");

        for (BillItem item : bill.getItems()) {
            System.out.printf("  %-18s x%d   Rs %.2f%n",
                item.getName(), item.getQuantity(), item.getSubtotal());
        }

        System.out.println("--------------------------------");
        System.out.printf("Total       : Rs %.2f%n", bill.getTotalAmount());
        System.out.println("================================");
    }
}