package com.digipallete.dao;

import com.digipallete.models.Artwork;
import com.digipallete.config.DatabaseConfig;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ArtworkDAO {

    // Insert new artwork into database
    public boolean insertArtwork(Artwork artwork) {

    	String sql = "INSERT INTO artworks (user_id, title, description, image_url, price, category) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, artwork.getUserId());
            pstmt.setString(2, artwork.getTitle());
            pstmt.setString(3, artwork.getDescription());
            pstmt.setString(4, artwork.getImageUrl());
            pstmt.setDouble(5, artwork.getPrice());
            pstmt.setString(6, artwork.getCategory());

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {

                ResultSet generatedKeys = pstmt.getGeneratedKeys();

                if (generatedKeys.next()) {
                    artwork.setId(generatedKeys.getInt(1));
                }

                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error inserting artwork: " + e.getMessage());
            e.printStackTrace();
        }

        return false;
    }


    // Get all artworks
    public List<Artwork> getAllArtworks() {

        List<Artwork> artworks = new ArrayList<>();

        String sql = "SELECT * FROM artworks ORDER BY created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                artworks.add(extractArtworkFromResultSet(rs));

            }

        } catch (SQLException e) {

            System.err.println("Error fetching artworks: " + e.getMessage());
            e.printStackTrace();

        }

        return artworks;
    }


    // Get artwork by ID
    public Artwork getArtworkById(int id) {

        String sql = "SELECT * FROM artworks WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {

                return extractArtworkFromResultSet(rs);

            }

        } catch (SQLException e) {

            System.err.println("Error fetching artwork by ID: " + e.getMessage());
            e.printStackTrace();

        }

        return null;
    }


    // Get artworks uploaded by a specific user
    public List<Artwork> getArtworksByUserId(int userId) {

        List<Artwork> list = new ArrayList<>();

        try {
        	Connection conn = DatabaseConfig.getConnection();

            String sql = "SELECT * FROM artworks WHERE user_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Artwork a = new Artwork();

                a.setId(rs.getInt("id"));
                a.setTitle(rs.getString("title"));
                a.setDescription(rs.getString("description"));
                a.setPrice(rs.getDouble("price"));
                a.setImageUrl(rs.getString("image_url"));
                a.setCategory(rs.getString("category"));

                list.add(a);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
    public boolean updateArtwork(Artwork art) {

        String sql = "UPDATE artworks SET title=?, description=?, price=?, category=? WHERE id=?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, art.getTitle());
            ps.setString(2, art.getDescription());
            ps.setDouble(3, art.getPrice());
            ps.setString(4, art.getCategory());
            ps.setInt(5, art.getId());

            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
    
    // Delete artwork
    public boolean deleteArtwork(int artworkId) {

        String sql = "DELETE FROM artworks WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, artworkId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {

            System.err.println("Error deleting artwork: " + e.getMessage());
            e.printStackTrace();

        }

        return false;
    }


    // Convert ResultSet to Artwork object
    private Artwork extractArtworkFromResultSet(ResultSet rs) throws SQLException {

        Artwork artwork = new Artwork();

        artwork.setId(rs.getInt("id"));
        artwork.setUserId(rs.getInt("user_id"));
        artwork.setTitle(rs.getString("title"));
        artwork.setDescription(rs.getString("description"));
        artwork.setImageUrl(rs.getString("image_url"));
        artwork.setPrice(rs.getDouble("price"));
        artwork.setCreatedAt(rs.getTimestamp("created_at"));
        artwork.setCategory(rs.getString("category"));

        return artwork;
    }
}