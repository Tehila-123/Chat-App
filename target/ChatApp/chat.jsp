<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.chatapp.models.User" %>
<%@ page import="com.chatapp.models.ChatRoom" %>
<%@ page import="com.chatapp.dao.RoomDAO" %>
<%@ page import="com.chatapp.dao.UserDAO" %>
<%@ page import="java.util.List" %>
<%
    User user = (User) session.getAttribute("user");
    if (user == null) {
        response.sendRedirect("login.jsp");
        return;
    }
    RoomDAO roomDAO = new RoomDAO();
    List<ChatRoom> rooms = roomDAO.getAllRooms();
    UserDAO userDAO = new UserDAO();
    List<User> allUsers = userDAO.getAllUsers();
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ChatApp</title>
    <link rel="stylesheet" href="css/style.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
</head>
<body class="chat-body">
    <div class="chat-wrapper">
        <!-- ── Sidebar ── -->
        <div class="sidebar">
            <div class="sidebar-header">
                <i class="fas fa-bolt" style="color:var(--primary)"></i>
                <h3>ChatApp</h3>
            </div>

            <!-- Rooms -->
            <div class="sidebar-section">
                <h4>Channels</h4>
                <ul id="rooms-list">
                    <% for (ChatRoom room : rooms) { %>
                        <li onclick="joinRoom(<%= room.getId() %>, '<%= room.getRoomName() %>')">
                            <i class="fas fa-hashtag" style="font-size:0.75rem;opacity:0.6"></i>
                            <%= room.getRoomName() %>
                        </li>
                    <% } %>
                </ul>
                <button class="add-room-btn">
                    <i class="fas fa-plus"></i> New Channel
                </button>
            </div>

            <!-- Users -->
            <div class="sidebar-section">
                <h4>Direct Messages</h4>
                <ul id="online-users">
                    <% for (User u : allUsers) {
                        if (u.getId() != user.getId()) { %>
                        <li data-uid="<%= u.getId() %>"
                            onclick="startPrivateChat(<%= u.getId() %>, '<%= u.getUsername() %>')">
                            <i class="fas fa-circle" style="font-size:0.45rem;color:var(--green)"></i>
                            <%= u.getUsername() %>
                        </li>
                    <% } } %>
                </ul>
            </div>

            <!-- Footer -->
            <div class="sidebar-footer">
                <div class="user-info">
                    <img src="https://ui-avatars.com/api/?name=<%= user.getUsername() %>&background=6366f1&color=fff&bold=true" alt="avatar">
                    <span><%= user.getUsername() %></span>
                </div>
                <a href="logout" class="logout-btn" title="Sign out">
                    <i class="fas fa-sign-out-alt"></i>
                </a>
            </div>
        </div>

        <!-- ── Chat Area ── -->
        <div class="chat-area">
            <div class="chat-header">
                <h3 id="current-room-name" style="color:var(--text-muted);font-weight:400">
                    <i class="fas fa-comments" style="opacity:0.4"></i> Select a channel to get started
                </h3>
            </div>
            <div class="messages-container" id="messages-container">
                <div class="empty-state">
                    <i class="far fa-comments"></i>
                    <p>No messages yet.<br>Pick a channel or start a DM!</p>
                </div>
            </div>

            <!-- Emoji Picker Slot -->
            <div id="emoji-picker" class="emoji-picker"></div>

            <!-- Input Bar -->
            <div class="chat-input-bar">
                <button class="icon-btn" onclick="toggleEmojiPicker()" title="Emoji">
                    <i class="far fa-smile"></i>
                </button>
                <button class="icon-btn" onclick="document.getElementById('file-input').click()" title="Attach file">
                    <i class="fas fa-paperclip"></i>
                </button>
                <input type="file" id="file-input" style="display:none" onchange="uploadFile(this)">
                <input type="text" id="message-input" placeholder="Select a channel first…" disabled>
                <button id="send-btn" class="send-btn" disabled>
                    <i class="fas fa-paper-plane"></i>
                </button>
            </div>
        </div>
    </div>

    <!-- ── New Channel Modal ── -->
    <div id="new-room-modal">
        <div class="modal-box">
            <h3><i class="fas fa-hashtag" style="color:var(--primary)"></i> Create a Channel</h3>
            <input type="text" id="new-room-input" placeholder="e.g. project-ideas" maxlength="50">
            <div class="modal-actions">
                <button id="modal-cancel-btn">Cancel</button>
                <button id="modal-create-btn">Create Channel</button>
            </div>
        </div>
    </div>

    <!-- Hidden session data -->
    <input type="hidden" id="userId" value="<%= user.getId() %>">
    <input type="hidden" id="username" value="<%= user.getUsername() %>">

    <script src="js/websocket.js?v=<%= System.currentTimeMillis() %>"></script>
    <script src="js/chat.js?v=<%= System.currentTimeMillis() %>"></script>
</body>
</html>
