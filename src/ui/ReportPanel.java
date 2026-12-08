package ui;

import dao.ReportDAO;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

/** The two monthly reports. Only 'Paid' transactions are counted. */
public class ReportPanel extends JPanel implements Refreshable {

    private final ReportDAO dao = new ReportDAO();
    private boolean generated = false;

    private final JComboBox<String> reportType = new JComboBox<>(new String[]{
        "Monthly Sales by Seller", "Monthly Sales by Category"});
    private final JComboBox<String> month = new JComboBox<>(new String[]{
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"});
    private final JSpinner year = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1));

    private final DefaultTableModel model = new DefaultTableModel(new String[]{"Seller", "Items Sold", "Total Sales"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = Theme.createTable(model);
    private final JLabel summary = new JLabel("Choose a report, month and year, then click Generate.");

    public ReportPanel() {
        setLayout(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        setBackground(Theme.BACKGROUND);

        year.setEditor(new JSpinner.NumberEditor(year, "#"));
        month.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        JButton generate = Theme.button("Generate", Theme.PRIMARY);
        generate.addActionListener(e -> generate());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.setOpaque(false);
        controls.add(new JLabel("Report:"));
        controls.add(reportType);
        controls.add(new JLabel("Month:"));
        controls.add(month);
        controls.add(new JLabel("Year:"));
        controls.add(year);
        controls.add(generate);

        summary.setFont(Theme.FONT_BOLD);
        JLabel note = new JLabel("Only transactions with payment status 'Paid' are counted.");

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(summary, BorderLayout.WEST);
        bottom.add(note, BorderLayout.EAST);

        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        if (generated) {
            generate();   // re-run so the table never shows old numbers
        }
    }

    private void generate() {
        generated = true;
        int m = month.getSelectedIndex() + 1;
        int y = (Integer) year.getValue();
        boolean bySeller = reportType.getSelectedIndex() == 0;

        List<String[]> rows;
        if (bySeller) {
            rows = dao.monthlySalesBySeller(m, y);
        } else {
            rows = dao.monthlySalesByCategory(m, y);
        }

        model.setRowCount(0);
        model.setColumnIdentifiers(new String[]{bySeller ? "Seller" : "Category", "Items Sold", "Total Sales"});

        int totalItems = 0;
        BigDecimal totalSales = BigDecimal.ZERO;
        for (String[] r : rows) {
            model.addRow(r);
            totalItems += Integer.parseInt(r[1]);
            totalSales = totalSales.add(new BigDecimal(r[2]));
        }

        String when = month.getSelectedItem() + " " + y;
        if (rows.isEmpty()) {
            summary.setText("No paid sales for " + when + ".");
        } else {
            summary.setText(when + "   |   Items sold: " + totalItems + "   |   Total sales: " + totalSales.toPlainString());
        }
    }
}
