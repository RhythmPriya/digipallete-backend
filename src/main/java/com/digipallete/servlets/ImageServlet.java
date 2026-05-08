package com.digipallete.servlets;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;

import java.io.*;
import java.nio.file.Files;

@WebServlet("/uploads/*")
public class ImageServlet extends HttpServlet {

	private static final String UPLOAD_DIR = "/Users/rhythmpriya31/digipallete_uploads/"; 
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String path = request.getPathInfo(); 
        // gives: /316a4b7e-....jpeg

        String filename = path.substring(1);

        File file = new File(UPLOAD_DIR, filename);

        if (!file.exists()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        response.setContentType(getServletContext().getMimeType(file.getName()));
        Files.copy(file.toPath(), response.getOutputStream());
    }
    @Override
    public void init() {
        System.out.println("ImageServlet loaded!");
    }
}
