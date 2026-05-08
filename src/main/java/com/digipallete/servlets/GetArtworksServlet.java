package com.digipallete.servlets;

import com.digipallete.dao.ArtworkDAO;
import com.digipallete.models.Artwork;
import com.google.gson.Gson;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;

import java.io.IOException;
import java.util.List;

@WebServlet("/GetArtworksServlet")
public class GetArtworksServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        ArtworkDAO dao = new ArtworkDAO();
        List<Artwork> list = dao.getAllArtworks();

        Gson gson = new Gson();
        String json = gson.toJson(list);

        response.getWriter().print(json);
    }
}