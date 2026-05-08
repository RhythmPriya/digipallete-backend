package com.digipallete.servlets;

import com.digipallete.dao.ArtworkDAO;
import com.google.gson.Gson;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet("/user-artworks")
public class UserArtworksServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");

        Map<String, Object> result = new HashMap<>();

        try {
            HttpSession session = request.getSession(false);

            if (session == null || session.getAttribute("userId") == null) {

                result.put("success", false);
                result.put("message", "Not logged in");

                response.getWriter().print(new Gson().toJson(result));
                return;
            }

            int userId = (Integer) session.getAttribute("userId");

            ArtworkDAO dao = new ArtworkDAO();

            result.put("success", true);
            result.put("data", dao.getArtworksByUserId(userId));

        } catch (Exception e) {

            result.put("success", false);
            result.put("message", "Server error");
        }

        response.getWriter().print(new Gson().toJson(result));
    }
}