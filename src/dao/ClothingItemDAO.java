package dao;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.ClothingItem;

public class ClothingItemDAO {

    private ClothingItem map(ResultSet rs) throws SQLException {
        return new ClothingItem(rs.getInt("item_ID"), rs.getInt("seller_ID"), rs.getInt("category_ID"),
                rs.getString("item_name"), rs.getString("item_description"), rs.getString("size"),
                rs.getString("condition"), rs.getBigDecimal("price"), rs.getString("Item_status"),
                rs.getDate("date_listed").toLocalDate());
    }

    public boolean insert(ClothingItem it) {
        String sql = "INSERT INTO Clothing_Item (seller_ID,category_ID,item_name,item_description,size,`condition`,price,Item_status,date_listed) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, it.getSellerId());
            ps.setInt(2, it.getCategoryId());
            ps.setString(3, it.getItemName());
            ps.setString(4, it.getItemDescription());
            ps.setString(5, it.getSize());
            ps.setString(6, it.getCondition());
            ps.setBigDecimal(7, it.getPrice());
            ps.setString(8, it.getItemStatus());
            ps.setDate(9, Date.valueOf(it.getDateListed()));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) it.setItemId(k.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Error (check that the seller and category IDs exist): " + e.getMessage());
            return false;
        }
    }

    public List<ClothingItem> getAll() {
        List<ClothingItem> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Clothing_Item ORDER BY item_ID")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    /** Only items that can still be bought. */
    public List<ClothingItem> getAvailable() {
        List<ClothingItem> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Clothing_Item WHERE Item_status='Available' ORDER BY item_ID")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public ClothingItem getById(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Clothing_Item WHERE item_ID=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    public boolean update(ClothingItem it) {
        String sql = "UPDATE Clothing_Item SET seller_ID=?,category_ID=?,item_name=?,item_description=?,size=?,`condition`=?,price=?,Item_status=? WHERE item_ID=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, it.getSellerId());
            ps.setInt(2, it.getCategoryId());
            ps.setString(3, it.getItemName());
            ps.setString(4, it.getItemDescription());
            ps.setString(5, it.getSize());
            ps.setString(6, it.getCondition());
            ps.setBigDecimal(7, it.getPrice());
            ps.setString(8, it.getItemStatus());
            ps.setInt(9, it.getItemId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Clothing_Item WHERE item_ID=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Cannot delete (the item may have a transaction): " + e.getMessage());
            return false;
        }
    }
}
