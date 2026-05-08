package com.digipallete.servlets;

import com.digipallete.dao.ArtworkDAO;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

import java.io.IOException;

@WebServlet("/DeleteArtworkServlet")
public class DeleteArtworkServlet extends HttpServlet {

    // CORS (IMPORTANT for your frontend)
    private void setCORS(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    // Handle preflight request
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCORS(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        setCORS(response);
        response.setContentType("application/json");

        try {
            // Get ID from request
            int id = Integer.parseInt(request.getParameter("id"));

            // Call DAO
            ArtworkDAO dao = new ArtworkDAO();
            boolean success = dao.deleteArtwork(id);

            // Response
            response.getWriter().write(
                "{\"status\":\"" + (success ? "success" : "fail") + "\"}"
            );

            System.out.println("DELETE REQUEST FOR ID: " + id);

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("{\"status\":\"error\"}");
        }
    }
}