
// =====================================================
// KNOWBOT - FRONTEND SCRIPT
// =====================================================

// Keep empty when frontend is served by Spring Boot.
// Example: http://localhost:1111
const API_BASE_URL = "";

// =====================================================
// HTML ELEMENTS
// =====================================================

const el = {
    file: document.getElementById("fileInput"),
    uploadStatus: document.getElementById("uploadStatus"),
    docs: document.getElementById("documentList"),
    count: document.getElementById("docCount"),
    connection: document.getElementById("connectionStatus"),
    dot: document.getElementById("connectionDot"),

    form: document.getElementById("questionForm"),
    question: document.getElementById("questionInput"),
    send: document.getElementById("sendButton"),
    messages: document.getElementById("messages"),
    welcome: document.getElementById("welcome"),

    newChat: document.getElementById("newChat"),
    conversations: document.getElementById("conversationList")
};

// Currently selected conversation
let currentConversationId = null;


// =====================================================
// INITIALIZE FRONTEND
// =====================================================

document.addEventListener("DOMContentLoaded", () => {

    // Load existing data
    loadDocuments();
    checkConnection();
    loadConversations();

    // Document upload
    el.file.addEventListener("change", uploadDocument);

    // Chat form
    el.form.addEventListener("submit", askQuestion);

    // New conversation button
    el.newChat.addEventListener("click", createNewConversation);

    // Suggested questions
    document.querySelectorAll("[data-question]")
        .forEach(button => {

            button.addEventListener("click", () => {
                el.question.value = button.dataset.question;
                el.question.focus();
                resizeInput();
            });

        });

    // Resize textarea
    el.question.addEventListener("input", resizeInput);

    // Enter to send, Shift + Enter for a new line
    el.question.addEventListener("keydown", event => {

        if (event.key === "Enter" && !event.shiftKey) {
            event.preventDefault();
            el.form.requestSubmit();
        }

    });

});


// =====================================================
// API HELPER
// =====================================================

function apiUrl(path) {
    return `${API_BASE_URL}${path}`;
}


// =====================================================
// CHECK BACKEND CONNECTION
// =====================================================

async function checkConnection() {

    try {

        const response = await fetch(apiUrl("/api/documents"));

        if (!response.ok) {
            throw new Error("API unavailable");
        }

        el.connection.textContent = "Connected";
        el.dot.classList.add("online");

    } catch (error) {

        el.connection.textContent = "Offline";

        setUploadStatus(
            "Cannot connect to KnowBot API. Start Spring Boot and refresh.",
            "error"
        );

        console.error("Connection error:", error);
    }
}


// =====================================================
// LOAD DOCUMENTS
// =====================================================

async function loadDocuments() {

    try {

        const response = await fetch(apiUrl("/api/documents"));

        if (!response.ok) {
            throw new Error(await errorMessage(response));
        }

        const documents = await response.json();

        renderDocuments(
            Array.isArray(documents) ? documents : []
        );

    } catch (error) {

        el.docs.innerHTML =
            '<p class="empty">Unable to load documents. Check that the backend is running.</p>';

        el.count.textContent = "–";

        console.error("Document loading error:", error);
    }
}


// =====================================================
// UPLOAD DOCUMENT
// =====================================================

async function uploadDocument(event) {

    const file = event.target.files[0];

    if (!file) return;

    const ext = file.name
        .slice(file.name.lastIndexOf("."))
        .toLowerCase();

    // Validate file extension
    if (![".pdf", ".docx", ".txt"].includes(ext)) {

        setUploadStatus(
            "Choose a PDF, DOCX or TXT file.",
            "error"
        );

        el.file.value = "";
        return;
    }

    // Validate file size
    if (file.size > 10 * 1024 * 1024) {

        setUploadStatus(
            "The maximum file size is 10 MB.",
            "error"
        );

        el.file.value = "";
        return;
    }

    setUploadStatus("Uploading document...");

    try {

        const formData = new FormData();

        formData.append("file", file);

        const response = await fetch(
            apiUrl("/api/documents/upload"),
            {
                method: "POST",
                body: formData
            }
        );

        if (!response.ok) {
            throw new Error(await errorMessage(response));
        }

        const result = await response.json();

        setUploadStatus(
            `Uploaded: ${result.filename || file.name}`,
            "success"
        );

        await loadDocuments();

    } catch (error) {

        setUploadStatus(
            error.message || "Upload failed.",
            "error"
        );

    } finally {

        el.file.value = "";
    }
}


// =====================================================
// ASK QUESTION USING RAG API
// =====================================================

async function askQuestion(event) {

    event.preventDefault();

    const question = el.question.value.trim();

    if (!question) return;

    // Create a conversation if none is selected
    if (!currentConversationId) {

        const created = await createNewConversation(false);

        if (!created) return;
    }

    el.welcome.hidden = true;

    // Display user message
    addMessage("user", question);

    el.question.value = "";

    resizeInput();

    setSending(true);

    const typing = addTyping();

    try {

        const url = apiUrl(
    `/api/rag/ask?question=${encodeURIComponent(question)}&conversationId=${currentConversationId}`
);

        const response = await fetch(url);

        if (!response.ok) {
            throw new Error(await errorMessage(response));
        }

        const answer = await response.text();

        typing.remove();

        // Display assistant response
        addMessage(
            "assistant",
            answer || "KnowBot returned an empty response."
        );

        await loadConversations();

    } catch (error) {

        typing.remove();

        addMessage(
            "assistant",
            error.message || "Could not contact KnowBot.",
            true
        );

    } finally {

        setSending(false);

        el.question.focus();
    }
}


// =====================================================
// DISPLAY CHAT MESSAGE
// =====================================================

function addMessage(role, text, isError = false) {

    const row = document.createElement("div");

    row.className =
        `message ${role}${isError ? " error" : ""}`;

    const avatar = document.createElement("div");

    avatar.className = "avatar";

    avatar.textContent =
        role === "user" ? "Y" : "K";

    const content = document.createElement("div");

    content.className = "message-content";

    const label = document.createElement("div");

    label.className = "message-label";

    label.textContent =
        role === "user" ? "You" : "KnowBot";

    const bubble = document.createElement("div");

    bubble.className = "bubble";

    // textContent prevents model output from being treated as HTML.
    bubble.textContent = text;

    content.append(label, bubble);

    row.append(avatar, content);

    el.messages.append(row);

    scrollToBottom();
}


// =====================================================
// TYPING INDICATOR
// =====================================================

function addTyping() {

    const row = document.createElement("div");

    row.className = "message assistant";

    row.innerHTML = `
        <div class="avatar">K</div>
        <div class="message-content">
            <div class="message-label">KnowBot is thinking</div>
            <div class="bubble">Thinking...</div>
        </div>
    `;

    el.messages.append(row);

    scrollToBottom();

    return row;
}


// =====================================================
// RENDER DOCUMENT LIST
// =====================================================

function renderDocuments(documents) {

    el.count.textContent = documents.length;

    el.docs.replaceChildren();

    if (!documents.length) {

        const empty = document.createElement("p");

        empty.className = "empty";

        empty.textContent =
            "Your uploaded documents will appear here.";

        el.docs.append(empty);

        return;
    }

    documents.forEach(doc => {

        const row = document.createElement("div");

        row.className = "doc";

        const icon = document.createElement("div");

        icon.className = "file-icon";

        icon.textContent = (doc.filename || "FILE")
            .split(".")
            .pop()
            .slice(0, 4)
            .toUpperCase();

        const info = document.createElement("div");

        info.className = "doc-info";

        const name = document.createElement("div");

        name.className = "doc-name";

        name.textContent =
            doc.filename || `Document ${doc.id}`;

        name.title = name.textContent;

        const meta = document.createElement("div");

        meta.className = "doc-meta";

        meta.textContent =
            doc.status || doc.fileType || "Uploaded";

        info.append(name, meta);

        const remove = document.createElement("button");

        remove.className = "delete";

        remove.type = "button";

        remove.textContent = "×";

        remove.title = "Delete document";

        remove.addEventListener("click", () => {
            deleteDocument(doc.id, name.textContent);
        });

        row.append(icon, info, remove);

        el.docs.append(row);
    });
}


// =====================================================
// DELETE DOCUMENT
// =====================================================

async function deleteDocument(id, filename) {

    if (!confirm(`Delete "${filename}"?`)) {
        return;
    }

    try {

        const response = await fetch(
            apiUrl(`/api/documents/${encodeURIComponent(id)}`),
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            throw new Error(await errorMessage(response));
        }

        setUploadStatus(
            `Deleted: ${filename}`,
            "success"
        );

        await loadDocuments();

    } catch (error) {

        setUploadStatus(
            error.message || "Could not delete document.",
            "error"
        );
    }
}


// =====================================================
// LOAD CONVERSATIONS FROM BACKEND
// =====================================================

async function loadConversations() {

    try {

        const response = await fetch(
            apiUrl("/api/conversations")
        );

        if (!response.ok) {
            throw new Error(await errorMessage(response));
        }

        const conversations = await response.json();

        console.log("Conversations:", conversations);

        el.conversations.replaceChildren();

        if (!Array.isArray(conversations) || conversations.length === 0) {

            const empty = document.createElement("p");

            empty.className = "history-empty";

            empty.textContent = "No conversations yet.";

            el.conversations.append(empty);

            return;
        }

        conversations.forEach(conversation => {

            const button = document.createElement("button");

            button.type = "button";

            button.className = "conversation-item";

            button.textContent =
                conversation.title || "New Chat";

            // Highlight selected conversation
            if (
                Number(conversation.id) ===
                Number(currentConversationId)
            ) {
                button.classList.add("active");
            }

            // Open selected conversation
            button.addEventListener("click", () => {
                loadConversationMessages(conversation.id);
            });

            el.conversations.append(button);
        });

    } catch (error) {

        console.error("History error:", error);

        el.conversations.innerHTML =
            '<p class="history-empty">Unable to load chat history.</p>';
    }
}


// =====================================================
// CREATE NEW CONVERSATION
// =====================================================

async function createNewConversation(refreshHistory = true) {

    try {

        const response = await fetch(
            apiUrl("/api/conversations"),
            {
                method: "POST"
            }
        );

        if (!response.ok) {
            throw new Error(await errorMessage(response));
        }

        const conversation = await response.json();

        currentConversationId = conversation.id;

        // Clear previous chat from screen
        el.messages.replaceChildren();

        el.welcome.hidden = false;

        el.question.value = "";

        resizeInput();

        // Refresh sidebar
        if (refreshHistory) {
            await loadConversations();
        }

        console.log(
            "New conversation created:",
            currentConversationId
        );

        return true;

    } catch (error) {

        console.error("Create conversation error:", error);

        alert(error.message || "Could not create conversation.");

        return false;
    }
}


// =====================================================
// LOAD MESSAGES OF SELECTED CONVERSATION
// =====================================================

async function loadConversationMessages(conversationId) {

    try {

        const response = await fetch(
            apiUrl(
                `/api/conversations/${encodeURIComponent(conversationId)}/messages`
            )
        );

        if (!response.ok) {
            throw new Error(await errorMessage(response));
        }

        const messages = await response.json();

        currentConversationId = conversationId;

        // Clear currently displayed messages
        el.messages.replaceChildren();

        // Show welcome screen only when there are no messages
        el.welcome.hidden = messages.length > 0;

        // Display messages in chronological order
        messages.forEach(message => {

            addMessage(
                message.role.toLowerCase(),
                message.content
            );

        });

        await loadConversations();

        console.log(
            "Loaded messages for conversation:",
            conversationId
        );

    } catch (error) {

        console.error("Load conversation error:", error);

        alert(error.message || "Could not load conversation.");
    }
}


// =====================================================
// CLEAR CURRENT CHAT DISPLAY
// =====================================================

function clearChat() {

    el.messages.replaceChildren();

    el.welcome.hidden = false;

    el.question.value = "";

    resizeInput();

    el.question.focus();
}


// =====================================================
// DISABLE INPUT WHILE GEMINI RESPONDS
// =====================================================

function setSending(value) {

    el.send.disabled = value;

    el.question.disabled = value;

    el.send.textContent = value ? "..." : "↑";
}


// =====================================================
// SHOW UPLOAD STATUS
// =====================================================

function setUploadStatus(message, type = "") {

    el.uploadStatus.textContent = message;

    el.uploadStatus.className = `status ${type}`;
}


// =====================================================
// RESIZE TEXTAREA AUTOMATICALLY
// =====================================================

function resizeInput() {

    el.question.style.height = "auto";

    el.question.style.height =
        `${Math.min(el.question.scrollHeight, 130)}px`;
}


// =====================================================
// SCROLL CHAT TO LATEST MESSAGE
// =====================================================

function scrollToBottom() {

    requestAnimationFrame(() => {

        const chat = document.getElementById("chat");

        if (chat) {
            chat.scrollTop = chat.scrollHeight;
        }

    });
}


// =====================================================
// READ BACKEND ERROR RESPONSE
// =====================================================

async function errorMessage(response) {

    const body = await response.text();

    if (!body) {
        return `Request failed (${response.status}).`;
    }

    try {

        const data = JSON.parse(body);

        return data.message || data.error || body;

    } catch {

        return body;
    }
}
