package ui;

import dao.*;
import database.DBConnection;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.*;

public class ConsoleMenu {

    private static final Scanner sc = new Scanner(System.in);
    private static final SellerDAO sellerDAO = new SellerDAO();
    private static final CustomerDAO customerDAO = new CustomerDAO();
    private static final CategoryDAO categoryDAO = new CategoryDAO();
    private static final ClothingItemDAO itemDAO = new ClothingItemDAO();
    private static final SaleTransactionDAO saleDAO = new SaleTransactionDAO();
    private static final ReportDAO reportDAO = new ReportDAO();

    public static void start() {
        if (!DBConnection.testConnection()) {
            System.out.println("Check DBConnection.java (user/password), that MySQL is running, and that the connector JAR is on the classpath.");
            return;
        }
        boolean running = true;
        while (running) {
            System.out.println("\n===== ONLINE THRIFT SHOP =====");
            System.out.println("1. Sellers");
            System.out.println("2. Categories");
            System.out.println("3. Clothing Items");
            System.out.println("4. Customers");
            System.out.println("5. Sale Transactions");
            System.out.println("6. Reports");
            System.out.println("0. Exit");
            switch (readInt("Choose: ")) {
                case 1:
                    sellerMenu();
                    break;
                case 2:
                    categoryMenu();
                    break;
                case 3:
                    itemMenu();
                    break;
                case 4:
                    customerMenu();
                    break;
                case 5:
                    saleMenu();
                    break;
                case 6:
                    reportMenu();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye!");
    }

    // ---------- reusable menu skeleton ----------
    /** Prints the standard CRUD sub-menu and returns the choice. */
    private static int crudChoice(String title) {
        System.out.println("\n--- " + title + " ---");
        System.out.println("1. Add   2. View all   3. Find by ID   4. Update   5. Delete   0. Back");
        return readInt("Choose: ");
    }

    // ---------- SELLERS ----------
    private static void sellerMenu() {
        while (true) {
            int ch = crudChoice("SELLERS");
            if (ch == 0) return;
            if (ch == 1) {
                Seller s = new Seller();
                s.setFirstName(readText("First name: "));
                s.setLastName(readText("Last name: "));
                s.setEmailAddress(readText("Email: "));
                s.setStreet(readText("Street: "));
                s.setCity(readText("City: "));
                s.setProvince(readText("Province: "));
                s.setPostalCode(readText("Postal code: "));
                if (sellerDAO.insert(s)) System.out.println("Seller added with ID " + s.getSellerId());
            } else if (ch == 2) {
                List<String[]> rows = new ArrayList<>();
                for (Seller s : sellerDAO.getAll()) rows.add(s.toRow());
                printTable(Seller.headers(), rows);
            } else if (ch == 3) {
                Seller s = sellerDAO.getById(readInt("Seller ID: "));
                if (s == null) System.out.println("Not found.");
                else printTable(Seller.headers(), List.<String[]>of(s.toRow()));
            } else if (ch == 4) {
                Seller s = sellerDAO.getById(readInt("Seller ID to update: "));
                if (s == null) {
                    System.out.println("Not found.");
                    continue;
                }
                System.out.println("(press Enter to keep the current value)");
                s.setFirstName(readOptional("First name", s.getFirstName()));
                s.setLastName(readOptional("Last name", s.getLastName()));
                s.setEmailAddress(readOptional("Email", s.getEmailAddress()));
                s.setStreet(readOptional("Street", s.getStreet()));
                s.setCity(readOptional("City", s.getCity()));
                s.setProvince(readOptional("Province", s.getProvince()));
                s.setPostalCode(readOptional("Postal code", s.getPostalCode()));
                System.out.println(sellerDAO.update(s) ? "Updated." : "Update failed.");
            } else if (ch == 5) {
                System.out.println(sellerDAO.delete(readInt("Seller ID to delete: ")) ? "Deleted." : "Nothing deleted.");
            } else System.out.println("Invalid choice.");
        }
    }

    // ---------- CATEGORIES ----------
    private static void categoryMenu() {
        while (true) {
            int ch = crudChoice("CATEGORIES");
            if (ch == 0) return;
            if (ch == 1) {
                Category c = new Category();
                c.setCategoryName(readText("Category name: "));
                c.setCategoryDescription(readText("Description: "));
                if (categoryDAO.insert(c)) System.out.println("Category added with ID " + c.getCategoryId());
            } else if (ch == 2) {
                List<String[]> rows = new ArrayList<>();
                for (Category c : categoryDAO.getAll()) rows.add(c.toRow());
                printTable(Category.headers(), rows);
            } else if (ch == 3) {
                Category c = categoryDAO.getById(readInt("Category ID: "));
                if (c == null) System.out.println("Not found.");
                else printTable(Category.headers(), List.<String[]>of(c.toRow()));
            } else if (ch == 4) {
                Category c = categoryDAO.getById(readInt("Category ID to update: "));
                if (c == null) {
                    System.out.println("Not found.");
                    continue;
                }
                System.out.println("(press Enter to keep the current value)");
                c.setCategoryName(readOptional("Name", c.getCategoryName()));
                c.setCategoryDescription(readOptional("Description", c.getCategoryDescription()));
                System.out.println(categoryDAO.update(c) ? "Updated." : "Update failed.");
            } else if (ch == 5) {
                System.out.println(categoryDAO.delete(readInt("Category ID to delete: ")) ? "Deleted." : "Nothing deleted.");
            } else System.out.println("Invalid choice.");
        }
    }

    // ---------- CLOTHING ITEMS ----------
    private static void itemMenu() {
        while (true) {
            int ch = crudChoice("CLOTHING ITEMS");
            if (ch == 0) return;
            if (ch == 1) {
                ClothingItem it = new ClothingItem();
                it.setSellerId(readInt("Seller ID: "));
                it.setCategoryId(readInt("Category ID: "));
                it.setItemName(readText("Item name: "));
                it.setItemDescription(readText("Description: "));
                it.setSize(readText("Size: "));
                it.setCondition(readText("Condition (e.g. Like New, Good, Fair): "));
                it.setPrice(readMoney("Price: "));
                it.setItemStatus("Available");
                it.setDateListed(LocalDate.now());
                if (itemDAO.insert(it)) System.out.println("Item added with ID " + it.getItemId());
            } else if (ch == 2) {
                List<String[]> rows = new ArrayList<>();
                for (ClothingItem it : itemDAO.getAll()) rows.add(it.toRow());
                printTable(ClothingItem.headers(), rows);
            } else if (ch == 3) {
                ClothingItem it = itemDAO.getById(readInt("Item ID: "));
                if (it == null) System.out.println("Not found.");
                else {
                    printTable(ClothingItem.headers(), List.<String[]>of(it.toRow()));
                    System.out.println("Description: " + it.getItemDescription());
                }
            } else if (ch == 4) {
                ClothingItem it = itemDAO.getById(readInt("Item ID to update: "));
                if (it == null) {
                    System.out.println("Not found.");
                    continue;
                }
                System.out.println("(press Enter to keep the current value)");
                it.setItemName(readOptional("Name", it.getItemName()));
                it.setItemDescription(readOptional("Description", it.getItemDescription()));
                it.setSize(readOptional("Size", it.getSize()));
                it.setCondition(readOptional("Condition", it.getCondition()));
                String price = readOptional("Price", it.getPrice().toPlainString());
                try {
                    it.setPrice(new BigDecimal(price));
                } catch (NumberFormatException e) {
                    System.out.println("Bad price, kept old one.");
                }
                String status = readOptional("Status (Available/Reserved/Sold)", it.getItemStatus());
                if (status.equals("Available") || status.equals("Reserved") || status.equals("Sold")) it.setItemStatus(status);
                else System.out.println("Bad status, kept old one.");
                System.out.println(itemDAO.update(it) ? "Updated." : "Update failed.");
            } else if (ch == 5) {
                System.out.println(itemDAO.delete(readInt("Item ID to delete: ")) ? "Deleted." : "Nothing deleted.");
            } else System.out.println("Invalid choice.");
        }
    }

    // ---------- CUSTOMERS ----------
    private static void customerMenu() {
        while (true) {
            int ch = crudChoice("CUSTOMERS");
            if (ch == 0) return;
            if (ch == 1) {
                Customer c = new Customer();
                c.setFirstName(readText("First name: "));
                c.setLastName(readText("Last name: "));
                c.setEmailAddress(readText("Email: "));
                c.setStreet(readText("Street: "));
                c.setCity(readText("City: "));
                c.setProvince(readText("Province: "));
                c.setPostalCode(readText("Postal code: "));
                c.setDateRegistered(LocalDate.now());
                if (customerDAO.insert(c)) System.out.println("Customer added with ID " + c.getCustomerId());
            } else if (ch == 2) {
                List<String[]> rows = new ArrayList<>();
                for (Customer c : customerDAO.getAll()) rows.add(c.toRow());
                printTable(Customer.headers(), rows);
            } else if (ch == 3) {
                Customer c = customerDAO.getById(readInt("Customer ID: "));
                if (c == null) System.out.println("Not found.");
                else printTable(Customer.headers(), List.<String[]>of(c.toRow()));
            } else if (ch == 4) {
                Customer c = customerDAO.getById(readInt("Customer ID to update: "));
                if (c == null) {
                    System.out.println("Not found.");
                    continue;
                }
                System.out.println("(press Enter to keep the current value)");
                c.setFirstName(readOptional("First name", c.getFirstName()));
                c.setLastName(readOptional("Last name", c.getLastName()));
                c.setEmailAddress(readOptional("Email", c.getEmailAddress()));
                c.setStreet(readOptional("Street", c.getStreet()));
                c.setCity(readOptional("City", c.getCity()));
                c.setProvince(readOptional("Province", c.getProvince()));
                c.setPostalCode(readOptional("Postal code", c.getPostalCode()));
                System.out.println(customerDAO.update(c) ? "Updated." : "Update failed.");
            } else if (ch == 5) {
                System.out.println(customerDAO.delete(readInt("Customer ID to delete: ")) ? "Deleted." : "Nothing deleted.");
            } else System.out.println("Invalid choice.");
        }
    }

    // ---------- SALE TRANSACTIONS ----------
    private static void saleMenu() {
        while (true) {
            int ch = crudChoice("SALE TRANSACTIONS");
            if (ch == 0) return;
            if (ch == 1) {
                System.out.println("Items you can sell right now:");
                List<String[]> rows = new ArrayList<>();
                for (ClothingItem it : itemDAO.getAvailable()) rows.add(it.toRow());
                printTable(ClothingItem.headers(), rows);
                SaleTransaction t = new SaleTransaction();
                t.setCustomerId(readInt("Customer ID: "));
                int itemId = readInt("Item ID: ");
                ClothingItem it = itemDAO.getById(itemId);
                if (it == null) {
                    System.out.println("Item not found.");
                    continue;
                }
                t.setItemId(itemId);
                t.setSaleDate(LocalDate.now());
                System.out.println("Item price is " + it.getPrice());
                t.setTotalAmount(readMoney("Total amount: "));
                t.setPaymentStatus(readStatus("Payment status (Pending/Paid/Unpaid): "));
                t.setPaymentMethod(readText("Payment method (e.g. Cash, GCash, Card): "));
                t.setPaymentDate(t.getPaymentStatus().equals("Paid") ? LocalDate.now() : null);
                if (saleDAO.insert(t)) System.out.println("Transaction recorded with ID " + t.getTransactionId());
            } else if (ch == 2) {
                List<String[]> rows = new ArrayList<>();
                for (SaleTransaction t : saleDAO.getAll()) rows.add(t.toRow());
                printTable(SaleTransaction.headers(), rows);
            } else if (ch == 3) {
                SaleTransaction t = saleDAO.getById(readInt("Transaction ID: "));
                if (t == null) System.out.println("Not found.");
                else printTable(SaleTransaction.headers(), List.<String[]>of(t.toRow()));
            } else if (ch == 4) {
                SaleTransaction t = saleDAO.getById(readInt("Transaction ID to update: "));
                if (t == null) {
                    System.out.println("Not found.");
                    continue;
                }
                System.out.println("(press Enter to keep the current value)");
                String amt = readOptional("Total amount", t.getTotalAmount().toPlainString());
                try {
                    t.setTotalAmount(new BigDecimal(amt));
                } catch (NumberFormatException e) {
                    System.out.println("Bad amount, kept old one.");
                }
                String status = readOptional("Payment status (Pending/Paid/Unpaid)", t.getPaymentStatus());
                if (status.equals("Pending") || status.equals("Paid") || status.equals("Unpaid")) t.setPaymentStatus(status);
                else System.out.println("Bad status, kept old one.");
                t.setPaymentMethod(readOptional("Payment method", t.getPaymentMethod()));
                if (t.getPaymentStatus().equals("Paid")) {
                    if (t.getPaymentDate() == null) t.setPaymentDate(LocalDate.now());
                } else t.setPaymentDate(null);
                System.out.println(saleDAO.update(t) ? "Updated." : "Update failed.");
            } else if (ch == 5) {
                System.out.println(saleDAO.delete(readInt("Transaction ID to delete: ")) ? "Deleted (item is Available again)." : "Nothing deleted.");
            } else System.out.println("Invalid choice.");
        }
    }

    // ---------- REPORTS ----------
    private static void reportMenu() {
        while (true) {
            System.out.println("\n--- REPORTS (Paid transactions only) ---");
            System.out.println("1. Monthly Sales by Seller");
            System.out.println("2. Monthly Sales by Category");
            System.out.println("0. Back");
            int ch = readInt("Choose: ");
            if (ch == 0) return;
            if (ch != 1 && ch != 2) {
                System.out.println("Invalid choice.");
                continue;
            }
            int month = readInt("Month (1-12): ");
            int year = readInt("Year (e.g. 2026): ");
            if (month < 1 || month > 12) {
                System.out.println("Month must be 1-12.");
                continue;
            }
            System.out.println("\nReport for " + month + "/" + year);
            if (ch == 1)
                printTable(new String[]{"Seller", "Items Sold", "Total Sales"}, reportDAO.monthlySalesBySeller(month, year));
            else
                printTable(new String[]{"Category", "Items Sold", "Total Sales"}, reportDAO.monthlySalesByCategory(month, year));
        }
    }

    // ---------- INPUT HELPERS ----------
    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("This field cannot be empty.");
        }
    }

    /** Shows the current value; pressing Enter keeps it. */
    private static String readOptional(String label, String current) {
        System.out.print(label + " [" + (current == null ? "" : current) + "]: ");
        String s = sc.nextLine().trim();
        return s.isEmpty() ? current : s;
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            }
            catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    private static BigDecimal readMoney(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                BigDecimal v = new BigDecimal(sc.nextLine().trim());
                if (v.signum() >= 0) return v;
                System.out.println("Cannot be negative.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number like 250.00");
            }
        }
    }

    private static String readStatus(String prompt) {
        while (true) {
            String s = readText(prompt);
            for (String ok : new String[]{"Pending", "Paid", "Unpaid"})
                if (ok.equalsIgnoreCase(s)) return ok;
            System.out.println("Choose Pending, Paid or Unpaid.");
        }
    }

    // ---------- TABLE PRINTER ----------
    private static void printTable(String[] headers, List<String[]> rows) {
        if (rows.isEmpty()) {
            System.out.println("(no records)");
            return;
        }
        int[] w = new int[headers.length];
        for (int i = 0; i < headers.length; i++) w[i] = headers[i].length();
        for (String[] r : rows)
            for (int i = 0; i < r.length; i++) w[i] = Math.max(w[i], r[i] == null ? 0 : Math.min(r[i].length(), 30));
        StringBuilder line = new StringBuilder("+");
        for (int x : w) line.append("-".repeat(x + 2)).append("+");
        System.out.println(line);
        printRow(headers, w);
        System.out.println(line);
        for (String[] r : rows) printRow(r, w);
        System.out.println(line);
        System.out.println(rows.size() + " row(s)");
    }

    private static void printRow(String[] cells, int[] w) {
        StringBuilder sb = new StringBuilder("|");
        for (int i = 0; i < w.length; i++) {
            String v = cells[i] == null ? "" : cells[i];
            if (v.length() > 30) v = v.substring(0, 27) + "...";
            sb.append(' ').append(String.format("%-" + w[i] + "s", v)).append(" |");
        }
        System.out.println(sb);
    }
}
