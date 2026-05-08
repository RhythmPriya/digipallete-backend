package com.digipallete.servlets;

import com.digipallete.utils.JWTUtil;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet for fetching recommended artworks
 * Endpoint: GET /artworks/recommended
 * Requires: JWT Authorization header
 */
@WebServlet("/artworks/recommended")
public class RecommendedArtworksServlet extends HttpServlet {
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        setCorsHeaders(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        PrintWriter out = response.getWriter();
        
        try {
            String authHeader = request.getHeader("Authorization");
            
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                JsonObject errorResponse = new JsonObject();
                errorResponse.addProperty("error", "Authorization required");
                out.print(errorResponse.toString());
                return;
            }
            
            String token = authHeader.substring(7);
            
            if (!JWTUtil.validateToken(token)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                JsonObject errorResponse = new JsonObject();
                errorResponse.addProperty("error", "Invalid or expired token");
                out.print(errorResponse.toString());
                return;
            }
            
            // Get recommended artworks
            // In a real application, this would fetch from database
            // with personalized recommendations based on user preferences
            JsonArray artworks = getRecommendedArtworks();
            
            response.setStatus(HttpServletResponse.SC_OK);
            out.print(artworks.toString());
            
        } catch (Exception e) {
            e.printStackTrace();
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            JsonObject errorResponse = new JsonObject();
            errorResponse.addProperty("error", "Server error occurred");
            out.print(errorResponse.toString());
        } finally {
            out.flush();
        }
    }
    
    /**
     * Returns recommended artworks
     * TODO: Replace with actual database query and recommendation algorithm
     */
    private JsonArray getRecommendedArtworks() {
        JsonArray artworks = new JsonArray();
        
        // Artwork 1
        JsonObject artwork1 = new JsonObject();
        artwork1.addProperty("id", 1);
        artwork1.addProperty("title", "Cosmic Dreams");
        artwork1.addProperty("artist", "Digital Artist");
        artwork1.addProperty("price", "0.5");
        artwork1.addProperty("imageUrl", "https://images.unsplash.com/photo-1541961017774-22349e4a1262?w=400");
        artworks.add(artwork1);
        
        // Artwork 2
        JsonObject artwork2 = new JsonObject();
        artwork2.addProperty("id", 2);
        artwork2.addProperty("title", "Neon City");
        artwork2.addProperty("artist", "Cyber Creator");
        artwork2.addProperty("price", "0.8");
        artwork2.addProperty("imageUrl", "https://images.unsplash.com/photo-1618005198919-d3d4b5a92ead?w=400");
        artworks.add(artwork2);
        
        // Artwork 3
        JsonObject artwork3 = new JsonObject();
        artwork3.addProperty("id", 3);
        artwork3.addProperty("title", "Abstract Vision");
        artwork3.addProperty("artist", "Modern Artist");
        artwork3.addProperty("price", "1.2");
        artwork3.addProperty("imageUrl", "https://images.unsplash.com/photo-1549887534-1541e9326642?w=400");
        artworks.add(artwork3);
        
        // Artwork 4
        JsonObject artwork4 = new JsonObject();
        artwork4.addProperty("id", 4);
        artwork4.addProperty("title", "Digital Harmony");
        artwork4.addProperty("artist", "Tech Artist");
        artwork4.addProperty("price", "0.6");
        artwork4.addProperty("imageUrl", "https://images.unsplash.com/photo-1506477331477-33d5d8b3dc85?w=400");
        artworks.add(artwork4);
        
        // Artwork 5
        JsonObject artwork5 = new JsonObject();
        artwork5.addProperty("id", 5);
        artwork5.addProperty("title", "Future Landscape");
        artwork5.addProperty("artist", "Vision Artist");
        artwork5.addProperty("price", "1.5");
        artwork5.addProperty("imageUrl", "https://images.unsplash.com/photo-1557672172-298e090bd0f1?w=400");
        artworks.add(artwork5);
        
        // Artwork 6
        JsonObject artwork6 = new JsonObject();
        artwork6.addProperty("id", 6);
        artwork6.addProperty("title", "Ethereal Beauty");
        artwork6.addProperty("artist", "Dream Creator");
        artwork6.addProperty("price", "0.9");
        artwork6.addProperty("imageUrl", "https://images.unsplash.com/photo-1579783902614-a3fb3927b6a5?w=400");
        artworks.add(artwork6);
        
        return artworks;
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