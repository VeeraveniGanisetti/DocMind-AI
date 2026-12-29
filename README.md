# DocMind AI — PDF Question Answering & Summarization

DocMind AI is a full-stack application for uploading PDF study material, asking document-grounded questions, and generating summaries. It uses React + Vite, Java 17 + Spring Boot, MySQL, PDFBox, Spring AI and a locally hosted Ollama model.

## Features

- Upload one or multiple PDF files and extract selectable text.
- Split extracted text into overlapping chunks and create embeddings.
- Store document chunks and embeddings in MySQL.
- Retrieve relevant chunks using cosine similarity for Q&A.
- Summarize the selected document using its extracted content.
- Browse and delete indexed documents.
- Markdown rendering for headings, lists, tables and code.
- Responsive interface and user-facing loading/error states.
- Local LLM integration through Ollama; no paid AI API is required.

## Architecture

`React UI → Spring Boot REST API → PDFBox / Chunking / Spring AI → Ollama embeddings & chat → MySQL`

## Requirements

- Java 17
- Node.js 20.19+ or 22.12+ (compatible with the installed Vite version)
- MySQL 8+
- Ollama
- Models: `qwen2.5:1.5b` and `nomic-embed-text`

## Local setup

### 1. Database

Create the database once:

```sql
CREATE DATABASE docmind_db;
```

Do not reset an existing database. Set the following environment variables for the backend process:

- `DB_URL=jdbc:mysql://localhost:3306/docmind_db`
- `DB_USERNAME=root`
- `DB_PASSWORD=<your existing MySQL password>`

The password is intentionally not stored in this repository.

### 2. Ollama

Install and start Ollama, then pull the configured models:

```bash
ollama pull qwen2.5:1.5b
ollama pull nomic-embed-text
ollama serve
```

If Ollama is already running as a desktop service, do not start a second instance.

### 3. Backend

Open `backend` in Eclipse as an existing Maven project, configure `DB_PASSWORD` in the Run Configuration environment, and run `docmind.BackendApplication`.

Or from a terminal:

```bash
cd backend
./mvnw spring-boot:run
```

Windows:

```bat
cd backend
mvnw.cmd spring-boot:run
```

Backend URL: `http://localhost:8081`

### 4. Frontend

```bash
cd frontend
copy .env.example .env
npm install
npm run dev
```

Open the URL printed by Vite (normally `http://localhost:5173`).

### 5. Production frontend checks

```bash
npm run lint
npm run build
npm run preview
```

## API endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/pdf/upload` | Upload one PDF (`file`) |
| POST | `/api/pdf/upload-multiple` | Upload multiple PDFs (`files`) |
| GET | `/api/documents` | List indexed document names |
| DELETE | `/api/documents/{documentName}` | Delete a document and its chunks |
| POST | `/api/rag/ask` | Ask a question or request a summary |

Example request:

```json
{
  "question": "Summarize this document",
  "documentName": "lecture-notes.pdf"
}
```

## Notes and limitations

- Scanned/image-only PDFs are not OCR processed. The application reports when no selectable text is found.
- Password-protected PDFs are not supported.
- Embeddings and chat generation run on the local Ollama host. A remotely deployed backend cannot access your laptop's `localhost`; deployment requires Ollama on the server or a separately configured reachable model service.
- Summary quality and response time depend on the selected local model and available CPU/RAM. The configured 1.5B model is lightweight, but long PDFs can still take time.
- Existing document chunks are replaced when a PDF with the same filename is uploaded. Use unique filenames if two different documents share a name.

## Security

Never commit `.env`, passwords, database dumps, or API keys. Use environment variables and review configuration before publishing. CORS currently permits local Vite development and preview origins; configure your production frontend origin before deployment.

## Project structure

```text
DocMind-AI/
├── backend/       # Spring Boot REST API, RAG pipeline and MySQL persistence
├── frontend/      # React + Vite application
├── .gitignore
└── README.md
```
