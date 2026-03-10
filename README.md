# Dawson's Laundry System

A simple laundry billing and management system built in Java. No internet or database setup required — just install Java and double-click `run.bat` to start.

---

## Requirements

- **Java** (JDK or JRE) must be installed on the computer
- Download Java from: https://www.java.com/download
- No MySQL, no database setup, no internet needed

---

## How to Run

1. Make sure Java is installed
2. Double-click **`run.bat`**
3. The program will compile and launch automatically in a terminal window

---

## Project Structure

```
DawsonsLaundrySystem/
│
├── src/
│     ├── db/
│     │     └── FileDatabase.java         — Handles all data storage
│     ├── model/
│     │     ├── Bill.java                 — Bill data model
│     │     ├── BillItem.java             — Bill item data model
│     │     └── Product.java              — Product data model
│     ├── service/
│     │     ├── BillingService.java       — Create and edit bills
│     │     ├── BillManagerService.java   — View, delete, daily report
│     │     ├── DeliveryService.java      — Mark bills as delivered/paid
│     │     ├── ProductService.java       — Load and display products
│     │     ├── ProductManagerService.java— Add/edit/delete products
│     │     └── ReceiptPrinter.java       — Print or save receipts
│     └── main/
│           └── Main.java                 — Main menu entry point
│
├── .vscode/
│     └── settings.json                  — VS Code Java settings
│
├── receipts/                            — Auto-created, stores receipt .txt files
├── backups/                             — Auto-created, stores daily data backups
├── dawsons_data.txt                     — All bills and items (auto-created)
├── dawsons_products.txt                 — Custom product list (auto-created)
└── run.bat                              — Double-click to launch the program
```

---

## Features

### 1. Create Bill
- Enter customer name
- Select products from the list and enter quantities
- Bill is saved automatically with a unique receipt number
- Receipt is printed to screen and saved to the `receipts/` folder
- If a printer is connected, receipt is sent to the printer automatically

### 2. Deliver / Fetch Bill
- Enter a receipt number to look up a bill
- View full bill details including items, total, and status
- Mark the bill as **PAID** once delivered

### 3. View All Bills
- Displays a full list of all bills (PENDING and PAID)
- Shows receipt number, customer name, date, amount, and status
- Summary at the bottom shows total bills, pending count, paid count, and total value

### 4. Edit a Bill
- Enter a receipt number to edit an existing bill
- Re-enter items and quantities
- Total is recalculated and saved automatically
- Only PENDING bills can be edited

### 5. Delete a Bill
- Enter a receipt number to permanently delete a bill
- Asks for confirmation before deleting

### 6. Daily Sales Report
- Shows all bills created today
- Displays total earnings for the day

### 7. Manage Products
- View all products with their prices
- Add a new product with a custom price
- Edit the price of an existing product
- Delete a product from the list

### 8. Backup Data
- Manually create a backup of all data at any time
- Backups are saved to the `backups/` folder with a timestamp
- Auto-backup also runs every day when the app starts

---

## Data Storage

All data is stored in plain text files in the same folder as the program:

| File | Description |
|------|-------------|
| `dawsons_data.txt` | All bills and bill items |
| `dawsons_products.txt` | Custom product list and prices |
| `receipts/` | Individual receipt text files |
| `backups/` | Daily automatic and manual backups |

No database or internet connection is required.

---

## Product List (Default)

| # | Product | Price (Rs) |
|---|---------|-----------|
| 1 | Shalwar Kameez Cotton | 260 |
| 2 | Shalwar Kameez Wash n Wear | 250 |
| 3 | Shalwar Kameez Boski | 550 |
| 4 | Shirt | 130 |
| 5 | Pant | 200 |
| 6 | Coat | 750 |
| 7 | Waist Coat | 700 |
| 8 | Kambal | 750 |
| 9 | Towel | 130 |
| 10 | Waist / Sando | 70 |

Products can be changed anytime from **Option 7 → Manage Products** inside the app.

---

## Sharing With Others

When sharing this software with someone else:

1. Give them the entire `DawsonsLaundrySystem` folder
2. Tell them to install Java from https://www.java.com/download
3. They just double-click `run.bat` — everything else is automatic

Their data is stored separately on their own computer.

---

## Developed By

Dawson's Laundry System — built with Java SE, no external libraries required.
