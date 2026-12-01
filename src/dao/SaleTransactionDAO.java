package dao;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.SaleTransaction;

public class SaleTransactionDAO {

    private SaleTransaction map(ResultSet rs) throws SQLException {
        Date pd = rs.getDate("payment_date");
        return new SaleTransaction(rs.getInt("transaction_ID"), rs.getInt("customer_ID"), rs.getInt("item_ID"),
                rs.getDate("sale_date").toLocalDate(), pd == null ? null : pd.toLocalDate(),
                rs.getBigDecimal("total_amount"), rs.getString("payment_status"), rs.getString("payment_method"));
    }

    private String itemStatusFor(String paymentStatus) {
        switch (paymentStatus) {
            case "Paid":
                return "Sold";
            case "Pending":
                return "Reserved";
            default:
                return "Available";
        }
    }

    private void setItemStatus(Connection c, int itemId, String status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE Clothing_Item SET Item_status=? WHERE item_ID=?")) {
            ps.setString(1, status);
            ps.setInt(2, itemId);
            ps.executeUpdate();
        }
    }

    public boolean insert(SaleTransaction t) {
        String sql = "INSERT INTO Sale_Transaction (customer_ID,item_ID,sale_date,payment_date,total_amount,payment_status,payment_method) VALUES (?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);                          // start a database transaction
            try {
                // the item must exist and still be Available
                try (PreparedStatement chk = c.prepareStatement("SELECT Item_status FROM Clothing_Item WHERE item_ID=? FOR UPDATE")) {
                    chk.setInt(1, t.getItemId());
                    try (ResultSet rs = chk.executeQuery()) {
                        if (!rs.next()) {
                            System.out.println("Item not found.");
                            c.rollback();
                            return false;
                        }
                        if (!rs.getString(1).equals("Available")) {
                            System.out.println("Item is not available (status: " + rs.getString(1) + ").");
                            c.rollback();
                            return false;
                        }
                    }
                }
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, t.getCustomerId());
                    ps.setInt(2, t.getItemId());
                    ps.setDate(3, Date.valueOf(t.getSaleDate()));
                    if (t.getPaymentDate() == null) ps.setNull(4, Types.DATE);
                    else ps.setDate(4, Date.valueOf(t.getPaymentDate()));
                    ps.setBigDecimal(5, t.getTotalAmount());
                    ps.setString(6, t.getPaymentStatus());
                    ps.setString(7, t.getPaymentMethod());
                    ps.executeUpdate();
                    try (ResultSet k = ps.getGeneratedKeys()) {
                        if (k.next()) t.setTransactionId(k.getInt(1));
                    }
                }
                setItemStatus(c, t.getItemId(), itemStatusFor(t.getPaymentStatus()));
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                System.out.println("Error (check that the customer and item IDs exist): " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public List<SaleTransaction> getAll() {
        List<SaleTransaction> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Sale_Transaction ORDER BY transaction_ID")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public SaleTransaction getById(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Sale_Transaction WHERE transaction_ID=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    /** Updates the editable fields (amount, payment info) and syncs the item's status. */
    public boolean update(SaleTransaction t) {
        String sql = "UPDATE Sale_Transaction SET payment_date=?,total_amount=?,payment_status=?,payment_method=? WHERE transaction_ID=?";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    if (t.getPaymentDate() == null) ps.setNull(1, Types.DATE);
                    else ps.setDate(1, Date.valueOf(t.getPaymentDate()));
                    ps.setBigDecimal(2, t.getTotalAmount());
                    ps.setString(3, t.getPaymentStatus());
                    ps.setString(4, t.getPaymentMethod());
                    ps.setInt(5, t.getTransactionId());
                    if (ps.executeUpdate() == 0) {
                        c.rollback();
                        return false;
                    }
                }
                setItemStatus(c, t.getItemId(), itemStatusFor(t.getPaymentStatus()));
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                System.out.println("Error: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    /** Deleting a transaction frees the item again. */
    public boolean delete(int id) {
        SaleTransaction t = getById(id);
        if (t == null) return false;
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM Sale_Transaction WHERE transaction_ID=?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                setItemStatus(c, t.getItemId(), "Available");
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                System.out.println("Error: " + e.getMessage());
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }
}