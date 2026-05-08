package com.digipallete.servlets;

import com.digipallete.dao.ArtworkDAO;
import com.digipallete.models.Artwork;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.UUID;

@WebServlet("/UploadArtworkServlet")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024,
        maxFileSize = 10 * 1024 * 1024,
        maxRequestSize = 15 * 1024 * 1024
)
public class UploadArtworkServlet extends HttpServlet {

    private static final String UPLOAD_DIRECTORY = "uploads";

    // CORS
    private void setCORSHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "http://127.0.0.1:5500");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "POST, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type");
    }

    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCORSHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setCORSHeaders(response);

        System.out.println("UPLOAD HIT SUCCESSFULLY");

        response.setContentType("application/json");
        PrintWriter out = response.getWriter();

        try {

            // ---------------- FILE PART ----------------
            Part filePart = request.getPart("image");

            if (filePart == null || filePart.getSize() == 0) {
                out.print("{\"success\":false,\"message\":\"No file uploaded\"}");
                return;
            }

            String originalFileName = filePart.getSubmittedFileName();
            String ext = originalFileName.substring(originalFileName.lastIndexOf("."));

            String newFileName = UUID.randomUUID().toString() + ext;

            // ---------------- SAVE PATH ----------------
            String uploadPath = System.getProperty("user.home")
                    + File.separator + "digipallete_uploads";

            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) uploadDir.mkdirs();

            String filePath = uploadPath + File.separator + newFileName;

            filePart.write(filePath);

            System.out.println("File saved at: " + filePath);

            String imageUrl = UPLOAD_DIRECTORY + "/" + newFileName;

            // ---------------- FORM DATA ----------------
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String priceStr = request.getParameter("price");
            String category = request.getParameter("category");
            if (category == null || category.isEmpty()) {
                category = "Uncategorized";
            }

            if (title == null || description == null || priceStr == null) {
                out.print("{\"success\":false,\"message\":\"Missing form data\"}");
                return;
            }

            double price;
            try {
                price = Double.parseDouble(priceStr);
            } catch (Exception e) {
                out.print("{\"success\":false,\"message\":\"Invalid price\"}");
                return;
            }

            // ---------------- USER SESSION ----------------
            HttpSession session = request.getSession(false);
            int userId = 1;

            if (session != null && session.getAttribute("userId") != null) {
                userId = (Integer) session.getAttribute("userId");
            }

            // ---------------- SAVE TO DB ----------------
            Artwork artwork = new Artwork();
            artwork.setTitle(title);
            artwork.setDescription(description);
            artwork.setPrice(price);
            artwork.setImageUrl(imageUrl);
            artwork.setUserId(userId);
            artwork.setCategory(category);

            ArtworkDAO dao = new ArtworkDAO();
            boolean success = dao.insertArtwork(artwork);

            if (success) {
                out.print("{\"success\":true,\"message\":\"Artwork uploaded successfully\"}");
            } else {
                out.print("{\"success\":false,\"message\":\"Database error\"}");
            }

        } catch (Exception e) {
            e.printStackTrace();
            out.print("{\"success\":false,\"message\":\"Server error\"}");
        }
    }
}