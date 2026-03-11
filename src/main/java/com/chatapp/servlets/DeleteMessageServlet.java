package com.chatapp.servlets;

import com.chatapp.dao.MessageDAO;
import com.chatapp.models.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/deleteMessage")
public class DeleteMessageServlet extends HttpServlet {
    private MessageDAO messageDAO = new MessageDAO();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String messageIdStr = request.getParameter("messageId");

        if (user != null && messageIdStr != null) {
            int messageId = Integer.parseInt(messageIdStr);
            if (messageDAO.deleteMessage(messageId, user.getId())) {
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
        }
    }
}
