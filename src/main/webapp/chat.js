document.addEventListener('DOMContentLoaded', () => {
    const chatMessages = document.getElementById('chat-messages');
    const usernameInput = document.getElementById('username');
    const messageInput = document.getElementById('message');
    const sendBtn = document.getElementById('send-btn');

    let lastMessageCount = 0;

    // Function to fetch messages from the server
    const fetchMessages = async () => {
        try {
            const response = await fetch('/ChatApp/chat');
            if (response.ok) {
                const messages = await response.json();
                
                // Only re-render if we have new messages
                if (messages.length !== lastMessageCount) {
                    renderMessages(messages);
                    lastMessageCount = messages.length;
                    
                    // Auto-scroll to bottom
                    chatMessages.scrollTop = chatMessages.scrollHeight;
                }
            }
        } catch (error) {
            console.error('Error fetching messages:', error);
        }
    };

    // Function to render messages in the UI
    const renderMessages = (messages) => {
        chatMessages.innerHTML = '';
        messages.forEach(msg => {
            const msgElement = document.createElement('div');
            msgElement.className = 'message-item';
            msgElement.innerHTML = `
                <div class="message-header">
                    <span class="username">${escapeHTML(msg.username)}</span>
                    <span class="timestamp">${msg.timestamp}</span>
                </div>
                <div class="content">${escapeHTML(msg.content)}</div>
            `;
            chatMessages.appendChild(msgElement);
        });
    };

    // Function to send a message
    const sendMessage = async () => {
        const username = usernameInput.value.trim();
        const message = messageInput.value.trim();

        if (!username) {
            alert('Please enter a username');
            return;
        }
        if (!message) return;

        try {
            const params = new URLSearchParams();
            params.append('username', username);
            params.append('message', message);

            const response = await fetch('/ChatApp/chat', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: params
            });

            if (response.ok) {
                messageInput.value = '';
                fetchMessages(); // Update immediately after sending
            } else {
                console.error('Failed to send message');
            }
        } catch (error) {
            console.error('Error sending message:', error);
        }
    };

    // Utility to escape HTML and prevent XSS
    const escapeHTML = (str) => {
        return str.replace(/[&<>"']/g, (m) => ({
            '&': '&amp;',
            '<': '&lt;',
            '>': '&gt;',
            '"': '&quot;',
            "'": '&#39;'
        })[m]);
    };

    // Event listeners
    sendBtn.addEventListener('click', sendMessage);
    messageInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') sendMessage();
    });

    // Start periodic polling every 2 seconds
    setInterval(fetchMessages, 2000);
    
    // Initial fetch
    fetchMessages();
});
