import { useCallback, useEffect, useRef, useState } from 'react'
import ReactMarkdown from 'react-markdown'
import remarkGfm from 'remark-gfm'
import './App.css'

const API = (import.meta.env.VITE_API_URL || 'http://localhost:8081').replace(/\/$/, '')
const formatBytes = (bytes) => bytes < 1024 * 1024 ? `${(bytes / 1024).toFixed(0)} KB` : `${(bytes / (1024 * 1024)).toFixed(1)} MB`

function App() {
  const [files, setFiles] = useState([])
  const [documents, setDocuments] = useState([])
  const [selectedDocument, setSelectedDocument] = useState('')
  const [question, setQuestion] = useState('')
  const [messages, setMessages] = useState([])
  const [busy, setBusy] = useState('')
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const [dragging, setDragging] = useState(false)
  const [activeTab, setActiveTab] = useState('chat')
  const messagesEnd = useRef(null)
  const fileInput = useRef(null)

  const loadDocuments = useCallback(async () => {
    try {
      const response = await fetch(`${API}/api/documents`)
      if (!response.ok) throw new Error('Could not load documents')
      const data = await response.json()
      setDocuments(Array.isArray(data) ? data : [])
      setSelectedDocument(current => data.includes(current) ? current : '')
    } catch (e) {
      setError(`${e.message}. Make sure the backend and MySQL are running.`)
    }
  }, [])

  useEffect(() => { loadDocuments() }, [loadDocuments])
  useEffect(() => { messagesEnd.current?.scrollIntoView({ behavior: 'smooth' }) }, [messages, busy])

  const addFiles = (incoming) => {
    const valid = Array.from(incoming || []).filter(f => f.type === 'application/pdf' || f.name.toLowerCase().endsWith('.pdf'))
    if (valid.length !== (incoming?.length || 0)) setError('Only PDF files are supported.')
    setFiles(current => [...current, ...valid].filter((f, i, all) => all.findIndex(x => x.name === f.name && x.size === f.size) === i))
  }

  async function uploadFiles() {
    if (!files.length || busy) return
    setBusy('upload'); setError(''); setNotice('')
    const body = new FormData()
    files.forEach(file => body.append('files', file))
    try {
      const response = await fetch(`${API}/api/pdf/upload-multiple`, { method: 'POST', body })
      const data = await response.json().catch(() => ({}))
      if (!response.ok) throw new Error(data.message || data.error || 'Upload failed')
      setNotice(`Successfully processed ${data.totalFiles ?? files.length} PDF(s).`)
      setFiles([])
      if (fileInput.current) fileInput.current.value = ''
      await loadDocuments()
    } catch (e) { setError(e.message || 'Upload failed. Check the backend and Ollama.') }
    finally { setBusy('') }
  }

  async function deleteDocument(name) {
    if (!window.confirm(`Delete "${name}" and its stored chunks?`)) return
    setBusy('delete'); setError(''); setNotice('')
    try {
      const response = await fetch(`${API}/api/documents/${encodeURIComponent(name)}`, { method: 'DELETE' })
      if (!response.ok) throw new Error('Could not delete document')
      if (selectedDocument === name) { setSelectedDocument(''); setMessages([]) }
      setNotice('Document deleted successfully.')
      await loadDocuments()
    } catch (e) { setError(e.message) }
    finally { setBusy('') }
  }

  async function askQuestion(customQuestion = question) {
    const prompt = customQuestion.trim()
    if (!prompt || busy) return
    if (!selectedDocument) { setError('Select a PDF before asking a question.'); return }
    const doc = selectedDocument
    setError(''); setQuestion('')
    setMessages(prev => [...prev, { type: 'user', text: prompt, documentName: doc }])
    setBusy('answer')
    try {
      const response = await fetch(`${API}/api/rag/ask`, {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ question: prompt, documentName: doc })
      })
      const data = await response.json().catch(() => ({}))
      if (!response.ok) throw new Error(data.message || data.error || 'Request failed')
      setMessages(prev => [...prev, { type: 'ai', text: data.answer || 'No answer was returned.', documentName: doc }])
    } catch (e) {
      setMessages(prev => [...prev, { type: 'ai', text: `I couldn't complete that request: ${e.message}`, documentName: doc }])
    } finally { setBusy('') }
  }

  function startSummary() { askQuestion('Summarize this document clearly, covering its important sections.') }

  return (
    <div className="shell">
      <aside className="sidebar">
        <a className="brand" href="#home"><span className="brand-mark">D</span><span>DocMind <em>AI</em></span></a>
        <div className="side-label">WORKSPACE</div>
        <button className={`nav-item ${activeTab === 'chat' ? 'active' : ''}`} onClick={() => setActiveTab('chat')}><span>✧</span> AI Assistant</button>
        <button className={`nav-item ${activeTab === 'library' ? 'active' : ''}`} onClick={() => setActiveTab('library')}><span>▤</span> Document library <b>{documents.length}</b></button>
        <div className="sidebar-bottom"><div className="online-dot" /> Local AI workspace <small>Spring Boot · Ollama · MySQL</small></div>
      </aside>

      <main className="workspace" id="home">
        <header className="topbar"><div><div className="eyebrow">YOUR PERSONAL KNOWLEDGE SPACE</div><h1>{activeTab === 'chat' ? 'Document intelligence' : 'Your documents'}</h1><p>Understand your PDFs. Find answers. Learn faster.</p></div><div className="connection"><i /> Local assistant</div></header>

        {(notice || error) && <div className={`notice ${error ? 'notice-error' : ''}`} role="status">{error || notice}<button onClick={() => { setError(''); setNotice('') }}>×</button></div>}

        <section className="upload-panel">
          <div className="panel-heading"><div><span className="eyebrow">GET STARTED</span><h2>Add your knowledge</h2><p>Upload PDFs to create searchable, AI-ready documents.</p></div><div className="upload-icon">↥</div></div>
          <div className={`dropzone ${dragging ? 'dragging' : ''}`} onDragOver={e => { e.preventDefault(); setDragging(true) }} onDragLeave={() => setDragging(false)} onDrop={e => { e.preventDefault(); setDragging(false); addFiles(e.dataTransfer.files) }}>
            <div className="file-icon">PDF</div><strong>Drop your PDF files here</strong><span>or choose files from your computer · PDF only</span>
            <button className="button button-light" onClick={() => fileInput.current?.click()}>Browse files</button>
            <input ref={fileInput} type="file" accept="application/pdf,.pdf" multiple hidden onChange={e => addFiles(e.target.files)} />
          </div>
          {files.length > 0 && <div className="queued-files">{files.map((f, i) => <div className="queued-file" key={`${f.name}-${i}`}><span>▤</span><div><b>{f.name}</b><small>{formatBytes(f.size)}</small></div><button onClick={() => setFiles(old => old.filter((_, index) => index !== i))}>×</button></div>)}</div>}
          <div className="upload-footer"><span>{files.length ? `${files.length} file(s) ready to upload` : 'Maximum upload size is configured by the backend.'}</span><button className="button button-primary" disabled={!files.length || !!busy} onClick={uploadFiles}>{busy === 'upload' ? 'Processing PDFs…' : 'Upload and process'} <span>→</span></button></div>
        </section>

        <div className="content-grid">
          <section className="library-panel">
            <div className="section-title"><div><span className="eyebrow">YOUR LIBRARY</span><h2>Documents <span className="count">{documents.length}</span></h2></div><button className="text-button" onClick={loadDocuments}>↻ Refresh</button></div>
            {documents.length === 0 ? <div className="empty-state"><div>▤</div><b>Your library is empty</b><span>Upload a PDF to get started.</span></div> : <div className="document-list">{documents.map(doc => <div key={doc} className={`document-item ${selectedDocument === doc ? 'selected' : ''}`}><button className="doc-select" onClick={() => { setSelectedDocument(doc); setMessages([]); setActiveTab('chat') }}><span className="pdf-badge">PDF</span><span className="doc-name" title={doc}>{doc}</span></button><button className="icon-button" title="Delete document" disabled={!!busy} onClick={() => deleteDocument(doc)}>⋯</button></div>)}</div>}
          </section>

          <section className="chat-panel">
            <div className="section-title"><div><span className="eyebrow">ASK YOUR DOCUMENT</span><h2>AI conversation</h2></div><span className="ai-pill"><i /> AI ready</span></div>
            <div className="selected-doc">{selectedDocument ? <><span className="pdf-badge">PDF</span><span title={selectedDocument}>{selectedDocument}</span><button onClick={startSummary} disabled={!!busy}>Summarize ↗</button></> : <span>Select a document from your library to begin.</span>}</div>
            <div className="conversation">
              {messages.length === 0 ? <div className="welcome"><div className="sparkle">✧</div><h3>Ask anything about your PDF</h3><p>Get clear answers grounded in the document you select.</p><div className="suggestions">{['Summarize this document','What are the key topics?','Explain the main concepts'].map(s => <button key={s} disabled={!selectedDocument || !!busy} onClick={() => askQuestion(s)}>{s} <span>↗</span></button>)}</div></div> : messages.map((m, i) => <article className={`message message-${m.type}`} key={i}><div className="avatar">{m.type === 'user' ? 'You' : 'D'}</div><div className="message-body"><div className="message-label">{m.type === 'user' ? 'You' : 'DocMind AI'} <small>{m.documentName}</small></div><div className="markdown-content">{m.type === 'ai' ? <ReactMarkdown remarkPlugins={[remarkGfm]}>{m.text}</ReactMarkdown> : <p>{m.text}</p>}</div></div></article>)}
              {busy === 'answer' && <div className="thinking"><span /><span /><span /> DocMind is thinking…</div>}
              <div ref={messagesEnd} />
            </div>
            <form className="composer" onSubmit={e => { e.preventDefault(); askQuestion() }}><input value={question} onChange={e => setQuestion(e.target.value)} placeholder={selectedDocument ? 'Ask a question about this document…' : 'Choose a PDF to start chatting'} disabled={!selectedDocument || !!busy} /><button className="send-button" type="submit" disabled={!question.trim() || !selectedDocument || !!busy}>↑</button></form>
            <div className="privacy-note">Responses are generated locally using your configured Ollama model.</div>
          </section>
        </div>
        <footer>DocMind AI <span>·</span> Your documents, understood.</footer>
      </main>
    </div>
  )
}
export default App
