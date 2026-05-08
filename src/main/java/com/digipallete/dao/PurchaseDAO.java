package com.digipallete.dao;

import com.digipallete.models.Purchase;
import com.digipallete.config.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseDAO {

    // Insert new purchase
    public boolean insertPurchase(Purchase purchase) {

        String sql = "INSERT INTO purchases (artwork_id, buyer_id, seller_id, purchase_price, payment_method, transaction_id, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, purchase.getArtworkId());
            pstmt.setInt(2, purchase.getBuyerId());
            pstmt.setInt(3, purchase.getSellerId());
            pstmt.setDouble(4, purchase.getPurchasePrice());
            pstmt.setString(5, purchase.getPaymentMethod());
            pstmt.setString(6, purchase.getTransactionId());
            pstmt.setString(7, purchase.getStatus());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {

                ResultSet generatedKeys = pstmt.getGeneratedKeys();

                if (generatedKeys.next()) {
                    purchase.setId(generatedKeys.getInt(1));
                }

                return true;
            }

        } catch (SQLException e) {

            System.err.println("Error inserting purchase: " + e.getMessage());
            e.printStackTrace();

        }

        return false;
    }


    // Get purchases by buyer
    public List<Purchase> getPurchasesByBuyer(int buyerId) {

        List<Purchase> purchases = new ArrayList<>();

        String sql = "SELECT * FROM purchases WHERE buyer_id = ? ORDER BY purchase_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, buyerId);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {

                purchases.add(extractPurchaseFromResultSet(rs));

            }

        } catch (SQLException e) {

            System.err.println("Error fetching buyer purchases: " + e.getMessage());
            e.printStackTrace();

        }

        return purchases;
    }


    // Get sales by seller
    public List<Purchase> getSalesBySeller(int sellerId) {

        List<Purchase> sales = new ArrayList<>();

        String sql = "SELECT * FROM purchases WHERE seller_id = ? ORDER BY purchase_date DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, sellerId);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {

                sales.add(extractPurchaseFromResultSet(rs));

            }

        } catch (SQLException e) {

            System.err.println("Error fetching seller sales: " + e.getMessage());
            e.printStackTrace();

        }

        return sales;
    }


    // Update purchase status
    public boolean updatePurchaseStatus(int purchaseId, String status) {

        String sql = "UPDATE purchases SET status = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, purchaseId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {

            System.err.println("Error updating purchase status: " + e.getMessage());
            e.printStackTrace();

        }

        return false;
    }


    // Convert ResultSet → Purchase Object
    private Purchase extractPurchaseFromResultSet(ResultSet rs) throws SQLException {

        Purchase purchase = new Purchase();

        purchase.setId(rs.getInt("id"));
        purchase.setArtworkId(rs.getInt("artwork_id"));
        purchase.setBuyerId(rs.getInt("buyer_id"));
        purchase.setSellerId(rs.getInt("seller_id"));
        purchase.setPurchasePrice(rs.getDouble("purchase_price"));
        purchase.setPaymentMethod(rs.getString("payment_method"));
        purchase.setTransactionId(rs.getString("transaction_id"));
        purchase.setStatus(rs.getString("status"));
        purchase.setPurchaseDate(rs.getTimestamp("purchase_date"));

        return purchase;
    }
}