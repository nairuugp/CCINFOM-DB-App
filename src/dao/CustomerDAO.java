package dao;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Customer;

public class CustomerDAO {

    private Customer map(ResultSet rs) throws SQLException {
        return new Customer(rs.getInt("customer_ID"), rs.getString("first_name"), rs.getString("last_name"),
                rs.getString("email_address"), rs.getString("street"), rs.getString("city"),
                rs.getString("province"), rs.getString("postal_code"),
                rs.getDate("date_registered").toLocalDate(), rs.getString("contact_number"));
    }

    public boolean insert(Customer cu) {
        String sql = "INSERT INTO Customer (first_name,last_name,email_address,contact_number,street,city,province,postal_code,date_registered) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cu.getFirstName());
            ps.setString(2, cu.getLastName());
            ps.setString(3, cu.getEmailAddress());
            ps.setString(4, cu.getContactNumber());
            ps.setString(5, cu.getStreet());
            ps.setString(6, cu.getCity());
            ps.setString(7, cu.getProvince());
            ps.setString(8, cu.getPostalCode());
            ps.setDate(9, Date.valueOf(cu.getDateRegistered()));
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) cu.setCustomerId(k.getInt(1));
            }
            return true;
        } catch (SQLException e) {
            DBConnection.report(e);
            return false;
        }
    }

    public List<Customer> getAll() {
        List<Customer> list = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM Customer ORDER BY customer_ID")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            DBConnection.report(e);
        }
        return list;
    }

    public Customer getById(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM Customer WHERE customer_ID=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) {
            DBConnection.report(e);
        }
        return null;
    }

    public boolean update(Customer cu) {
        String sql = "UPDATE Customer SET first_name=?,last_name=?,email_address=?,contact_number=?,street=?,city=?,province=?,postal_code=? WHERE customer_ID=?";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, cu.getFirstName());
            ps.setString(2, cu.getLastName());
            ps.setString(3, cu.getEmailAddress());
            ps.setString(4, cu.getContactNumber());
            ps.setString(5, cu.getStreet());
            ps.setString(6, cu.getCity());
            ps.setString(7, cu.getProvince());
            ps.setString(8, cu.getPostalCode());
            ps.setInt(9, cu.getCustomerId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DBConnection.report(e);
            return false;
        }
    }

    public boolean delete(int id) {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM Customer WHERE customer_ID=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            DBConnection.report(e);
            return false;
        }
    }
}