package com.digipallete.dao;

import com.digipallete.config.DatabaseConfig;
import com.digipallete.models.User;
import com.digipallete.utils.PasswordUtil;

import java.sql.*;

public class UserDAO {

    public boolean createUser(User user) {
        String sql = "INSERT INTO users (full_name, email, password) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, PasswordUtil.hashPassword(user.getPassword()));

            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) user.setId(rs.getInt(1));
                return true;
            }
            return false;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    public User findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, email);

            rs = pstmt.executeQuery();

            if (rs.next()) return extractUser(rs);
            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;

        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    public User findById(int userId) {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);

            rs = pstmt.executeQuery();

            if (rs.next()) return extractUser(rs);
            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;

        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    public boolean emailExists(String email) {
        return findByEmail(email) != null;
    }

    public boolean updateWalletAddress(int userId, String walletAddress) {
        String sql = "UPDATE users SET wallet_address = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, walletAddress);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    public boolean isWalletAddressLinked(String walletAddress, int currentUserId) {
        String sql = "SELECT COUNT(*) FROM users WHERE wallet_address = ? AND id != ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, walletAddress);
            pstmt.setInt(2, currentUserId);

            rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;

            return false;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    public User findByWalletAddress(String walletAddress) {
        String sql = "SELECT * FROM users WHERE wallet_address = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, walletAddress);

            rs = pstmt.executeQuery();
            if (rs.next()) return extractUser(rs);

            return null;

        } catch (SQLException e) {
            e.printStackTrace();
            return null;

        } finally {
            closeResources(conn, pstmt, rs);
        }
    }

    public User authenticate(String email, String password) {
        User user = findByEmail(email);
        if (user != null && PasswordUtil.verifyPassword(password, user.getPassword())) {
            return user;
        }
        return null;
    }

    public boolean updateUser(User user) {
        String sql = "UPDATE users SET full_name = ?, email = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, user.getFullName());
            pstmt.setString(2, user.getEmail());
            pstmt.setInt(3, user.getId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    // ----------------- UPDATE PASSWORD -----------------
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, PasswordUtil.hashPassword(newPassword));
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    // ----------------- DELETE USER -----------------
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;

        try {
            conn = DatabaseConfig.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;

        } finally {
            closeResources(conn, pstmt, null);
        }
    }

    // ========================================================================
    //           🚀 NEW SESSION METHODS (TOKEN + EXPIRY SUPPORT)
    // ========================================================================

    /** Save login session */
    public boolean saveSession(int userId, String token, Timestamp expiresAt) {
        String sql = "INSERT INTO sessions (user_id, token, expires_at) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, token);
            pstmt.setTimestamp(3, expiresAt);

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /** Find session by token */
    public ResultSet findSessionByToken(String token) {
        String sql = "SELECT * FROM sessions WHERE token = ?";
        try {
            Connection conn = DatabaseConfig.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, token);
            return pstmt.executeQuery();  // caller must close
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    /** Delete session when user logs out or token expires */
    public boolean deleteSession(String token) {
        String sql = "DELETE FROM sessions WHERE token = ?";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, token);
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ----------------- Extract User from ResultSet -----------------
    private User extractUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPassword(rs.getString("password"));
        user.setWalletAddress(rs.getString("wallet_address"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }

    // ----------------- CLOSE RESOURCES -----------------
    private void closeResources(Connection conn, PreparedStatement pstmt, ResultSet rs) {
        try { if (rs != null) rs.close(); } catch (Exception ignored) {}
        try { if (pstmt != null) pstmt.close(); } catch (Exception ignored) {}
        try { if (conn != null) DatabaseConfig.closeConnection(conn); } catch (Exception ignored) {}
    }
}
