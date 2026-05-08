package com.digipallete.servlets;

import com.digipallete.dao.ArtworkDAO;
import com.digipallete.models.Artwork;
import com.google.gson.Gson;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;

import java.io.IOException;

@WebServlet("/GetArtworkByIdServlet")
public class GetArtworkByIdServlet extends HttpServlet {
	@Override
	protected void doOptions(HttpServletRequest request, HttpServletResponse response)
	        throws IOException {

	    response.setHeader("Access-Control-Allow-Origin", "*");
	    response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
	    response.setHeader("Access-Control-Allow-Headers", "Content-Type");

	    response.setStatus(HttpServletResponse.SC_OK);
	}

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
    	
    	response.setHeader("Access-Control-Allow-Origin", "*");
    	response.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
    	response.setHeader("Access-Control-Allow-Headers", "Content-Type");
    	

        int id = Integer.parseInt(request.getParameter("id"));

        ArtworkDAO dao = new ArtworkDAO();
        Artwork art = dao.getArtworkById(id);

        response.setContentType("application/json");

        Gson gson = new Gson();
        response.getWriter().print(gson.toJson(art));
        String idParam = request.getParameter("id");

        if (idParam == null || idParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID missing");
            return;
        }
    }
}