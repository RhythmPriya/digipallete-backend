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
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Timestamp;

@WebServlet("/digi-login")
public class LoginServlet extends HttpServlet {

    private UserDAO userDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
        gson = new Gson();
    }

    // ✅ Handle preflight (CORS)
    @Override
    protected void doOptions(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCORSHeaders(response);
        response.setStatus(HttpServletResponse.SC_OK);
    }

    // ✅ Handle GET requests (so visiting URL directly doesn't show 405)
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        setCORSHeaders(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        JsonObject info = new JsonObject();
        info.addProperty("status", "active");
        info.addProperty("message", "Login endpoint ready. Please use POST method to log in.");

        PrintWriter out = response.getWriter();
        out.print(gson.toJson(info));
        out.flush();
    }

    // ✅ Handle POST (actual login logic)
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        setCORSHeaders(response);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();
        JsonObject jsonResponse = new JsonObject();

        try {
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            // 🔹 Validate input
            if (email == null || email.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("error", "Email and password are required");
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(gson.toJson(jsonResponse));
                return;
            }

            // 🔹 Fetch user from DB
            User user = userDAO.findByEmail(email);

            if (user == null || !PasswordUtil.verifyPassword(password, user.getPassword())) {
                jsonResponse.addProperty("success", false);
                jsonResponse.addProperty("error", "Invalid email or password");
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                out.print(gson.toJson(jsonResponse));
                return;
            }

            // 🔹 Generate JWT token
            String token = JWTUtil.generateToken(user.getId(), user.getEmail());
            HttpSession session = request.getSession(true);
            session.setAttribute("userId", user.getId());

            // 🔹 Save session
            Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + 86400000); // 24h
            userDAO.saveSession(user.getId(), token, expiresAt);

            // 🔹 Build user object without password
            JsonObject userObject = new JsonObject();
            userObject.addProperty("id", user.getId());
            userObject.addProperty("fullName", user.getFullName());
            userObject.addProperty("email", user.getEmail());
            userObject.addProperty("walletAddress", user.getWalletAddress());

            // 🔹 Send response
            jsonResponse.addProperty("success", true);
            jsonResponse.addProperty("token", token);
            jsonResponse.add("user", userObject);

            response.setStatus(HttpServletResponse.SC_OK);
            out.print(gson.toJson(jsonResponse));

        } catch (Exception e) {
            e.printStackTrace();
            jsonResponse.addProperty("success", false);
            jsonResponse.addProperty("error", "An error occurred during login");
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print(gson.toJson(jsonResponse));
        } finally {
            out.flush();
        }
    }

    // ✅ Common CORS setup for frontend communication
    private void setCORSHeaders(HttpServletResponse response) {
    	response.setHeader("Access-Control-Allow-Origin", "http://127.0.0.1:5500");
    	response.setHeader("Access-Control-Allow-Credentials", "true");
        response.setHeader("Access-Control-Allow-Methods", "POST, GET, OPTIONS");
        response.setHeader("Access-Control-Allow-Headers", "Content-Type, Authorization");
        response.setHeader("Access-Control-Max-Age", "3600");
    }
}
