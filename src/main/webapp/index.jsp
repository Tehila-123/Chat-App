<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Real-time Chat App</title>
    <link rel="stylesheet" href="style.css">
    <!-- Google Fonts for better typography -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;600&display=swap" rel="stylesheet">
</head>
<body>

    <div class="chat-container">
        <div class="chat-header">
            <span>Chat Room</span>
            <div style="font-size: 0.8rem; opacity: 0.8;">Live Updates Enabled</div>
        </div>

        <div class="chat-messages" id="chat-messages">
            <!-- Messages will be populated here by chat.js -->
            <div style="text-align: center; color: #94a3b8; margin-top: 20px;">
                Connecting to chat...
            </div>
        </div>

        <div class="chat-input-area">
            <div class="input-row">
                <input type="text" id="username" placeholder="Username" required maxlength="15">
            </div>
            <div class="input-row">
                <input type="text" id="message" placeholder="Type a message..." required>
                <button id="send-btn">Send</button>
            </div>
        </div>
    </div>

    <script src="chat.js"></script>
</body>
</html>
