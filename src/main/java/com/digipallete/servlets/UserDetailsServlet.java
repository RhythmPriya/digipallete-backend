package com.digipallete.servlets;

import com.digipallete.dao.UserDAO;
import com.digipallete.models.User;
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
 * Servlet for fetching user details
 * Endpoint: GET /user/details
 * Requires: JWT Authorization header
 */
@WebServlet("/user/details")
public class UserDetailsServlet extends HttpServlet {
    private UserDAO userDAO;
    
    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        setCorsHeaders(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();
        
        try {
            String authHeader = request.getHeader("Authorization");
            
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                jsonResponse.addProperty("error", "Authorization required");
                out.print(jsonResponse.toString());
                return;
            }
            
            String token = authHeader.substring(7);
            
            if (!JWTUtil.validateToken(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                jsonResponse.addProperty("error", "Invalid or expired token");
                out.print(jsonResponse.toString());
                return;
            }
            
            int userId = JWTUtil.getUserIdFromToken(token);
            User user = userDAO.findById(userId);
            
            if (user != null) {
                jsonResponse.addProperty("userId", user.getId());
                jsonResponse.addProperty("name", user.getFullName());
                jsonResponse.addProperty("fullName", user.getFullName());
                jsonResponse.addProperty("email", user.getEmail());
                
                if (user.getWalletAddress() != null) {
                    jsonResponse.addProperty("walletAddress", user.getWalletAddress());
                }
                
                response.setStatus(HttpServletResponse.SC_OK);
                out.print(jsonResponse.toString());
            } else {
                response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                jsonResponse.addProperty("error", "User not found");
                out.print(jsonResponse.toString());
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            jsonResponse.addProperty("error", "Server error occurred");
            out.print(jsonResponse.toString());
        } finally {
            out.flush();
        }
    }
    
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCorsHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }
    
    private void setCorsHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
    }
}