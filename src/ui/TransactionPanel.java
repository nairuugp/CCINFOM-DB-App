package ui;

import dao.ClothingItemDAO;
import dao.CustomerDAO;
import dao.SaleTransactionDAO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.ClothingItem;
import model.Customer;
import model.SaleTransaction;

public class TransactionPanel extends CrudPanel {

    private final SaleTransactionDAO dao = new SaleTransactionDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();
    private final ClothingItemDAO itemDAO = new ClothingItemDAO();

    private final JComboBox<Choice> customer = new JComboBox<>();
    private final JComboBox<Choice> item = new JComboBox<>();
    private final JTextField total = new JTextField(14);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"Pending", "Paid", "Unpaid"});
    private final JComboBox<String> method = new JComboBox<>(new String[]{"Cash", "GCash", "Credit Card", "Bank Transfer"});

    public TransactionPanel() {
        super(SaleTransaction.headers());
        method.setEditable(true);
        item.addActionListener(e -> fillPriceFromItem());
        addField("Customer", customer);
        addField("Item (available only)", item);
        addField("Total amount", total);
        addField("Payment status", status);
        addField("Payment method", method);
        refresh();
    }

    @Override
    public void refresh() {
        customer.removeAllItems();
        for (Customer c : customerDAO.getAll()) {
            customer.addItem(new Choice(c.getCustomerId(), c.getCustomerId() + " - " + c.getFirstName() + " " + c.getLastName()));
        }
        item.removeAllItems();
        for (ClothingItem it : itemDAO.getAvailable()) {
            item.addItem(new Choice(it.getItemId(), it.getItemId() + " - " + it.getItemName() + " (" + it.getPrice() + ")", it.getPrice()));
        }
        List<String[]> rows = new ArrayList<>();
        for (SaleTransaction t : dao.getAll()) {
            rows.add(t.toRow());
        }
        setRows(rows);
    }

    /** When adding a sale, suggest the item's price as the total. */
    private void fillPriceFromItem() {
        if (table.getSelectedRow() >= 0) {
            return;
        }
        Choice c = (Choice) item.getSelectedItem();
        if (c != null && c.getData() instanceof BigDecimal) {
            total.setText(((BigDecimal) c.getData()).toPlainString());
        }
    }

    @Override
    protected void onRowSelected(int row) {
        select(customer, Integer.parseInt(cell(row, 1)), "Customer #" + cell(row, 1));
        select(item, Integer.parseInt(cell(row, 2)), "Item #" + cell(row, 2));
        customer.setEnabled(false);
        item.setEnabled(false);
        total.setText(cell(row, 5));
        status.setSelectedItem(cell(row, 6));
        method.setSelectedItem(cell(row, 7));
    }

    private BigDecimal readTotal() {
        if (!filled(total)) {
            return null;
        }
        try {
            BigDecimal v = new BigDecimal(total.getText().trim());
            if (v.signum() < 0) {
                error("Total cannot be negative.");
                return null;
            }
            return v;
        } catch (NumberFormatException e) {
            error("Total must be a number, like 250.00");
            return null;
        }
    }

    @Override
    protected void onAdd() {
        Choice cu = (Choice) customer.getSelectedItem();
        Choice it = (Choice) item.getSelectedItem();
        if (cu == null || it == null) {
            error("You need a customer and an available item to record a sale.");
            return;
        }
        BigDecimal amount = readTotal();
        String payMethod = String.valueOf(method.getSelectedItem()).trim();
        if (amount == null) {
            return;
        }
        if (payMethod.isEmpty()) {
            error("Please enter a payment method.");
            return;
        }
        SaleTransaction t = new SaleTransaction();
        t.setCustomerId(cu.getId());
        t.setItemId(it.getId());
        t.setSaleDate(LocalDate.now());
        t.setTotalAmount(amount);
        t.setPaymentStatus(String.valueOf(status.getSelectedItem()));
        t.setPaymentMethod(payMethod);
        t.setPaymentDate(t.getPaymentStatus().equals("Paid") ? LocalDate.now() : null);
        if (dao.insert(t)) {
            info("Sale recorded (Transaction " + t.getTransactionId() + ").");
            refresh();
        } else {
            failed("Could not record the sale.");
        }
    }

    @Override
    protected void onUpdate() {
        SaleTransaction t = dao.getById(selectedId());
        BigDecimal amount = readTotal();
        if (t == null || amount == null) {
            return;
        }
        t.setTotalAmount(amount);
        t.setPaymentStatus(String.valueOf(status.getSelectedItem()));
        t.setPaymentMethod(String.valueOf(method.getSelectedItem()).trim());
        if (t.getPaymentStatus().equals("Paid")) {
            if (t.getPaymentDate() == null) {
                t.setPaymentDate(LocalDate.now());
            }
        } else {
            t.setPaymentDate(null);
        }
        if (dao.update(t)) {
            refresh();
        } else {
            failed("Could not update the transaction.");
        }
    }

    @Override
    protected void onDelete() {
        if (dao.delete(selectedId())) {
            info("Transaction deleted. The item is Available again.");
            refresh();
        } else {
            failed("Could not delete the transaction.");
        }
    }

    @Override
    protected void clearForm() {
        customer.setEnabled(true);
        item.setEnabled(true);
        if (customer.getItemCount() > 0) {
            customer.setSelectedIndex(0);
        }
        if (item.getItemCount() > 0) {
            item.setSelectedIndex(0);
        }
        total.setText("");
        fillPriceFromItem();
        status.setSelectedItem("Pending");
        method.setSelectedIndex(0);
    }
}
