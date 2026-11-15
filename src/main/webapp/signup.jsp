<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*" %>
<%@ page import="com.codingplatform.DBConnection" %>
<%
    String method = request.getMethod();
    String error = null;

    if ("POST".equalsIgnoreCase(method)) {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        if (username == null || password == null || confirmPassword == null ||
            username.trim().isEmpty() || password.trim().isEmpty() || confirmPassword.trim().isEmpty()) {
            error = "All fields are required.";
        } else {
            username = username.trim();
            password = password.trim();
            confirmPassword = confirmPassword.trim();

            if (username.length() < 3) {
                error = "Username must be at least 3 characters long.";
            } else if (password.length() < 4) {
                error = "Password must be at least 4 characters long.";
            } else if (!password.equals(confirmPassword)) {
                error = "Passwords do not match.";
            } else {
                String checkSql = "SELECT id FROM users WHERE username = ?";
                String insertSql = "INSERT INTO users (username, password) VALUES (?, ?)";

                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

                    checkStmt.setString(1, username);
                    try (ResultSet rs = checkStmt.executeQuery()) {
                        if (rs.next()) {
                            error = "Username is already taken. Please choose another.";
                        }
                    }

                    if (error == null) {
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setString(1, username);
                            insertStmt.setString(2, password);
                            int rows = insertStmt.executeUpdate();

                            if (rows > 0) {
                                response.sendRedirect("login.jsp?msg=Registration+successful!+Please+sign+in.");
                                return;
                            }
                        }
                    }

                } catch (SQLException e) {
                    error = "Database error: " + e.getMessage();
                    e.printStackTrace();
                }
            }
        }
    }

    String paramError = request.getParameter("error");
    if (paramError != null && error == null) {
        error = paramError;
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CodingPlatform - Sign Up</title>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <style>
        * { box-sizing: border-box; margin: 0; padding: 0; font-family: 'Inter', -apple-system, BlinkMacSystemFont, sans-serif; }
        body {
            background: #f8fafc;
            color: #0f172a;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }
        .signup-card {
            background: #ffffff;
            border: 1px solid #e2e8f0;
            border-radius: 16px;
            padding: 40px 36px;
            width: 100%;
            max-width: 440px;
            box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.05), 0 8px 10px -6px rgba(0, 0, 0, 0.01);
        }
        h2 { font-size: 1.75rem; font-weight: 700; margin-bottom: 6px; color: #0f172a; }
        p.subtitle { color: #64748b; font-size: 0.9rem; margin-bottom: 24px; }
        .form-group { margin-bottom: 18px; }
        label { display: block; font-size: 0.85rem; font-weight: 600; margin-bottom: 6px; color: #334155; }
        input[type="text"], input[type="password"] {
            width: 100%;
            padding: 12px 14px;
            background: #ffffff;
            border: 1px solid #cbd5e1;
            border-radius: 8px;
            color: #0f172a;
            font-size: 0.95rem;
            outline: none;
            transition: all 0.2s;
        }
        input:focus {
            border-color: #2563eb;
            box-shadow: 0 0 0 3px rgba(37, 99, 235, 0.15);
        }
        .btn-submit {
            width: 100%;
            padding: 12px;
            background: #059669;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 1rem;
            font-weight: 600;
            cursor: pointer;
            transition: background 0.2s, box-shadow 0.2s;
            margin-top: 8px;
        }
        .btn-submit:hover {
            background: #047857;
            box-shadow: 0 4px 12px rgba(5, 150, 105, 0.25);
        }
        .footer-text {
            text-align: center;
            margin-top: 24px;
            font-size: 0.875rem;
            color: #64748b;
        }
        .footer-text a { color: #2563eb; text-decoration: none; font-weight: 600; }
        .footer-text a:hover { text-decoration: underline; }
        .alert-error {
            background: #fef2f2;
            border: 1px solid #fecaca;
            color: #dc2626;
            padding: 10px 14px;
            border-radius: 8px;
            font-size: 0.85rem;
            margin-bottom: 16px;
        }
    </style>
</head>
<body>
    <div class="signup-card">
        <h2>Create an Account</h2>
        <p class="subtitle">Join developers practicing coding questions</p>

        <% if (error != null) { %>
            <div class="alert-error"><%= error %></div>
        <% } %>

        <form action="signup.jsp" method="post">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" required minlength="3">
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required minlength="4">
            </div>
            <div class="form-group">
                <label for="confirmPassword">Confirm Password</label>
                <input type="password" id="confirmPassword" name="confirmPassword" required minlength="4">
            </div>
            <button type="submit" class="btn-submit">Register</button>
        </form>

        <div class="footer-text">
            Already have an account? <a href="login.jsp">Sign in</a>
        </div>
    </div>
</body>
</html>
