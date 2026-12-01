# 🤖 KnowBot – AI-Powered Personal Knowledge Assistant

<p align="center">
  <b>Your Documents. Your Knowledge. Your AI Assistant.</b>
</p>

<p align="center">
  An AI-powered personal knowledge assistant built using Java Spring Boot, Retrieval-Augmented Generation (RAG), Gemini, and Pinecone.
</p>

---

## 📌 About the Project

KnowBot is an AI-powered personal knowledge assistant that allows users to upload their documents and interact with them through natural language questions.

Instead of manually searching through lengthy documents, users can ask questions and receive context-aware answers generated using the Retrieval-Augmented Generation (RAG) pipeline.

KnowBot uses **Google Gemini** for embeddings and answer generation, **Pinecone** for vector storage and semantic retrieval, and **PostgreSQL** for managing document metadata and conversation history.

### 🎯 Vision

To build a personal AI knowledge assistant that makes document understanding, information retrieval, and knowledge discovery easier through natural language conversations.

---

## ✨ Key Features

### 📁 Document Management
- Upload PDF, DOCX, and TXT documents.
- Validate uploaded files.
- Extract document content using Apache Tika.
- Clean and preprocess extracted text.
- Split documents into smaller overlapping chunks.

### 🧠 RAG-Based Question Answering
- Generate vector embeddings using Gemini.
- Store document chunks and vectors in Pinecone.
- Retrieve relevant chunks using semantic search.
- Generate context-aware answers using Gemini.
- Reduce hallucinations by grounding answers in retrieved document context.

### 💬 Conversation Management
- Create new conversations.
- Store user questions and AI responses.
- Retrieve previous conversations.
- Maintain chat history using PostgreSQL.

### 🔍 Semantic Search
- Convert questions into vector embeddings.
- Retrieve relevant document chunks based on semantic similarity.
- Apply user-based metadata filtering during retrieval.

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot | Backend framework |
| Spring AI | AI and LLM integration |
| Google Gemini | Embeddings and answer generation |
| Pinecone | Vector database |
| PostgreSQL | Relational database |
| Apache Tika | Document text extraction |
| HTML, CSS, JavaScript | Frontend |
| Maven | Dependency management |
| Flyway | Database migrations |

---

## 🏗️ System Architecture

KnowBot follows a modular Spring Boot architecture with separate document processing, retrieval, chat, and persistence components.

**Main components:**
- Frontend: User interaction and document upload.
- Controller Layer: Handles incoming REST API requests.
- Service Layer: Manages business logic and RAG processing.
- PostgreSQL: Stores document metadata and conversation history.
- Pinecone: Stores document chunks and their vector embeddings.
- Gemini: Generates embeddings and AI responses.

---

## 🔄 How KnowBot Works – RAG Workflow

### Step 1: Document Upload
The user uploads a PDF, DOCX, or TXT document.

### Step 2: Text Extraction
Apache Tika extracts the text from the uploaded document.

### Step 3: Text Cleaning and Chunking
The extracted text is cleaned and divided into smaller chunks with overlap.

### Step 4: Embedding Generation
Gemini converts document chunks into vector embeddings.

### Step 5: Vector Storage
Document chunks, embeddings, and metadata are stored in Pinecone.

### Step 6: User Query
The user asks a question through the chat interface.

### Step 7: Semantic Retrieval
The question is converted into an embedding, and relevant document chunks are retrieved from Pinecone.

### Step 8: Context Construction
The retrieved chunks are combined into context for the language model.

### Step 9: Answer Generation
Gemini generates a response using the retrieved context.

### Step 10: Conversation Storage
The user's question and the assistant's response are stored in PostgreSQL.

---

## 📂 Project Structure

```text
KnowBot/
│
├── src/
│   └── main/
│       ├── java/com/knowbot/
│       │   ├── controller/
│       │   ├── service/
│       │   ├── repository/
│       │   ├── entity/
│       │   ├── dto/
│       │   └── KnowbotApplication.java
│       │
│       └── resources/
│           ├── static/
│           │   ├── index.html
│           │   ├── style.css
│           │   └── script.js
│           ├── db/migration/
│           └── application.properties
│
├── pom.xml
└── README.md
```

---

## ⚙️ Installation & Setup

### 1. Clone the Repository

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

### 2. Open the Project

Open the project in IntelliJ IDEA or VS Code.

### 3. Configure PostgreSQL

Create a PostgreSQL database:

```sql
CREATE DATABASE knowbot;
```

Configure your database credentials in `application.properties`.

### 4. Configure API Keys

Set the following environment variables:

```text
GEMINI_API_KEY=your_gemini_api_key
GEMINI_EMBEDDING_API_KEY=your_embedding_api_key
PINECONE_API_KEY=your_pinecone_api_key
```

Create a Pinecone index with the appropriate embedding dimension (3072) and cosine similarity metric.

Never commit your actual API keys or database passwords to GitHub.

### 5. Run the Application

```bash
.\mvnw.cmd spring-boot:run
```

### 6. Open KnowBot

```text
http://localhost:1111
```

---

## 🚀 Future Enhancements

- User authentication and authorization.
- Support for additional document formats.
- Asynchronous document processing.
- Improved chunking and hybrid retrieval.
- Reranking for better retrieval accuracy.
- Long-term personal memory.
- GraphRAG integration.
- Document management improvements.
- Cloud deployment and monitoring.

---

## 📚 What I Learned

Through this project, I gained practical experience in:

- Building REST APIs using Java and Spring Boot.
- Integrating LLMs using Spring AI.
- Understanding Retrieval-Augmented Generation.
- Working with vector embeddings and vector databases.
- Implementing semantic search using Pinecone.
- Extracting and processing documents using Apache Tika.
- Managing relational data using PostgreSQL.
- Designing modular backend architectures.
- Connecting frontend applications with AI-powered backend services.

---

## 👨‍💻 Developer

**Ashvarya Patil**

Java Backend Developer | Generative AI Enthusiast

---

## 🤝 Contributions

Suggestions, feedback, and contributions are welcome!

If you find this project interesting, consider giving it a ⭐ on GitHub.

---

<p align="center">
  <b>Built with ❤️ using Java, Spring Boot, and Generative AI</b>
</p>
