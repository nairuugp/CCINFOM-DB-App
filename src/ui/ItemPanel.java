package ui;

import dao.CategoryDAO;
import dao.ClothingItemDAO;
import dao.SellerDAO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.Category;
import model.ClothingItem;
import model.Seller;

public class ItemPanel extends CrudPanel {

    private final ClothingItemDAO dao = new ClothingItemDAO();
    private final SellerDAO sellerDAO = new SellerDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    private final JComboBox<Choice> seller = new JComboBox<>();
    private final JComboBox<Choice> category = new JComboBox<>();
    private final JTextField name = new JTextField(14);
    private final JTextField description = new JTextField(14);
    private final JTextField size = new JTextField(14);
    private final JComboBox<String> condition = new JComboBox<>(new String[]{"Like New", "Good", "Fair", "Worn"});
    private final JTextField price = new JTextField(14);
    private final JComboBox<String> status = new JComboBox<>(new String[]{"Available", "Reserved", "Sold"});

    public ItemPanel() {
        super(ClothingItem.headers());
        condition.setEditable(true);
        addField("Seller", seller);
        addField("Category", category);
        addField("Item name", name);
        addField("Description", description);
        addField("Size", size);
        addField("Condition", condition);
        addField("Price", price);
        addField("Status", status);
        refresh();
    }

    @Override
    public void refresh() {
        seller.removeAllItems();
        for (Seller s : sellerDAO.getAll()) {
            seller.addItem(new Choice(s.getSellerId(), s.getSellerId() + " - " + s.getFirstName() + " " + s.getLastName()));
        }
        category.removeAllItems();
        for (Category c : categoryDAO.getAll()) {
            category.addItem(new Choice(c.getCategoryId(), c.getCategoryId() + " - " + c.getCategoryName()));
        }
        List<String[]> rows = new ArrayList<>();
        for (ClothingItem it : dao.getAll()) {
            rows.add(it.toRow());
        }
        setRows(rows);
    }

    @Override
    protected void onRowSelected(int row) {
        ClothingItem it = dao.getById(selectedId());
        if (it == null) {
            return;
        }
        select(seller, it.getSellerId(), "Seller #" + it.getSellerId());
        select(category, it.getCategoryId(), "Category #" + it.getCategoryId());
        name.setText(it.getItemName());
        description.setText(it.getItemDescription() == null ? "" : it.getItemDescription());
        size.setText(it.getSize());
        condition.setSelectedItem(it.getCondition());
        price.setText(it.getPrice().toPlainString());
        status.setSelectedItem(it.getItemStatus());
    }

    /** Reads the form into an item, or returns null (after showing a message) if something is wrong. */
    private ClothingItem readForm() {
        if (!filled(name, size, price)) {
            return null;
        }
        Choice s = (Choice) seller.getSelectedItem();
        Choice c = (Choice) category.getSelectedItem();
        if (s == null || c == null) {
            error("Please add a seller and a category first.");
            return null;
        }
        BigDecimal p;
        try {
            p = new BigDecimal(price.getText().trim());
        } catch (NumberFormatException e) {
            error("Price must be a number, like 250.00");
            return null;
        }
        if (p.signum() < 0) {
            error("Price cannot be negative.");
            return null;
        }
        ClothingItem it = new ClothingItem();
        it.setSellerId(s.getId());
        it.setCategoryId(c.getId());
        it.setItemName(name.getText().trim());
        it.setItemDescription(description.getText().trim());
        it.setSize(size.getText().trim());
        it.setCondition(String.valueOf(condition.getSelectedItem()).trim());
        it.setPrice(p);
        it.setItemStatus(String.valueOf(status.getSelectedItem()));
        it.setDateListed(LocalDate.now());
        return it;
    }

    @Override
    protected void onAdd() {
        ClothingItem it = readForm();
        if (it == null) {
            return;
        }
        if (dao.insert(it)) {
            info("Item added (ID " + it.getItemId() + ").");
            refresh();
        } else {
            failed("Could not add the item.");
        }
    }

    @Override
    protected void onUpdate() {
        ClothingItem it = readForm();
        if (it == null) {
            return;
        }
        it.setItemId(selectedId());
        if (dao.update(it)) {
            refresh();
        } else {
            failed("Could not update the item.");
        }
    }

    @Override
    protected void onDelete() {
        if (dao.delete(selectedId())) {
            refresh();
        } else {
            failed("Could not delete the item.");
        }
    }

    @Override
    protected void clearForm() {
        if (seller.getItemCount() > 0) {
            seller.setSelectedIndex(0);
        }
        if (category.getItemCount() > 0) {
            category.setSelectedIndex(0);
        }
        name.setText("");
        description.setText("");
        size.setText("");
        condition.setSelectedIndex(0);
        price.setText("");
        status.setSelectedItem("Available");
    }
}
