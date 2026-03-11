let socket;
const userId = document.getElementById('userId').value;
const username = document.getElementById('username').value;
let currentRoomId = null;

function connect() {
    socket = new WebSocket("ws://" + window.location.host + "/ChatApp/chat-endpoint/" + userId);

    socket.onopen = function(event) {
        console.log("Connected to WebSocket");
    };

    socket.onmessage = function(event) {
        const msg = JSON.parse(event.data);
        if (msg.type === "ROOM" && msg.roomId == currentRoomId) {
            appendMessage(msg);
        } else if (msg.type === "PRIVATE") {
            // Handle private message (e.g., show in separate window or highlight)
            if (currentPrivateUserId == msg.senderId || currentPrivateUserId == msg.receiverId) {
                appendMessage(msg);
            } else {
                showNotification(`New private message from ${msg.username}`);
            }
        }
    };
    // ... rest of socket handlers
}

function sendMessage(text, type = "ROOM", targetId = null) {
    if (socket && socket.readyState === WebSocket.OPEN) {
        const msg = {
            type: type,
            roomId: type === "ROOM" ? currentRoomId : null,
            userId: userId,
            receiverId: type === "PRIVATE" ? targetId : null,
            username: username,
            message: text,
            timestamp: new Date().toISOString()
        };
        socket.send(JSON.stringify(msg));
    }
}

function joinRoom(roomId, roomName) {
    currentRoomId = roomId;
    currentPrivateUserId = null; // Fix: Reset private chat state when joining a room

    // Update Sidebar Highlighting
    document.querySelectorAll('#rooms-list li').forEach(li => li.classList.remove('active'));
    document.querySelectorAll('#online-users li').forEach(li => li.classList.remove('active'));
    
    // Highlight the active room
    const roomItems = document.querySelectorAll('#rooms-list li');
    roomItems.forEach(li => {
        if (li.textContent.trim().includes(roomName)) li.classList.add('active');
    });

    document.getElementById('current-room-name').innerHTML = `<i class="fas fa-hashtag" style="font-size:0.85em;opacity:0.7"></i> ${roomName}`;
    document.getElementById('messages-container').innerHTML = "";
    document.getElementById('message-input').disabled = false;
    document.getElementById('send-btn').disabled = false;
    document.getElementById('message-input').placeholder = `Message #${roomName}...`;
    
    // Fetch previous messages
    fetch(`getMessages?roomId=${roomId}`)
        .then(res => res.json())
        .then(messages => {
            messages.forEach(appendMessage);
        })
        .catch(err => console.error('Error loading room history:', err));
}

function appendMessage(msg) {
    const container = document.getElementById('messages-container');
    const msgElement = document.createElement('div');
    
    // Normalize fields: private history uses senderId/senderName, 
    // room history and real-time use userId/username
    const effectiveUserId = msg.userId || msg.senderId;
    const effectiveUsername = msg.username || msg.senderName;
    const isMe = effectiveUserId == userId;
    
    msgElement.className = `message ${isMe ? 'message-own' : 'message-other'}`;
    msgElement.id = `msg-${msg.id}`;
    
    let contentHtml = `<p>${msg.message}</p>`;
    // Simple fix for potential null/undefined message
    const messageText = msg.message || "";
    
    if (messageText.startsWith("File: uploads/")) {
        const filePath = messageText.split(": ")[1];
        if (filePath.match(/\.(jpg|jpeg|png|gif)$/i)) {
            contentHtml = `<img src="${filePath}" class="chat-img" onclick="window.open('${filePath}')">`;
        } else {
            contentHtml = `<a href="${filePath}" target="_blank" class="file-link"><i class="fas fa-file"></i> ${filePath.split('_')[1]}</a>`;
        }
    }

    msgElement.innerHTML = `
        <div class="message-content">
            <span class="sender">${effectiveUsername}</span>
            <div class="content-body">${contentHtml}</div>
            <span class="time">${new Date(msg.timestamp).toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})}</span>
            ${isMe ? `
                <div class="msg-actions">
                    <i class="fas fa-edit" onclick="editMessage(${msg.id})"></i>
                    <i class="fas fa-trash" onclick="deleteMessage(${msg.id})"></i>
                </div>
            ` : ''}
        </div>
    `;
    container.appendChild(msgElement);
    container.scrollTop = container.scrollHeight;
}

// Initialize
connect();
