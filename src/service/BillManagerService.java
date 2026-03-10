package service;

import db.FileDatabase;
import model.Bill;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class BillManagerService {

    // ── View all bills ─────────────────────────────────────────────────────
    public static void viewAllBills() {

        List<Bill> bills = FileDatabase.loadAllBills();

        if (bills.isEmpty()) {
            System.out.println("\nNo bills found.");
            return;
        }

        System.out.println("\n========================================");
        System.out.println("           ALL BILLS");
        System.out.println("========================================");
        System.out.printf("%-6s %-20s %-12s %-10s %s%n",
            "#", "Customer", "Date", "Amount", "Status");
        System.out.println("----------------------------------------");

        int pendingCount = 0;
        int paidCount    = 0;
        double totalAmt  = 0;

        for (Bill b : bills) {
            System.out.printf("#%-5d %-20s %-12s Rs%-7.0f %s%n",
                b.getReceiptNo(),
                b.getCustomerName(),
                b.getCreateDate(),
                b.getTotalAmount(),
                b.getStatus());

            totalAmt += b.getTotalAmount();
            if (b.getStatus().equals("PENDING")) pendingCount++;
            else paidCount++;
        }

        System.out.println("----------------------------------------");
        System.out.printf("Total Bills: %d  |  Pending: %d  |  Paid: %d%n",
            bills.size(), pendingCount, paidCount);
        System.out.printf("Total Value : Rs %.2f%n", totalAmt);
        System.out.println("========================================");
    }

    // ── Delete a bill ──────────────────────────────────────────────────────
    public static void deleteBill() {

        Scanner sc = new Scanner(System.in);

        System.out.print("\nEnter Receipt Number to Delete: ");
        int receiptNo = sc.nextInt();
        sc.nextLine();

        Bill bill = FileDatabase.loadBill(receiptNo);

        if (bill == null) {
            System.out.println("Receipt #" + receiptNo + " not found.");
            return;
        }

        System.out.println("Customer : " + bill.getCustomerName());
        System.out.printf("Amount   : Rs %.2f%n", bill.getTotalAmount());
        System.out.println("Status   : " + bill.getStatus());
        System.out.print("\nAre you sure you want to DELETE this bill? (yes/no): ");
        String confirm = sc.nextLine();

        if (confirm.equalsIgnoreCase("yes")) {
            boolean deleted = FileDatabase.deleteBill(receiptNo);
            if (deleted) {
                System.out.println("Bill #" + receiptNo + " deleted successfully.");
            } else {
                System.out.println("Could not delete bill.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // ── Daily sales report ─────────────────────────────────────────────────
    public static void dailyReport() {

        List<Bill> bills   = FileDatabase.loadAllBills();
        LocalDate today    = LocalDate.now();
        double dailyTotal  = 0;
        int count          = 0;

        System.out.println("\n========================================");
        System.out.println("     DAILY SALES REPORT — " + today);
        System.out.println("========================================");
        System.out.printf("%-6s %-20s %-10s %s%n", "#", "Customer", "Amount", "Status");
        System.out.println("----------------------------------------");

        for (Bill b : bills) {
            if (b.getCreateDate().equals(today)) {
                System.out.printf("#%-5d %-20s Rs%-7.0f %s%n",
                    b.getReceiptNo(),
                    b.getCustomerName(),
                    b.getTotalAmount(),
                    b.getStatus());
                dailyTotal += b.getTotalAmount();
                count++;
            }
        }

        if (count == 0) {
            System.out.println("No bills created today.");
        }

        System.out.println("----------------------------------------");
        System.out.printf("Bills Today  : %d%n", count);
        System.out.printf("Total Earned : Rs %.2f%n", dailyTotal);
        System.out.println("========================================");
    }
}