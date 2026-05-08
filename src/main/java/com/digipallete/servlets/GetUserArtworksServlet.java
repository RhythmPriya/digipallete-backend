package com.digipallete.servlets;

import com.digipallete.dao.ArtworkDAO;
import com.digipallete.models.Artwork;
import com.google.gson.Gson;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/get-user-artworks")
public class GetUserArtworksServlet extends HttpServlet {

    private ArtworkDAO dao = new ArtworkDAO();
    private Gson gson = new Gson();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("application/json");
        response.setHeader("Access-Control-Allow-Origin", "http://127.0.0.1:5500");
        response.setHeader("Access-Control-Allow-Credentials", "true");

        PrintWriter out = response.getWriter();

        try {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null) {
                out.print("{\"success\":false,\"message\":\"User not logged in\"}");
                return;
            }

            int userId = (Integer) session.getAttribute("userId");

            List<Artwork> artworks = dao.getArtworksByUserId(userId);

            String json = gson.toJson(artworks);

            out.print("{\"success\":true,\"data\":" + json + "}");

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\":false,\"message\":\"Server error\"}");
        }
    }
}