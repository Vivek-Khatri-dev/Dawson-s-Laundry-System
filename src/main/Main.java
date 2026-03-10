package main;

import db.FileDatabase;
import java.util.Scanner;
import service.BillManagerService;
import service.BillingService;
import service.DeliveryService;
import service.ProductManagerService;

public class Main {

    public static void main(String[] args) {

        // Auto backup on startup
        FileDatabase.autoBackup();

        Scanner sc = new Scanner(System.in);

        while (true) {

            System.out.println("\n╔══════════════════════════════════╗");
            System.out.println("║     Dawson's Laundry System      ║");
            System.out.println("╠══════════════════════════════════╣");
            System.out.println("║  1. Create Bill                  ║");
            System.out.println("║  2. Deliver / Fetch Bill         ║");
            System.out.println("║  3. View All Bills               ║");
            System.out.println("║  4. Edit a Bill                  ║");
            System.out.println("║  5. Delete a Bill                ║");
            System.out.println("║  6. Daily Sales Report           ║");
            System.out.println("║  7. Manage Products              ║");
            System.out.println("║  8. Backup Data                  ║");
            System.out.println("║  9. Exit                         ║");
            System.out.println("╚══════════════════════════════════╝");
            System.out.print("Choose option: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: BillingService.createBill();            break;
                case 2: DeliveryService.deliverBill();          break;
                case 3: BillManagerService.viewAllBills();      break;
                case 4: BillingService.editBill();              break;
                case 5: BillManagerService.deleteBill();        break;
                case 6: BillManagerService.dailyReport();       break;
                case 7: ProductManagerService.manageProducts(); break;
                case 8: FileDatabase.manualBackup();            break;
                case 9:
                    System.out.println("Goodbye!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid option. Try again.");
            }
        }
    }
}