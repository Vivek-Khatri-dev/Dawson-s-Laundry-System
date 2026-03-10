package db;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.Bill;
import model.BillItem;
import model.Product;

public class FileDatabase {

    private static final String DATA_FILE    = "dawsons_data.txt";
    private static final String PRODUCT_FILE = "dawsons_products.txt";
    private static final String BACKUP_DIR   = "backups";

    // ═══════════════════════════════════════════════════════
    //  BILL OPERATIONS
    // ═══════════════════════════════════════════════════════

    public static int saveBill(Bill bill) {

        int receiptNo = getNextReceiptNo();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DATA_FILE, true))) {

            bw.write("BILL|" + receiptNo + "|"
                    + bill.getCustomerName() + "|"
                    + bill.getCreateDate()   + "|"
                    + bill.getDeliveryDate() + "|"
                    + bill.getTotalAmount()  + "|"
                    + bill.getStatus());
            bw.newLine();

            for (BillItem item : bill.getItems()) {
                bw.write("ITEM|" + receiptNo + "|"
                        + item.getName()     + "|"
                        + item.getQuantity() + "|"
                        + item.getPrice()    + "|"
                        + item.getSubtotal());
                bw.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving bill: " + e.getMessage());
        }

        autoBackup();
        return receiptNo;
    }

    public static Bill loadBill(int receiptNo) {

        if (!Files.exists(Paths.get(DATA_FILE))) return null;

        Bill bill = null;
        List<BillItem> items = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(DATA_FILE))) {

            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p[0].equals("BILL") && Integer.parseInt(p[1]) == receiptNo) {
                    bill = new Bill(receiptNo, p[2],
                        LocalDate.parse(p[3]), LocalDate.parse(p[4]),
                        Double.parseDouble(p[5]), p[6], new ArrayList<>());
                }
                if (p[0].equals("ITEM") && Integer.parseInt(p[1]) == receiptNo) {
                    items.add(new BillItem(p[2], Integer.parseInt(p[3]), Double.parseDouble(p[4])));
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading data: " + e.getMessage());
        }

        if (bill != null) bill.getItems().addAll(items);
        return bill;
    }

    public static List<Bill> loadAllBills() {

        List<Bill> bills = new ArrayList<>();
        if (!Files.exists(Paths.get(DATA_FILE))) return bills;

        try (BufferedReader br = new BufferedReader(new FileReader(DATA_FILE))) {

            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p[0].equals("BILL") && !p[6].equals("CANCELLED")) {
                    bills.add(new Bill(Integer.parseInt(p[1]), p[2],
                        LocalDate.parse(p[3]), LocalDate.parse(p[4]),
                        Double.parseDouble(p[5]), p[6], new ArrayList<>()));
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading data: " + e.getMessage());
        }

        return bills;
    }

    public static void updateBillStatus(int receiptNo, String newStatus) {

        if (!Files.exists(Paths.get(DATA_FILE))) return;

        try {
            List<String> lines   = Files.readAllLines(Paths.get(DATA_FILE));
            List<String> updated = new ArrayList<>();

            for (String line : lines) {
                String[] p = line.split("\\|");
                if (p[0].equals("BILL") && Integer.parseInt(p[1]) == receiptNo) {
                    p[6] = newStatus;
                    line  = String.join("|", p);
                }
                updated.add(line);
            }

            Files.write(Paths.get(DATA_FILE), updated);

        } catch (IOException e) {
            System.out.println("Error updating bill: " + e.getMessage());
        }

        autoBackup();
    }

    public static boolean deleteBill(int receiptNo) {

        if (!Files.exists(Paths.get(DATA_FILE))) return false;

        try {
            List<String> lines   = Files.readAllLines(Paths.get(DATA_FILE));
            List<String> updated = new ArrayList<>();
            boolean found        = false;

            for (String line : lines) {
                String[] p = line.split("\\|");
                if ((p[0].equals("BILL") || p[0].equals("ITEM"))
                        && Integer.parseInt(p[1]) == receiptNo) {
                    found = true;
                    continue;
                }
                updated.add(line);
            }

            Files.write(Paths.get(DATA_FILE), updated);
            autoBackup();
            return found;

        } catch (IOException e) {
            System.out.println("Error deleting bill: " + e.getMessage());
            return false;
        }
    }

    public static boolean editBill(int receiptNo, List<BillItem> newItems, double newTotal) {

        if (!Files.exists(Paths.get(DATA_FILE))) return false;

        try {
            List<String> lines   = Files.readAllLines(Paths.get(DATA_FILE));
            List<String> updated = new ArrayList<>();
            boolean found        = false;

            for (String line : lines) {
                String[] p = line.split("\\|");
                if (p[0].equals("ITEM") && Integer.parseInt(p[1]) == receiptNo) {
                    continue; // remove old items
                }
                if (p[0].equals("BILL") && Integer.parseInt(p[1]) == receiptNo) {
                    p[5] = String.valueOf(newTotal);
                    line  = String.join("|", p);
                    found = true;
                }
                updated.add(line);
            }

            for (BillItem item : newItems) {
                updated.add("ITEM|" + receiptNo + "|"
                    + item.getName()     + "|"
                    + item.getQuantity() + "|"
                    + item.getPrice()    + "|"
                    + item.getSubtotal());
            }

            Files.write(Paths.get(DATA_FILE), updated);
            autoBackup();
            return found;

        } catch (IOException e) {
            System.out.println("Error editing bill: " + e.getMessage());
            return false;
        }
    }

    public static double getDailyTotal(LocalDate date) {

        double total = 0;
        if (!Files.exists(Paths.get(DATA_FILE))) return 0;

        try (BufferedReader br = new BufferedReader(new FileReader(DATA_FILE))) {

            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p[0].equals("BILL") && !p[6].equals("CANCELLED")) {
                    if (LocalDate.parse(p[3]).equals(date)) {
                        total += Double.parseDouble(p[5]);
                    }
                }
            }

        } catch (IOException e) {
            System.out.println("Error reading data: " + e.getMessage());
        }

        return total;
    }

    // ═══════════════════════════════════════════════════════
    //  PRODUCT OPERATIONS
    // ═══════════════════════════════════════════════════════

    public static List<Product> loadProducts() {

        if (!Files.exists(Paths.get(PRODUCT_FILE))) return getDefaultProducts();

        List<Product> products = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(PRODUCT_FILE))) {

            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p.length == 3) {
                    products.add(new Product(Integer.parseInt(p[0]), p[1], Integer.parseInt(p[2])));
                }
            }

        } catch (IOException e) {
            return getDefaultProducts();
        }

        return products;
    }

    public static void saveProducts(List<Product> products) {

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(PRODUCT_FILE, false))) {

            for (Product p : products) {
                bw.write(p.getId() + "|" + p.getName() + "|" + p.getPrice());
                bw.newLine();
            }

        } catch (IOException e) {
            System.out.println("Error saving products: " + e.getMessage());
        }
    }

    private static List<Product> getDefaultProducts() {

        List<Product> list = new ArrayList<>();
        list.add(new Product(1,  "Shalwar Kameez Cotton",     260));
        list.add(new Product(2,  "Shalwar Kameez Wash n Wear", 250));
        list.add(new Product(3,  "Shalwar Kameez Boski",      550));
        list.add(new Product(4,  "Shirt",                     130));
        list.add(new Product(5,  "Pant",                      200));
        list.add(new Product(6,  "Coat",                      750));
        list.add(new Product(7,  "Waist Coat",                700));
        list.add(new Product(8,  "Kambal",                    750));
        list.add(new Product(9,  "Towel",                     130));
        list.add(new Product(10, "Waist / Sando",              70));
        return list;
    }

    // ═══════════════════════════════════════════════════════
    //  BACKUP
    // ═══════════════════════════════════════════════════════

    public static void autoBackup() {

        try {
            Path backupFolder = Paths.get(BACKUP_DIR);
            if (!Files.exists(backupFolder)) Files.createDirectories(backupFolder);

            String today      = LocalDate.now().toString();
            Path   backupFile = backupFolder.resolve("backup_" + today + ".txt");

            if (!Files.exists(backupFile) && Files.exists(Paths.get(DATA_FILE))) {
                Files.copy(Paths.get(DATA_FILE), backupFile);
            }

        } catch (IOException ignored) {}
    }

    public static void manualBackup() {

        try {
            Path backupFolder = Paths.get(BACKUP_DIR);
            if (!Files.exists(backupFolder)) Files.createDirectories(backupFolder);

            String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            Path backupFile  = backupFolder.resolve("backup_" + timestamp + ".txt");

            if (Files.exists(Paths.get(DATA_FILE))) {
                Files.copy(Paths.get(DATA_FILE), backupFile);
                System.out.println("Backup saved: " + backupFile.toAbsolutePath());
            } else {
                System.out.println("No data to backup yet.");
            }

        } catch (IOException e) {
            System.out.println("Backup failed: " + e.getMessage());
        }
    }

    // ═══════════════════════════════════════════════════════
    //  HELPERS
    // ═══════════════════════════════════════════════════════

    private static int getNextReceiptNo() {

        int max = 0;
        if (!Files.exists(Paths.get(DATA_FILE))) return 1;

        try (BufferedReader br = new BufferedReader(new FileReader(DATA_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");
                if (p[0].equals("BILL")) {
                    int no = Integer.parseInt(p[1]);
                    if (no > max) max = no;
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading data: " + e.getMessage());
        }

        return max + 1;
    }
}