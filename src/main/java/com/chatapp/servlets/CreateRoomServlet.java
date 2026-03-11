package com.chatapp.servlets;

import com.chatapp.dao.RoomDAO;
import com.chatapp.models.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/createRoom")
public class CreateRoomServlet extends HttpServlet {
    private RoomDAO roomDAO = new RoomDAO();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String roomName = request.getParameter("roomName");

        if (user != null && roomName != null && !roomName.trim().isEmpty()) {
            if (roomDAO.createRoom(roomName.trim(), user.getId())) {
                response.sendRedirect("chat.jsp");
            } else {
                response.sendRedirect("chat.jsp?error=Could not create room");
            }
        }
    }
}
