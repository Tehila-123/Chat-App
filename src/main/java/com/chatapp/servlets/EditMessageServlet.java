package com.chatapp.servlets;

import com.chatapp.dao.MessageDAO;
import com.chatapp.models.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/editMessage")
public class EditMessageServlet extends HttpServlet {
    private MessageDAO messageDAO = new MessageDAO();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String messageIdStr = request.getParameter("messageId");
        String content = request.getParameter("content");

        if (user != null && messageIdStr != null && content != null) {
            int messageId = Integer.parseInt(messageIdStr);
            if (messageDAO.updateMessage(messageId, user.getId(), content)) {
                response.setStatus(HttpServletResponse.SC_OK);
            } else {
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            }
        }
    }
}
