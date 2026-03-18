let socket;
let userId;
let username;
let currentRoomId = null;
let currentPrivateUserId = null;
let heartbeatInterval;

document.addEventListener("DOMContentLoaded", () => {
    userId = document.getElementById('userId').value;
    username = document.getElementById('username').value;
    
    if (userId) {
        connect();
    } else {
        console.error("[WebSocket] Cannot connect: userId is missing from the DOM.");
    }
});

function connect() {
    const protocol = window.location.protocol === 'https:' ? 'wss://' : 'ws://';
    socket = new WebSocket(protocol + window.location.host + "/ChatApp/chat-endpoint/" + userId);

    socket.onopen = function(event) {
        console.log("[WebSocket] Connected successfully");
        document.getElementById('message-input').placeholder = "Connected! Type a message...";
        
        // Start heartbeat to prevent idle timeout
        if (heartbeatInterval) clearInterval(heartbeatInterval);
        heartbeatInterval = setInterval(() => {
            if (socket.readyState === WebSocket.OPEN) {
                socket.send("ping");
            }
        }, 30000); // 30 seconds
    };

    socket.onmessage = function(event) {
        if (event.data === "pong") return; // Ignore heartbeat response
        
        console.log("[WebSocket] Raw message received:", event.data);
        try {
            const msg = JSON.parse(event.data);
            console.log("[WebSocket] Parsed message:", msg);
            
            if (msg.type === "ROOM") {
                if (msg.roomId == currentRoomId) {
                    appendMessage(msg);
                    showNotification(`New message in room`, true);
                }
            } else if (msg.type === "PRIVATE") {
                // Check if we are currently viewing this private chat
                if (currentPrivateUserId == msg.senderId || currentPrivateUserId == msg.receiverId) {
                    appendMessage(msg);
                    showNotification(`New DM received`, true);
                } else {
                    showNotification(`New message from ${msg.senderName || msg.username || 'someone'}`);
                }
            }
        } catch (e) {
            console.error("[WebSocket] Error parsing message JSON:", e, event.data);
        }
    };

    socket.onclose = function(event) {
        console.warn("[WebSocket] Connection closed. Retrying in 3 seconds...", event.reason);
        document.getElementById('message-input').placeholder = "Connecting... (Retrying)";
        if (heartbeatInterval) clearInterval(heartbeatInterval);
        setTimeout(connect, 3000);
    };

    socket.onerror = function(err) {
        console.error("[WebSocket] Connection error:", err);
        socket.close();
    };
}

function showNotification(text, silent = false) {
    if (silent && document.hasFocus()) return; // Don't show toast if tab is active and it's just a regular message
    
    let toast = document.getElementById('chat-toast');
    if (!toast) {
        toast = document.createElement('div');
        toast.id = 'chat-toast';
        toast.style = "position:fixed;top:20px;right:20px;background:var(--primary);color:white;padding:12px 20px;border-radius:8px;box-shadow:0 4px 12px rgba(0,0,0,0.15);z-index:9999;transition:all 0.3s ease;pointer-events:none";
        document.body.appendChild(toast);
    }
    toast.textContent = text;
    toast.style.opacity = '1';
    toast.style.transform = 'translateY(0)';
    setTimeout(() => {
        toast.style.opacity = '0';
        toast.style.transform = 'translateY(-20px)';
    }, 3000);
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
        const payload = JSON.stringify(msg);
        console.log(`[WebSocket] Sending payload: ${payload}`);
        socket.send(payload);
    } else {
        console.error("[WebSocket] Cannot send message, socket is not open.");
        showNotification("Connection lost. Trying to reconnect...");
    }
}

function joinRoom(roomId, roomName) {
    currentRoomId = roomId;
    currentPrivateUserId = null; 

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
    
    fetch(`getMessages?roomId=${roomId}`)
        .then(res => res.json())
        .then(messages => {
            messages.forEach(appendMessage);
        })
        .catch(err => console.error('Error loading room history:', err));
}

function appendMessage(msg) {
    const container = document.getElementById('messages-container');
    
    // Prevent duplicate appends (sometimes happens with echoes)
    const msgId = msg.id ? `msg-${msg.id}` : `temp-${Date.now()}-${Math.random()}`;
    if (document.getElementById(msgId)) return;

    const msgElement = document.createElement('div');
    
    // Normalize fields: handle differences between ROOM and PRIVATE models
    const effectiveUserId = msg.userId || msg.senderId;
    const effectiveUsername = msg.username || msg.senderName;
    const isMe = effectiveUserId == userId;
    
    msgElement.className = `message ${isMe ? 'message-own' : 'message-other'}`;
    msgElement.id = msgId;
    
    let contentHtml = `<p>${msg.message}</p>`;
    const messageText = msg.message || "";
    
    if (messageText.startsWith("File: uploads/")) {
        const filePath = messageText.split(": ")[1];
        if (filePath.match(/\.(jpg|jpeg|png|gif)$/i)) {
            contentHtml = `<img src="${filePath}" class="chat-img" onclick="window.open('${filePath}')">`;
        } else {
            contentHtml = `<a href="${filePath}" target="_blank" class="file-link"><i class="fas fa-file"></i> ${filePath.split('_')[1] || "File"}</a>`;
        }
    }

    let msgTime;
    try {
        msgTime = msg.timestamp ? new Date(msg.timestamp) : new Date();
        if (isNaN(msgTime.getTime())) msgTime = new Date();
    } catch(e) {
        msgTime = new Date();
    }

    msgElement.innerHTML = `
        <div class="message-content">
            <span class="sender">${effectiveUsername || "Anonymous"}</span>
            <div class="content-body">${contentHtml}</div>
            <span class="time">${msgTime.toLocaleTimeString([], {hour: '2-digit', minute:'2-digit'})}</span>
            ${isMe && msg.id ? `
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
