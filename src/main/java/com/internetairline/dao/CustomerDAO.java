package com.internetairline.dao;

import com.internetairline.model.Customer;
import com.internetairline.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CustomerDAO {

    public boolean emailExists(String email) {
        /*
         * conenct to database, prepare select stmt within connection,
         * execute query, if the result set (cursor) is not empty, return T
         */
        if (email == null)
            return false;
        String sql = "SELECT email FROM Customer WHERE lower(email) = lower(?)";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Customer authenticate(String email, String password) {
        /*
         * try to match email & password to existing in database,
         * using email to search for entry then check for matching password
         */
        if (email == null || password == null)
            return null;
        String sql = "SELECT cid, cname, email, address, password FROM Customer WHERE lower(email) = lower(?)";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String storedPassword = rs.getString("password");
                    if (storedPassword != null && storedPassword.trim().equals(password.trim())) {
                        return new Customer(
                                rs.getInt("cid"),
                                rs.getString("cname").trim(),
                                rs.getString("email").trim(),
                                rs.getString("address") != null ? rs.getString("address").trim() : "",
                                storedPassword.trim());
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public int createCustomer(Customer customer) {
        /*
         * create new customer with generated cid, if key cannot generate,
         * check if acount already exists and return that CID,
         * returns 1 if account cant be created and -1 when error occurs
         */
        String sql = "INSERT INTO Customer (cname, email, address, password) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getEmail().toLowerCase().trim());
            stmt.setString(3, customer.getAddress());
            stmt.setString(4, customer.getPassword());

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int cid = generatedKeys.getInt(1);
                        customer.setCid(cid);
                        return cid;
                    }
                }
                // fallback lookup by email
                Customer saved = findByEmail(customer.getEmail());
                if (saved != null) {
                    customer.setCid(saved.getCid());
                    return saved.getCid();
                }
                return 1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    public Customer getById(int cid) {
        /* Select using id as key */
        String sql = "SELECT cid, cname, email, address, password FROM Customer WHERE cid = ?";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, cid);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                            rs.getInt("cid"),
                            rs.getString("cname").trim(),
                            rs.getString("email").trim(),
                            rs.getString("address") != null ? rs.getString("address").trim() : "",
                            rs.getString("password") != null ? rs.getString("password").trim() : "");
                    // if address or password are null, return empty strings
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public Customer findByEmail(String email) {
        /* select using email as search parameter */
        if (email == null) {
            return null;
        }
        String sql = "SELECT cid, cname, email, address, password FROM Customer WHERE lower(email) = lower(?)";

        try (Connection conn = DatabaseUtil.getConnection();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email.trim());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                            rs.getInt("cid"),
                            rs.getString("cname").trim(),
                            rs.getString("email").trim(),
                            rs.getString("address") != null ? rs.getString("address").trim() : "",
                            rs.getString("password") != null ? rs.getString("password").trim() : "");
                    // if address or password are null, return empty strings
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

}
