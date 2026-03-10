package service;

import model.BillItem;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;
import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.print.attribute.standard.Copies;

public class ReceiptPrinter {

    private static final String RECEIPTS_FOLDER = "receipts";

    public static void printOrSave(int receiptNo, String customer, LocalDate createDate,
                                   LocalDate deliveryDate, List<BillItem> items, double total) {

        String content = buildReceipt(receiptNo, customer, createDate, deliveryDate, items, total);

        System.out.println(content);

        boolean printed = tryPrint(content);

        if (printed) {
            System.out.println("Receipt sent to printer successfully!");
        } else {
            System.out.println("No printer found. Saving receipt to file...");
            saveToFile(receiptNo, customer, content);
        }
    }

    private static boolean tryPrint(String content) {
        try {
            DocFlavor flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE;
            PrintRequestAttributeSet attrs = new HashPrintRequestAttributeSet();
            attrs.add(new Copies(1));

            javax.print.PrintService[] services = PrintServiceLookup.lookupPrintServices(flavor, attrs);
            if (services == null || services.length == 0) return false;

            javax.print.PrintService printer = PrintServiceLookup.lookupDefaultPrintService();
            if (printer == null) printer = services[0];

            DocPrintJob job = printer.createPrintJob();
            byte[] bytes = content.getBytes();
            Doc doc = new SimpleDoc(bytes, flavor, null);
            job.print(doc, attrs);
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    private static void saveToFile(int receiptNo, String customer, String content) {
        try {
            Path folder = Paths.get(RECEIPTS_FOLDER);
            if (!Files.exists(folder)) Files.createDirectories(folder);

            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
            String safeName  = customer.replaceAll("[^a-zA-Z0-9]", "_");
            String fileName  = String.format("Receipt_%03d_%s_%s.txt", receiptNo, safeName, timestamp);

            Path filePath = folder.resolve(fileName);
            Files.writeString(filePath, content);

            System.out.println("Receipt saved to: " + filePath.toAbsolutePath());

        } catch (IOException e) {
            System.out.println("Failed to save receipt: " + e.getMessage());
        }
    }

    private static String buildReceipt(int receiptNo, String customer, LocalDate createDate,
                                       LocalDate deliveryDate, List<BillItem> items, double total) {

        StringBuilder sb = new StringBuilder();
        String line     = "================================\n";
        String thinLine = "--------------------------------\n";

        sb.append("\n").append(line);
        sb.append("       Dawson's Laundry         \n");
        sb.append("     Professional Cleaning       \n");
        sb.append(line);
        sb.append(String.format("Receipt No  : #%03d\n", receiptNo));
        sb.append(String.format("Customer    : %s\n",    customer));
        sb.append(String.format("Date        : %s\n",    createDate));
        sb.append(String.format("Delivery    : %s\n",    deliveryDate));
        sb.append(thinLine);
        sb.append(String.format("%-18s %4s %8s\n", "Item", "Qty", "Amount"));
        sb.append(thinLine);

        for (BillItem item : items) {
            sb.append(String.format("%-18s %4d %8.2f\n",
                item.getName(), item.getQuantity(), item.getSubtotal()));
        }

        sb.append(thinLine);
        sb.append(String.format("%-18s %4s %8.2f\n", "TOTAL", "Rs", total));
        sb.append("Status      : PENDING\n");
        sb.append(line);
        sb.append("  Thank you for your business!   \n");
        sb.append(line).append("\n");

        return sb.toString();
    }
}