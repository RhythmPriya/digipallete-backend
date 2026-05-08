package com.digipallete.servlets;

import com.digipallete.dao.UserDAO;
import com.digipallete.utils.JWTUtil;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet for linking MetaMask wallet addresses to user accounts
 * Endpoint: /wallet/link
 * Method: POST
 * Requires: JWT Authorization header
 */
@WebServlet("/wallet/link")
public class WalletLinkServlet extends HttpServlet {
    private UserDAO userDAO;
    
    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }
    
    /**
     * Handles POST requests to link a wallet address to the authenticated user's account
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Set CORS headers
        setCorsHeaders(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();
        
        try {
            // Get Authorization header
            String authHeader = request.getHeader("Authorization");
            
            // Validate Authorization header
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                jsonResponse.addProperty("error", "Authorization required");
                jsonResponse.addProperty("message", "Please provide a valid JWT token in Authorization header");
                out.print(jsonResponse.toString());
                return;
            }
            
            // Extract token
            String token = authHeader.substring(7); // Remove "Bearer " prefix
            
            // Validate token
            if (!JWTUtil.validateToken(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                jsonResponse.addProperty("error", "Invalid or expired token");
                jsonResponse.addProperty("message", "Please login again");
                out.print(jsonResponse.toString());
                return;
            }
            
            // Get user ID from token
            int userId = JWTUtil.getUserIdFromToken(token);
            
            // Get wallet address from request
            String walletAddress = request.getParameter("walletAddress");
            
            // Validate wallet address parameter
            if (walletAddress == null || walletAddress.trim().isEmpty()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                jsonResponse.addProperty("error", "Wallet address is required");
                jsonResponse.addProperty("message", "Please provide a valid wallet address");
                out.print(jsonResponse.toString());
                return;
            }
            
            // Trim and convert to lowercase for consistency
            walletAddress = walletAddress.trim().toLowerCase();
            
            // Validate Ethereum address format (basic validation)
            if (!isValidEthereumAddress(walletAddress)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                jsonResponse.addProperty("error", "Invalid wallet address format");
                jsonResponse.addProperty("message", "Ethereum address must start with 0x and be 42 characters long");
                out.print(jsonResponse.toString());
                return;
            }
            
            // Check if wallet address is already linked to another account
            if (userDAO.isWalletAddressLinked(walletAddress, userId)) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                jsonResponse.addProperty("error", "Wallet address already linked");
                jsonResponse.addProperty("message", "This wallet address is already associated with another account");
                out.print(jsonResponse.toString());
                return;
            }
            
            // Update wallet address in database
            boolean updated = userDAO.updateWalletAddress(userId, walletAddress);
            
            if (updated) {
                // Success response
                jsonResponse.addProperty("success", true);
                jsonResponse.addProperty("message", "Wallet linked successfully");
                jsonResponse.addProperty("walletAddress", walletAddress);
                jsonResponse.addProperty("userId", userId);
                
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(jsonResponse.toString());
                
                // Log successful wallet link
                System.out.println("Wallet linked successfully - User ID: " + userId + ", Wallet: " + walletAddress);
            } else {
                // Database update failed
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                jsonResponse.addProperty("error", "Failed to link wallet");
                jsonResponse.addProperty("message", "An error occurred while updating the database");
                out.print(jsonResponse.toString());
            }
            
        } catch (Exception e) {
            // Log the exception
            e.printStackTrace();
            
            // Return error response
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            jsonResponse.addProperty("error", "Server error occurred");
            jsonResponse.addProperty("message", "An unexpected error occurred. Please try again later.");
            out.print(jsonResponse.toString());
        } finally {
            out.flush();
        }
    }
    
    /**
     * Handles OPTIONS requests for CORS preflight
     */
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
    
    /**
     * Validates Ethereum wallet address format
     * @param address The wallet address to validate
     * @return true if valid, false otherwise
     */
    private boolean isValidEthereumAddress(String address) {
        // Check if address is null or empty
        if (address == null || address.isEmpty()) {
            return false;
        }
        
        // Check if address starts with 0x and has correct length (42 characters)
        if (!address.startsWith("0x") || address.length() != 42) {
            return false;
        }
        
        // Check if remaining characters are valid hexadecimal
        String hexPart = address.substring(2);
        return hexPart.matches("^[a-fA-F0-9]{40}$");
    }
    
    /**
     * Sets CORS headers for cross-origin requests
     */
    private void setCorsHeaders(HttpServletResponse response) {
        // Allow requests from any origin (change to specific domain in production)
        response.setHeader("Access-Control-Allow-Origin", "*");
        
        // Allow specific HTTP methods
        response.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        
        // Allow specific headers
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        
        // Allow credentials (cookies, authorization headers)
        response.setHeader("Access-Control-Allow-Credentials", "true");
        
        // Cache preflight response for 1 hour
        response.setHeader("Access-Control-Max-Age", "3600");
    }
}