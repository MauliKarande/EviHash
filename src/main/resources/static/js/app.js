// EviHash - Frontend JavaScript

document.addEventListener('DOMContentLoaded', function() {
    initPasswordValidation();
    initFileUpload();
    initChatbot();
    initConfirmDialogs();
});

// Password Validation
function initPasswordValidation() {
    const passwordInput = document.getElementById('password');
    const newPasswordInput = document.getElementById('newPassword');
    const targetInput = passwordInput || newPasswordInput;
    if (targetInput) {
        targetInput.addEventListener('input', function() {
            validatePassword(this.value);
        });
    }
}

function validatePassword(password) {
    const requirements = {
        length: password.length >= 8,
        uppercase: /[A-Z]/.test(password),
        lowercase: /[a-z]/.test(password),
        digit: /[0-9]/.test(password),
        special: /[!@#$%^&*()_+\-=\[\]{};':"\\|,.<>\/?]/.test(password)
    };
    updateRequirement('req-length', requirements.length);
    updateRequirement('req-uppercase', requirements.uppercase);
    updateRequirement('req-lowercase', requirements.lowercase);
    updateRequirement('req-digit', requirements.digit);
    updateRequirement('req-special', requirements.special);
    return Object.values(requirements).every(v => v);
}

function updateRequirement(elementId, isValid) {
    const element = document.getElementById(elementId);
    if (element) {
        if (isValid) {
            element.classList.add('valid');
            element.querySelector('i').className = 'fas fa-check-circle';
        } else {
            element.classList.remove('valid');
            element.querySelector('i').className = 'fas fa-circle';
        }
    }
}

// File Upload
function initFileUpload() {
    const dropZone = document.querySelector('.file-upload');
    const fileInput = document.getElementById('fileInput');
    if (dropZone && fileInput) {
        dropZone.addEventListener('click', function() { fileInput.click(); });
        dropZone.addEventListener('dragover', function(e) {
            e.preventDefault();
            dropZone.classList.add('dragover');
        });
        dropZone.addEventListener('dragleave', function(e) {
            e.preventDefault();
            dropZone.classList.remove('dragover');
        });
        dropZone.addEventListener('drop', function(e) {
            e.preventDefault();
            dropZone.classList.remove('dragover');
            const files = e.dataTransfer.files;
            if (files.length > 0) { fileInput.files = files; updateFileInfo(files[0]); }
        });
        fileInput.addEventListener('change', function() {
            if (this.files.length > 0) updateFileInfo(this.files[0]);
        });
    }
}

function updateFileInfo(file) {
    const fileInfo   = document.getElementById('fileInfo');
    const fileName   = document.getElementById('fileName');
    const fileSize   = document.getElementById('fileSize');
    const uploadText = document.querySelector('.file-upload-text');
    if (fileInfo)    fileInfo.style.display = 'block';
    if (fileName)    fileName.textContent   = file.name;
    if (fileSize)    fileSize.textContent   = formatFileSize(file.size);
    if (uploadText)  uploadText.innerHTML   =
        '<strong>' + file.name + '</strong><br><span class="text-muted">' + formatFileSize(file.size) + '</span>';
}

function formatFileSize(bytes) {
    if (bytes === 0) return '0 Bytes';
    const k = 1024, sizes = ['Bytes','KB','MB','GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
}

// ─────────────────────────────────────────────
// Chatbot – Word-by-Word Typing Effect
// Backend /api/faq/chat is completely unchanged.
// Only the visual rendering is updated here.
// ─────────────────────────────────────────────

let isTyping = false;

function initChatbot() {
    const chatForm  = document.getElementById('chatForm');
    const chatInput = document.getElementById('chatInput');

    if (chatForm && chatInput) {
        chatForm.addEventListener('submit', function(e) {
            e.preventDefault();
            if (isTyping) return;           // wait for current reply to finish typing

            const query = chatInput.value.trim();
            if (!query) return;

            addChatMessage(query, 'user');  // show user bubble immediately
            chatInput.value = '';

            const botBubble = addThinkingBubble();  // animated dots while fetching

            // ── Same fetch call as before ──────────────────────────────────────
            fetch('/api/faq/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ query: query })
            })
            .then(res  => res.json())
            .then(data => typeMessage(botBubble, data.response || 'No answer found.'))
            .catch(()  => typeMessage(botBubble, 'Sorry, something went wrong. Please try again.'));
        });
    }

    // FAQ quick buttons — unchanged behaviour
    document.querySelectorAll('.faq-btn').forEach(btn => {
        btn.addEventListener('click', function() {
            const chatInput = document.getElementById('chatInput');
            const chatForm  = document.getElementById('chatForm');
            if (chatInput && chatForm) {
                chatInput.value = this.dataset.question;
                chatForm.dispatchEvent(new Event('submit'));
            }
        });
    });
}

// Plain user / bot bubble
function addChatMessage(text, type) {
    const chatMessages = document.getElementById('chatMessages');
    if (!chatMessages) return;

    const messageDiv = document.createElement('div');
    messageDiv.className = 'chat-message ' + type;

    const avatar = document.createElement('div');
    avatar.className = 'chat-avatar';
    avatar.innerHTML = type === 'bot' ? '<i class="fas fa-robot"></i>' : '<i class="fas fa-user"></i>';

    const bubble = document.createElement('div');
    bubble.className = 'chat-bubble';
    bubble.textContent = text;

    messageDiv.appendChild(avatar);
    messageDiv.appendChild(bubble);
    chatMessages.appendChild(messageDiv);
    chatMessages.scrollTop = chatMessages.scrollHeight;
    return bubble;
}

// Bot bubble with animated "..." dots shown while FAQ response is loading
function addThinkingBubble() {
    const chatMessages = document.getElementById('chatMessages');
    if (!chatMessages) return;

    const messageDiv = document.createElement('div');
    messageDiv.className = 'chat-message bot';

    const avatar = document.createElement('div');
    avatar.className = 'chat-avatar';
    avatar.innerHTML = '<i class="fas fa-robot"></i>';

    const bubble = document.createElement('div');
    bubble.className = 'chat-bubble thinking-bubble';
    bubble.innerHTML =
        '<span class="dot-bounce dot-1"></span>' +
        '<span class="dot-bounce dot-2"></span>' +
        '<span class="dot-bounce dot-3"></span>';

    messageDiv.appendChild(avatar);
    messageDiv.appendChild(bubble);
    chatMessages.appendChild(messageDiv);
    chatMessages.scrollTop = chatMessages.scrollHeight;
    return bubble;
}

// Clears the thinking dots then types the FAQ answer word by word
function typeMessage(bubble, fullText) {
    isTyping = true;
    bubble.innerHTML = '';
    bubble.classList.remove('thinking-bubble');

    // Blinking cursor at the end while typing
    const cursor = document.createElement('span');
    cursor.className = 'typing-cursor';
    bubble.appendChild(cursor);

    const words = fullText.split(' ');
    let i = 0;

    function typeNext() {
        if (i < words.length) {
            bubble.insertBefore(document.createTextNode((i === 0 ? '' : ' ') + words[i]), cursor);
            i++;
            const cm = document.getElementById('chatMessages');
            if (cm) cm.scrollTop = cm.scrollHeight;

            // Natural rhythm: short pause normally, longer after sentence endings
            let delay = 40 + Math.random() * 25;
            const w = words[i - 1];
            if (w.endsWith('.') || w.endsWith('!') || w.endsWith('?')) delay += 160;
            else if (w.endsWith(',') || w.endsWith(':') || w.endsWith(';'))  delay += 70;

            setTimeout(typeNext, delay);
        } else {
            cursor.remove();   // remove blinking cursor when done
            isTyping = false;
        }
    }
    typeNext();
}

// ─────────────────────────────────────────────
// Confirm Dialogs
// ─────────────────────────────────────────────

function initConfirmDialogs() {
    document.querySelectorAll('[data-confirm]').forEach(btn => {
        btn.addEventListener('click', function(e) {
            if (!confirm(this.dataset.confirm || 'Are you sure you want to delete this item?'))
                e.preventDefault();
        });
    });
}

// Copy to Clipboard
function copyToClipboard(text) {
    navigator.clipboard.writeText(text).then(() => showToast('Copied to clipboard!')).catch(() => {
        const ta = document.createElement('textarea');
        ta.value = text;
        document.body.appendChild(ta);
        ta.select();
        document.execCommand('copy');
        document.body.removeChild(ta);
        showToast('Copied to clipboard!');
    });
}

// Toast Notification
function showToast(message, type = 'success') {
    const toast = document.createElement('div');
    toast.textContent = message;
    toast.style.cssText =
        'position:fixed;bottom:20px;right:20px;padding:1rem 1.5rem;' +
        'background:' + (type === 'success' ? '#10b981' : '#ef4444') + ';' +
        'color:white;border-radius:8px;box-shadow:0 4px 6px rgba(0,0,0,0.1);' +
        'z-index:9999;animation:slideIn 0.3s ease;';
    document.body.appendChild(toast);
    setTimeout(() => { toast.style.animation = 'slideOut 0.3s ease'; setTimeout(() => toast.remove(), 300); }, 3000);
}

const style = document.createElement('style');
style.textContent =
    '@keyframes slideIn{from{transform:translateX(100%);opacity:0}to{transform:translateX(0);opacity:1}}' +
    '@keyframes slideOut{from{transform:translateX(0);opacity:1}to{transform:translateX(100%);opacity:0}}';
document.head.appendChild(style);
