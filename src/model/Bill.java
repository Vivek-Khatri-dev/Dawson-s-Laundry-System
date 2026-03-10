package model;

import java.time.LocalDate;
import java.util.List;

public class Bill {

    private int receiptNo;
    private String customerName;
    private LocalDate createDate;
    private LocalDate deliveryDate;
    private double totalAmount;
    private String status;
    private List<BillItem> items;

    public Bill(int receiptNo, String customerName, LocalDate createDate,
                LocalDate deliveryDate, double totalAmount, String status, List<BillItem> items) {
        this.receiptNo = receiptNo;
        this.customerName = customerName;
        this.createDate = createDate;
        this.deliveryDate = deliveryDate;
        this.totalAmount = totalAmount;
        this.status = status;
        this.items = items;
    }

    public int getReceiptNo()        { return receiptNo; }
    public String getCustomerName()  { return customerName; }
    public LocalDate getCreateDate() { return createDate; }
    public LocalDate getDeliveryDate(){ return deliveryDate; }
    public double getTotalAmount()   { return totalAmount; }
    public String getStatus()        { return status; }
    public List<BillItem> getItems() { return items; }

    public void setStatus(String status) { this.status = status; }
}
