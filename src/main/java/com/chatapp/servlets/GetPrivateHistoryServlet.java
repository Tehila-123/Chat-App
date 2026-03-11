package com.chatapp.servlets;

import com.chatapp.dao.PrivateMessageDAO;
import com.chatapp.models.PrivateMessage;
import com.chatapp.models.User;
import com.google.gson.Gson;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/getPrivateHistory")
public class GetPrivateHistoryServlet extends HttpServlet {
    private PrivateMessageDAO pmDAO = new PrivateMessageDAO();
    private Gson gson = new Gson();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = (User) request.getSession().getAttribute("user");
        String targetIdStr = request.getParameter("targetId");
        
        if (user != null && targetIdStr != null) {
            int targetId = Integer.parseInt(targetIdStr);
            List<PrivateMessage> messages = pmDAO.getPrivateChat(user.getId(), targetId);
            
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");
            response.getWriter().write(gson.toJson(messages));
        }
    }
}
