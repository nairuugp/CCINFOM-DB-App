package dao;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Seller;

public class SellerDAO {

    private Seller map(ResultSet rs) throws SQLException {
        return new Seller(rs.getInt("seller_ID"), rs.getString("first_name"), rs.getString("last_name"),
                rs.getString("email_address"), rs.getString("street"), rs.getString("city"),
                rs.getString("province"), rs.getString("postal_code"), rs.getString("contact_number"));
    }

    public boolean insert(Seller s) {
        String sql = "INSERT INTO Seller (first_name,last_name,email_address,contact_number,date_registered,street,city,province,postal_code) VALUES (?,?,?,?,CURDATE(),?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmailAddress());
            ps.setString(4, s.getContactNumber());
            ps.setString(5, s.getStreet());
            ps.setString(6, s.getCity());
            ps.setString(7, s.getProvince());
            ps.setString(8, s.getPostalCode());
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) s.setSellerId(k.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            DBConnection.report(e);
            return false;
        }
    }

    public List<Seller> getAll() {
        List<Seller> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Seller ORDER BY seller_ID")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            DBConnection.report(e);
        }
        return list;
    }

    public Seller getById(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Seller WHERE seller_ID=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            DBConnection.report(e);
        }
        return null;
    }

    public boolean update(Seller s) {
        String sql = "UPDATE Seller SET first_name=?,last_name=?,email_address=?,contact_number=?,street=?,city=?,province=?,postal_code=? WHERE seller_ID=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmailAddress());
            ps.setString(4, s.getContactNumber());
            ps.setString(5, s.getStreet());
            ps.setString(6, s.getCity());
            ps.setString(7, s.getProvince());
            ps.setString(8, s.getPostalCode());
            ps.setInt(9, s.getSellerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DBConnection.report(e);
            return false;
        }
    }

    public boolean delete(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Seller WHERE seller_ID=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DBConnection.report(e);
            return false;
        }
    }
}