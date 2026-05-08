package com.digipallete.servlets;

import com.digipallete.dao.ArtworkDAO;
import com.digipallete.models.Artwork;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;

import java.io.IOException;

@WebServlet("/UpdateArtworkServlet")
public class UpdateArtworkServlet extends HttpServlet {
	@Override
	protected void doOptions(HttpServletRequest request, HttpServletResponse response)
	        throws IOException {

	    response.setHeader("Access-Control-Allow-Origin", "*");
	    response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
	    response.setHeader("Access-Control-Allow-Headers", "Content-Type");

	    response.setStatus(HttpServletResponse.SC_OK);
	}

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
    	response.setHeader("Access-Control-Allow-Origin", "*");
    	response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
    	response.setHeader("Access-Control-Allow-Headers", "Content-Type");

        try {
            // Get data from frontend
            int id = Integer.parseInt(request.getParameter("id"));
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            double price = Double.parseDouble(request.getParameter("price"));
            String category = request.getParameter("category");

            // Create Artwork object
            Artwork art = new Artwork();
            art.setId(id);
            art.setTitle(title);
            art.setDescription(description);
            art.setPrice(price);
            art.setCategory(category);

            // Call DAO
            ArtworkDAO dao = new ArtworkDAO();
            boolean success = dao.updateArtwork(art);

            // Send response
            response.setContentType("application/json");
            response.getWriter().write("{\"status\":\"" + (success ? "success" : "fail") + "\"}");
            System.out.println("UPDATE HIT");
            System.out.println("ID: " + id);
            System.out.println("TITLE: " + title);
            System.out.println("CATEGORY: " + category);
           
        } catch (Exception e) {
            e.printStackTrace();

            response.setContentType("application/json");
            response.getWriter().write("{\"status\":\"error\"}");
        }
        
    }
}