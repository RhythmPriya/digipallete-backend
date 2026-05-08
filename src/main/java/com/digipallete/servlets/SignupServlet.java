package com.digipallete.servlets;

import com.digipallete.dao.UserDAO;
import com.digipallete.models.User;
import com.digipallete.utils.JWTUtil;
import com.digipallete.utils.PasswordUtil;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.regex.Pattern;

@WebServlet("/digi-signup")
public class SignupServlet extends HttpServlet {

    private UserDAO userDAO;
    private Gson gson;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@(.+)$");

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
        gson = new Gson();
    }

    // Handle CORS preflight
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
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();

        try {
            // Read incoming form data
            String fullName = request.getParameter("fullName");
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            // Validation
            if (fullName == null || fullName.trim().isEmpty()) {
                respondError(response, out, "Full name is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            if (email == null || email.trim().isEmpty()) {
                respondError(response, out, "Email is required", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
                respondError(response, out, "Invalid email format", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            if (password == null || password.length() < 8) {
                respondError(response, out, "Password must be at least 8 characters", HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            // Check for existing email
            if (userDAO.emailExists(email.trim())) {
                respondError(response, out, "Email already registered", HttpServletResponse.SC_CONFLICT);
                return;
            }

            // Hash password
            String hashedPassword = PasswordUtil.hashPassword(password);

            // Create user
            User user = new User(fullName.trim(), email.trim(), hashedPassword);

            boolean created = userDAO.createUser(user);
            if (!created) {
                respondError(response, out, "Signup failed. Please try again.", HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }

            // Fetch full user record (to get user ID)
            User createdUser = userDAO.findByEmail(email.trim());

            if (createdUser == null) {
                respondError(response, out, "User could not be retrieved after creation", HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                return;
            }

            // Generate JWT Token
            String token = JWTUtil.generateToken(createdUser.getId(), createdUser.getEmail());

            // Prepare user object to send
            JsonObject userObject = new JsonObject();
            userObject.addProperty("id", createdUser.getId());
            userObject.addProperty("fullName", createdUser.getFullName());
            userObject.addProperty("email", createdUser.getEmail());
            userObject.addProperty("walletAddress", createdUser.getWalletAddress());

            // Final success response
            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("token", token);
            jsonResponse.add("user", userObject);

            response.setStatus(HttpServletResponse.SC_CREATED);
            out.print(gson.toJson(jsonResponse));

        } catch (Exception e) {
            e.printStackTrace();
            respondError(response, out, "An error occurred during signup: " + e.getMessage(),
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        } finally {
            out.flush();
        }
    }

    // Error response helper
    private void respondError(HttpServletResponse response, PrintWriter out, String message, int statusCode) {
        JsonObject error = new JsonObject();
        error.addProperty("success", false);
        error.addProperty("error", message);
        response.setStatus(statusCode);
        out.print(error.toString());
    }

    // CORS headers
    private void setCORSHeaders(HttpServletResponse response) {
        response.setHeader("Access-Control-Allow-Origin", "http://127.0.0.1:5500");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Max-Age", "3600");
    }
}



