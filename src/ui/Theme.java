package ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/** Colors, fonts and small helpers so every screen looks the same. */
public class Theme {

    public static final Color PRIMARY = new Color(0x2F6F5E);
    public static final Color BACKGROUND = new Color(0xF5F7F6);
    public static final Color ROW_ALT = new Color(0xEEF4F1);
    public static final Color DANGER = new Color(0xB3402F);
    public static final Color NEUTRAL = new Color(0x6B7773);

    public static final Font FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font TITLE = new Font("SansSerif", Font.BOLD, 20);

    /** Call once before creating any window. Uses the built-in "Nimbus" look. */
    public static void apply() {
        try {
            UIManager.put("nimbusBase", PRIMARY);
            UIManager.put("nimbusSelectionBackground", PRIMARY);
            UIManager.put("control", BACKGROUND);
            UIManager.put("defaultFont", FONT);
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // if Nimbus is not available, Java's default look is used
        }
    }

    public static JButton button(String text, Color background) {
        JButton b = new JButton(text);
        b.setBackground(background);
        b.setForeground(Color.WHITE);
        b.setFont(FONT_BOLD);
        b.setFocusPainted(false);
        return b;
    }

    /** A read-only table with striped rows and single-row selection. */
    public static JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (c instanceof JComponent) {
                    ((JComponent) c).setOpaque(true);
                }
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        };
        table.setRowHeight(26);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(PRIMARY);
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }
}
