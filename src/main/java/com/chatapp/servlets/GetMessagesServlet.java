package com.chatapp.servlets;

import com.chatapp.dao.MessageDAO;
import com.chatapp.models.Message;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/getMessages")
public class GetMessagesServlet extends HttpServlet {
    private MessageDAO messageDAO = new MessageDAO();
    private Gson gson = new Gson();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String roomIdStr = request.getParameter("roomId");
        if (roomIdStr != null) {
            int roomId = Integer.parseInt(roomIdStr);
            List<Message> messages = messageDAO.getMessagesByRoom(roomId);
            
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(gson.toJson(messages));
        }
    }
}
