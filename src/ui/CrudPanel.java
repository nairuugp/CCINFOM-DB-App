package ui;

import database.DBConnection;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;


public abstract class CrudPanel extends JPanel implements Refreshable {

    protected final DefaultTableModel model;
    protected final JTable table;
    protected final JButton addButton = Theme.button("Add", Theme.PRIMARY);
    protected final JButton updateButton = Theme.button("Update", Theme.PRIMARY);
    protected final JButton deleteButton = Theme.button("Delete", Theme.DANGER);
    protected final JButton clearButton = Theme.button("Clear", Theme.NEUTRAL);

    private final JPanel form = new JPanel(new GridBagLayout());
    private int fieldCount = 0;

    public CrudPanel(String[] headers) {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        setBackground(Theme.BACKGROUND);

        model = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = Theme.createTable(model);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            int row = table.getSelectedRow();
            if (row >= 0) {
                onRowSelected(row);
            }
            updateButtonStates();
        });

        addButton.addActionListener(e -> onAdd());
        updateButton.addActionListener(e -> onUpdate());
        deleteButton.addActionListener(e -> {
            if (confirm("Delete the selected record?")) {
                onDelete();
            }
        });
        clearButton.addActionListener(e -> resetForm());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        buttons.setOpaque(false);
        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        form.setOpaque(false);
        JPanel south = new JPanel(new BorderLayout(0, 8));
        south.setOpaque(false);
        south.setBorder(BorderFactory.createTitledBorder("Details"));
        south.add(form, BorderLayout.CENTER);
        south.add(buttons, BorderLayout.SOUTH);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        updateButtonStates();
    }

    // ----- what each tab must provide -----

    /** Reload the table (and any dropdowns) from the database. */
    @Override
    public abstract void refresh();

    /** A table row was clicked: copy it into the form. */
    protected abstract void onRowSelected(int row);

    protected abstract void onAdd();

    protected abstract void onUpdate();

    protected abstract void onDelete();

    protected abstract void clearForm();

    // ----- helpers for the tabs -----

    /** Adds a label + input to the form (two fields per row). */
    protected void addField(String label, JComponent field) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 8, 4, 8);
        g.anchor = GridBagConstraints.WEST;
        g.gridy = fieldCount / 2;
        g.gridx = (fieldCount % 2) * 2;
        form.add(new JLabel(label), g);
        g.gridx = g.gridx + 1;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, g);
        fieldCount++;
    }

    protected void setRows(List<String[]> rows) {
        model.setRowCount(0);
        for (String[] r : rows) {
            model.addRow(r);
        }
        table.clearSelection();
        clearForm();
        updateButtonStates();
    }

    protected String cell(int row, int column) {
        return String.valueOf(model.getValueAt(row, column));
    }

    /** The ID (first column) of the selected row, or -1 if none. */
    protected int selectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return -1;
        }
        return Integer.parseInt(cell(row, 0));
    }

    protected void resetForm() {
        table.clearSelection();
        clearForm();
        updateButtonStates();
    }

    private void updateButtonStates() {
        boolean selected = table.getSelectedRow() >= 0;
        addButton.setEnabled(!selected);
        updateButton.setEnabled(selected);
        deleteButton.setEnabled(selected);
    }

    protected boolean filled(JTextField... fields) {
        for (JTextField f : fields) {
            if (f.getText().trim().isEmpty()) {
                error("Please fill in all required fields.");
                f.requestFocus();
                return false;
            }
        }
        return true;
    }

    protected static void select(JComboBox<Choice> box, int id, String fallbackLabel) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).getId() == id) {
                box.setSelectedIndex(i);
                return;
            }
        }
        Choice extra = new Choice(id, fallbackLabel);
        box.addItem(extra);
        box.setSelectedItem(extra);
    }

    protected void info(String message) {
        JOptionPane.showMessageDialog(this, message, "Thrift Shop", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void error(String message) {
        JOptionPane.showMessageDialog(this, message, "Thrift Shop", JOptionPane.ERROR_MESSAGE);
    }

    protected boolean confirm(String message) {
        int answer = JOptionPane.showConfirmDialog(this, message, "Please confirm", JOptionPane.YES_NO_OPTION);
        return answer == JOptionPane.YES_OPTION;
    }

    /** Shows the last database error in plain words. */
    protected void failed(String action) {
        error(action + "\n" + friendly(DBConnection.lastError));
        DBConnection.lastError = "";
    }

    private String friendly(String message) {
        if (message == null || message.isEmpty()) {
            return "Unknown error.";
        }
        if (message.contains("Duplicate entry")) {
            return "A record with that value already exists (for example a duplicate email or name).";
        }
        if (message.contains("foreign key")) {
            return "This record is linked to other records, or refers to an ID that does not exist.";
        }
        return message;
    }
}
