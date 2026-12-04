package com.productmanagement.repository;

import com.productmanagement.database.DatabaseConnection;
import com.productmanagement.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductRepository {
    public ProductRepository() throws SQLException {
        String sql = "CREATE TABLE IF NOT EXISTS products ("
                + "id INTEGER PRIMARY KEY, name TEXT NOT NULL, price REAL NOT NULL)";
        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement()) {
            s.execute(sql);
        }
    }

    public void saveAll(List<Product> products) throws SQLException {
        String sql = "INSERT OR REPLACE INTO products (id, name, price) VALUES (?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (Product p : products) {
                    ps.setInt(1, p.getId());
                    ps.setString(2, p.getName());
                    ps.setDouble(3, p.getPrice());
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
    public List<Product> findAll() throws SQLException {
        List<Product> list = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT id, name, price FROM products ORDER BY id")) {
            while (rs.next()) {
                list.add(new Product(rs.getInt("id"), rs.getString("name"), rs.getDouble("price")));
            }
        }
        return list;
    }
    public int countProducts() throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM products")) {
            return rs.getInt(1);
        }
    }
}
