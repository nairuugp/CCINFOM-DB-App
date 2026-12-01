package ui;

import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/** The main window: a header and one tab per part of the system. */
public class MainFrame extends JFrame {

    public MainFrame() {
        super("Online Thrift Shop");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("Online Thrift Shop");
        title.setFont(Theme.TITLE);
        title.setForeground(java.awt.Color.WHITE);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        header.add(title, BorderLayout.WEST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.FONT_BOLD);
        tabs.addTab("Sellers", new SellerPanel());
        tabs.addTab("Categories", new CategoryPanel());
        tabs.addTab("Clothing Items", new ItemPanel());
        tabs.addTab("Customers", new CustomerPanel());
        tabs.addTab("Transactions", new TransactionPanel());
        tabs.addTab("Reports", new ReportPanel());

        // reload a tab whenever it is opened, so dropdowns always show fresh data
        tabs.addChangeListener(e -> {
            Component selected = tabs.getSelectedComponent();
            if (selected instanceof Refreshable) {
                ((Refreshable) selected).refresh();
            }
        });

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(1100, 720);
        setLocationRelativeTo(null);
    }

    /** Opens the window. */
    public static void start() {
        Theme.apply();
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
