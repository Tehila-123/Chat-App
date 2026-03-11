package com.chatapp.servlets;

import com.chatapp.dao.UserDAO;
import com.chatapp.models.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);

        if (userDAO.registerUser(user, password)) {
            response.sendRedirect("login.jsp?msg=Registration successful");
        } else {
            response.sendRedirect("register.jsp?error=Could not register user");
        }
    }
}
