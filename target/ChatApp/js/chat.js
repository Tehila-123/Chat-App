document.addEventListener('DOMContentLoaded', () => {
    const messageInput = document.getElementById('message-input');
    const sendBtn = document.getElementById('send-btn');

    sendBtn.addEventListener('click', () => {
        const text = messageInput.value.trim();
        if (!text) return;
        if (currentPrivateUserId) {
            sendMessage(text, 'PRIVATE', currentPrivateUserId);
        } else {
            sendMessage(text, 'ROOM', null);
        }
        messageInput.value = '';
    });

    messageInput.addEventListener('keypress', (e) => {
        if (e.key === 'Enter') sendBtn.click();
    });

    const addRoomBtn = document.querySelector('.add-room-btn');
    if (addRoomBtn) {
        addRoomBtn.addEventListener('click', () => showNewRoomModal());
    }

    document.getElementById('modal-create-btn').addEventListener('click', () => {
        const roomName = document.getElementById('new-room-input').value.trim();
        if (roomName) {
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = 'createRoom';
            const input = document.createElement('input');
            input.type = 'hidden';
            input.name = 'roomName';
            input.value = roomName;
            form.appendChild(input);
            document.body.appendChild(form);
            form.submit();
        }
    });

    document.getElementById('modal-cancel-btn').addEventListener('click', () => {
        document.getElementById('new-room-modal').style.display = 'none';
    });

    document.getElementById('new-room-modal').addEventListener('click', (e) => {
        if (e.target === e.currentTarget) e.currentTarget.style.display = 'none';
    });

    document.getElementById('new-room-input').addEventListener('keypress', (e) => {
        if (e.key === 'Enter') document.getElementById('modal-create-btn').click();
    });
});

function showNewRoomModal() {
    document.getElementById('new-room-input').value = '';
    document.getElementById('new-room-modal').style.display = 'flex';
    setTimeout(() => document.getElementById('new-room-input').focus(), 50);
}

let currentPrivateUserId = null;

function startPrivateChat(targetUserId, userName) {
    currentPrivateUserId = targetUserId;
    currentRoomId = null;

    document.querySelectorAll('#online-users li').forEach(li => li.classList.remove('active'));
    document.querySelectorAll('#rooms-list li').forEach(li => li.classList.remove('active'));
    const activeEl = document.querySelector(`#online-users li[data-uid="${targetUserId}"]`);
    if (activeEl) activeEl.classList.add('active');

    document.getElementById('current-room-name').innerHTML = `<i class="fas fa-lock" style="font-size:0.85em;opacity:0.7"></i> ${userName}`;
    document.getElementById('messages-container').innerHTML = '';
    document.getElementById('message-input').disabled = false;
    document.getElementById('send-btn').disabled = false;
    document.getElementById('message-input').placeholder = `Message ${userName}...`;

    fetch(`getPrivateHistory?targetId=${targetUserId}`)
        .then(res => res.json())
        .then(messages => { messages.forEach(appendMessage); })
        .catch(err => console.error('Error loading DMs:', err));
}

function toggleEmojiPicker() {
    const emojis = ["😀","😂","🥰","😎","🤔","👍","👀","🔥","🚀","🎉","❤️","✅","💯","🙏","😭","🤣"];
    let picker = document.getElementById('emoji-picker');
    if (!picker) {
        picker = document.createElement('div');
        picker.id = 'emoji-picker';
        picker.className = 'emoji-picker';
        document.querySelector('.chat-input-bar').insertAdjacentElement('beforebegin', picker);
    }
    if (picker.style.display === 'grid') { picker.style.display = 'none'; return; }
    picker.innerHTML = '';
    picker.style.display = 'grid';
    emojis.forEach(emoji => {
        const btn = document.createElement('button');
        btn.textContent = emoji;
        btn.onclick = () => {
            document.getElementById('message-input').value += emoji;
            picker.style.display = 'none';
        };
        picker.appendChild(btn);
    });
}

function uploadFile(input) {
    if (input.files && input.files[0]) {
        const formData = new FormData();
        formData.append("file", input.files[0]);
        fetch("upload", { method: "POST", body: formData })
            .then(res => res.text())
            .then(filePath => {
                const type = currentPrivateUserId ? "PRIVATE" : "ROOM";
                sendMessage(`File: ${filePath}`, type, currentPrivateUserId);
            });
    }
}

function editMessage(msgId) {
    const msgDiv = document.querySelector(`#msg-${msgId} .content-body p`);
    if (!msgDiv) return;
    const oldText = msgDiv.innerText;
    const newText = prompt("Edit message:", oldText);
    if (newText && newText !== oldText) {
        fetch("editMessage", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: `messageId=${msgId}&content=${encodeURIComponent(newText)}`
        }).then(res => { if (res.ok) msgDiv.innerText = newText; });
    }
}

function deleteMessage(msgId) {
    if (confirm("Delete this message?")) {
        fetch("deleteMessage", {
            method: "POST",
            headers: { "Content-Type": "application/x-www-form-urlencoded" },
            body: `messageId=${msgId}`
        }).then(res => { if (res.ok) document.getElementById(`msg-${msgId}`).remove(); });
    }
}
