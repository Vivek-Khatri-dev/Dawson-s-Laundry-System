package model;

public class BillItem {

    private String name;
    private int quantity;
    private double price;
    private double subtotal;

    public BillItem(String name, int quantity, double price) {
        this.name = name;
        this.quantity = quantity;
        this.price = price;
        this.subtotal = quantity * price;
    }

    public String getName()     { return name; }
    public int getQuantity()    { return quantity; }
    public double getPrice()    { return price; }
    public double getSubtotal() { return subtotal; }
}
