package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ContactDao {

    public void save(Contact c) {
        String sql = "INSERT INTO contacts(name, phone) VALUES(?, ?)";
        try (Connection conn = DBconfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            conn.setAutoCommit(false);
            try {
                ps.setString(1, c.getName());
                ps.setString(2, c.getPhone());
                int affected = ps.executeUpdate();

                if (affected == 0) {
                    throw new SQLException("Creating contact failed");
                }

                try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        c.setId(generatedKeys.getInt(1));
                    }
                }

                conn.commit();
                System.out.println("Contact saved. id is " + c.getId());
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println("Error saving contact: " + e.getMessage());
        }
    }

    public List<Contact> findAll() {
        List<Contact> list = new ArrayList<>();
        String sql = "SELECT id, name, phone FROM contacts ORDER BY id";
        try (Connection conn = DBconfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Contact c = new Contact(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("phone")
                );
                list.add(c);
            }

        } catch (SQLException e) {
            System.err.println("Error fetching contacts: " + e.getMessage());
        }
        return list;
    }


    public Contact findByName(String name) {
        String sql = "SELECT id, name, phone FROM contacts WHERE name = ? LIMIT 1";
        try (Connection conn = DBconfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Contact(
                            rs.getInt("id"),
                            rs.getString("name"),
                            rs.getString("phone")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching contact: " + e.getMessage());
        }
        return null;
    }

    public void deleteById(int id) {
        String sql = "DELETE FROM contacts WHERE id = ?";
        try (Connection conn = DBconfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            int affected = ps.executeUpdate();
            if (affected > 0) {
                System.out.println("Contact with id " + id + "was deleted");
            } else {
                System.out.println("No contact found with id" + id);
            }

        } catch (SQLException e) {
            System.err.println("Error deleting contact: " + e.getMessage());
        }
    }

    public Map<Integer, String> findIdPhoneMap() {
        Map<Integer, String> map = new HashMap<>();
        String sql = "SELECT id, phone FROM contacts ORDER BY id";

        try (Connection conn = DBconfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                map.put(rs.getInt("id"), rs.getString("phone"));
            }

        } catch (SQLException e) {
            System.err.println("Error fetching map: " + e.getMessage());
        }

        return map;
    }

}

