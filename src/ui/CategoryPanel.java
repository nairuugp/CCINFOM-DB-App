package ui;

import dao.CategoryDAO;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTextField;
import model.Category;

public class CategoryPanel extends CrudPanel {

    private final CategoryDAO dao = new CategoryDAO();
    private final JTextField name = new JTextField(20);
    private final JTextField description = new JTextField(30);

    public CategoryPanel() {
        super(Category.headers());
        addField("Category name", name);
        addField("Description", description);
        refresh();
    }

    @Override
    public void refresh() {
        List<String[]> rows = new ArrayList<>();
        for (Category c : dao.getAll()) {
            rows.add(c.toRow());
        }
        setRows(rows);
    }

    @Override
    protected void onRowSelected(int row) {
        name.setText(cell(row, 1));
        description.setText(cell(row, 2));
    }

    private Category readForm() {
        Category c = new Category();
        c.setCategoryName(name.getText().trim());
        c.setCategoryDescription(description.getText().trim());
        return c;
    }

    @Override
    protected void onAdd() {
        if (!filled(name)) {
            return;
        }
        Category c = readForm();
        if (dao.insert(c)) {
            info("Category added (ID " + c.getCategoryId() + ").");
            refresh();
        } else {
            failed("Could not add the category.");
        }
    }

    @Override
    protected void onUpdate() {
        if (!filled(name)) {
            return;
        }
        Category c = readForm();
        c.setCategoryId(selectedId());
        if (dao.update(c)) {
            refresh();
        } else {
            failed("Could not update the category.");
        }
    }

    @Override
    protected void onDelete() {
        if (dao.delete(selectedId())) {
            refresh();
        } else {
            failed("Could not delete the category.");
        }
    }

    @Override
    protected void clearForm() {
        name.setText("");
        description.setText("");
    }
}
