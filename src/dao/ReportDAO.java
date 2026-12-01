package dao;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReportDAO {

    public List<String[]> monthlySalesBySeller(int month, int year) {
        String sql =
            "SELECT CONCAT(s.first_name,' ',s.last_name) AS seller_name, " +
            "       COUNT(t.transaction_ID) AS items_sold, " +
            "       SUM(t.total_amount)     AS total_sales " +
            "FROM Sale_Transaction t " +
            "JOIN Clothing_Item ci ON t.item_ID = ci.item_ID " +
            "JOIN Seller s         ON ci.seller_ID = s.seller_ID " +
            "WHERE t.payment_status = 'Paid' AND MONTH(t.sale_date) = ? AND YEAR(t.sale_date) = ? " +
            "GROUP BY s.seller_ID, seller_name " +
            "ORDER BY total_sales DESC";
        return run(sql, month, year);
    }

    public List<String[]> monthlySalesByCategory(int month, int year) {
        String sql =
            "SELECT cat.category_name, " +
            "       COUNT(t.transaction_ID) AS items_sold, " +
            "       SUM(t.total_amount)     AS total_sales " +
            "FROM Sale_Transaction t " +
            "JOIN Clothing_Item ci ON t.item_ID = ci.item_ID " +
            "JOIN Category cat     ON ci.category_ID = cat.category_ID " +
            "WHERE t.payment_status = 'Paid' AND MONTH(t.sale_date) = ? AND YEAR(t.sale_date) = ? " +
            "GROUP BY cat.category_ID, cat.category_name " +
            "ORDER BY total_sales DESC";
        return run(sql, month, year);
    }

    private List<String[]> run(String sql, int month, int year) {
        List<String[]> rows = new ArrayList<>();
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, month);
            ps.setInt(2, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new String[]{rs.getString(1), String.valueOf(rs.getInt(2)),
                            rs.getBigDecimal(3).setScale(2).toPlainString()});
                }
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return rows;
    }
}