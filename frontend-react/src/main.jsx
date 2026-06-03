import React, { createContext, useContext, useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import { BrowserRouter, Link, Navigate, Route, Routes, useNavigate, useParams } from "react-router-dom";
import axios from "axios";
import { BarChart3, Bell, Bot, CalendarDays, FileText, FolderOpen, Home, LogOut, MessageSquare, PenLine, Search, Sparkles, Tags, UserRound } from "lucide-react";
import "./styles.css";

const api = axios.create({ baseURL: "http://localhost:8080/api" });
const AuthContext = createContext(null);

function useAuth() {
  return useContext(AuthContext);
}

function AuthProvider({ children }) {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem("doconnectUser") || "null"));
  useEffect(() => {
    api.interceptors.request.use(config => {
      const saved = JSON.parse(localStorage.getItem("doconnectUser") || "null");
      if (saved?.token) config.headers.Authorization = `Bearer ${saved.token}`;
      return config;
    });
  }, []);
  const value = useMemo(() => ({
    user,
    login(data) {
      localStorage.setItem("doconnectUser", JSON.stringify(data));
      setUser(data);
    },
    logout() {
      localStorage.removeItem("doconnectUser");
      setUser(null);
    }
  }), [user]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

function Protected({ children, roles }) {
  const { user } = useAuth();
  if (!user) return <Navigate to="/login" replace />;
  if (roles && !roles.includes(user.role)) return <Shell><section className="auth-card"><h1>Access Restricted</h1><p>This page is available only for admin or moderator accounts.</p><Link className="btn primary" to="/">Back to Home</Link></section></Shell>;
  return children;
}

function Shell({ children }) {
  const { user, logout } = useAuth();
  const nav = [
    ["/", "Home", Home],
    ["/ask", "Ask AI", Bot],
    ["/chat", "Chat", MessageSquare],
    ["/blog", "Blog", FileText],
    ["/analytics", "Analytics", BarChart3]
  ];
  return <div className="app">
    <aside className="sidebar">
      <Link className="brand" to="/"><span>Do</span>Connect AI</Link>
      <nav>{nav.map(([to, label, Icon]) => <Link className="nav-item" key={to} to={to}><Icon size={18}/>{label}</Link>)}</nav>
    </aside>
    <main className="main">
      <header className="topbar">
        <div className="searchbox"><Search size={18}/><input placeholder="Search questions, tags, blogs" onKeyDown={e => { if (e.key === "Enter") location.href = `/?search=${encodeURIComponent(e.currentTarget.value)}`; }}/></div>
        <div className="userbar">
          {user ? <><span className="pill"><UserRound size={16}/>{user.name}</span><button onClick={logout} className="icon-btn"><LogOut size={18}/></button></> : <><Link className="btn ghost" to="/login">Login</Link><Link className="btn primary" to="/register">Register</Link></>}
        </div>
      </header>
      {children}
    </main>
  </div>;
}

function Login({ mode }) {
  const [form, setForm] = useState({ name: "", email: "", password: "" });
  const [error, setError] = useState("");
  const auth = useAuth();
  const navigate = useNavigate();
  const register = mode === "register";
  async function submit(e) {
    e.preventDefault();
    setError("");
    try {
      const url = register ? "/auth/register" : "/auth/login";
      const payload = register ? form : { email: form.email, password: form.password };
      const { data } = await api.post(url, payload);
      auth.login(data);
      navigate("/");
    } catch (err) {
      setError(err.response?.data?.message || "Something went wrong");
    }
  }
  return <Shell><section className="auth-card">
    <h1>{register ? "Create your account" : "Welcome back"}</h1>
    <p>Ask questions, write answers, join chat rooms, and publish blog posts.</p>
    <form onSubmit={submit} className="form">
      {register && <input value={form.name} onChange={e => setForm({ ...form, name: e.target.value })} placeholder="Full name" required />}
      <input value={form.email} onChange={e => setForm({ ...form, email: e.target.value })} placeholder="Email" type="email" required />
      <input value={form.password} onChange={e => setForm({ ...form, password: e.target.value })} placeholder="Password" type="password" required />
      {error && <p className="error">{error}</p>}
      <button className="btn primary">{register ? "Register" : "Login"}</button>
    </form>
    <Link to={register ? "/login" : "/register"}>{register ? "Already have an account?" : "Need a new account?"}</Link>
  </section></Shell>;
}

function HomePage() {
  const [questions, setQuestions] = useState([]);
  const [tags, setTags] = useState([]);
  const [composer, setComposer] = useState({ title: "", body: "", tags: "" });
  const [composerOpen, setComposerOpen] = useState(false);
  const [composerMessage, setComposerMessage] = useState("");
  const { user } = useAuth();
  const navigate = useNavigate();
  async function loadHome() {
    const params = new URLSearchParams(location.search);
    api.get("/questions", { params: { search: params.get("search") || "" } }).then(async r => {
      const withAnswers = await Promise.all(r.data.map(async question => {
        const answers = await api.get(`/questions/${question.id}/answers`).then(result => result.data).catch(() => []);
        return { ...question, answerPreview: answers[0]?.body || "" };
      }));
      setQuestions(withAnswers);
    });
    api.get("/tags/trending").then(r => setTags(r.data));
  }
  useEffect(() => {
    loadHome();
  }, []);
  async function suggestHomeTags() {
    if (!composer.title && !composer.body) {
      setComposerMessage("Write a title or description first");
      return;
    }
    const { data } = await api.post("/ai/tags", { text: `${composer.title} ${composer.body}` });
    setComposer({ ...composer, tags: data.tags.join(", ") });
    setComposerMessage("AI tags added");
  }
  async function postHomeQuestion(e) {
    e.preventDefault();
    if (!user) {
      navigate("/login");
      return;
    }
    const payload = {
      title: composer.title,
      body: composer.body,
      tags: composer.tags.split(",").map(tag => tag.trim()).filter(Boolean)
    };
    await api.post("/questions", payload);
    setComposer({ title: "", body: "", tags: "" });
    setComposerOpen(false);
    setComposerMessage("Question posted");
    loadHome();
  }
  return <Shell><div className="page-grid">
    <section>
      <div className="page-head"><div><h1>Newest Questions</h1><p>Find answers from developers and AI suggestions.</p></div><Link className="btn primary" to="/ask">Ask Question</Link></div>
      <div className="home-composer">
        <button className="composer-trigger" onClick={() => setComposerOpen(!composerOpen)}><PenLine size={18}/>{composerOpen ? "Close quick question" : "Ask a quick question"}</button>
        {composerOpen && <form onSubmit={postHomeQuestion} className="form wide">
          <input placeholder="Question title" value={composer.title} onChange={e => setComposer({ ...composer, title: e.target.value })} required />
          <textarea placeholder="What are you trying to solve?" rows="5" value={composer.body} onChange={e => setComposer({ ...composer, body: e.target.value })} required />
          <input placeholder="Tags comma separated" value={composer.tags} onChange={e => setComposer({ ...composer, tags: e.target.value })} />
          <div className="actions"><button type="button" onClick={suggestHomeTags} className="btn ghost"><Sparkles size={16}/>Suggest Tags</button><button className="btn primary">{user ? "Post Question" : "Login to Post"}</button></div>
        </form>}
        {composerMessage && <p className="composer-message">{composerMessage}</p>}
      </div>
      <div className="question-list">{questions.map(q => <QuestionCard key={q.id} q={q}/>)}</div>
    </section>
    <aside className="right-panel">
      <h3><Tags size={18}/> Trending Tags</h3>
      <div className="tag-cloud">{tags.map(t => <span key={t.id}>{t.name}</span>)}</div>
    </aside>
  </div></Shell>;
}

function QuestionCard({ q }) {
  return <Link className="question-card" to={`/questions/${q.id}`}>
    <div className="votes"><strong>{q.score}</strong><span>votes</span><strong>{q.views}</strong><span>views</span></div>
    <div>
      <h2>{q.title}</h2>
      <p>{q.body}</p>
      {q.answerPreview && <div className="answer-preview"><strong><Bot size={16}/>AI Answer</strong><p>{q.answerPreview}</p></div>}
      <div className="meta">{q.tags?.map(t => <span key={t.id}>{t.name}</span>)}<small>asked by {q.author?.name}</small></div>
    </div>
  </Link>;
}

function AskPage() {
  const [form, setForm] = useState({ title: "", body: "", tags: "" });
  const [ai, setAi] = useState(null);
  const navigate = useNavigate();
  async function suggest() {
    const { data } = await api.post("/ai/answer", { title: form.title, body: form.body, tags: [] });
    setAi(data);
    setForm({ ...form, tags: data.tags.join(", ") });
  }
  async function submit(e) {
    e.preventDefault();
    const tags = form.tags.split(",").map(x => x.trim()).filter(Boolean);
    const { data } = await api.post("/questions", { ...form, tags });
    navigate(`/questions/${data.id}`);
  }
  return <Shell><section className="editor">
    <h1>Ask AI</h1>
    <form onSubmit={submit} className="form wide">
      <input placeholder="Question title" value={form.title} onChange={e => setForm({ ...form, title: e.target.value })} required />
      <textarea placeholder="Explain your problem" rows="10" value={form.body} onChange={e => setForm({ ...form, body: e.target.value })} required />
      <input placeholder="Tags comma separated" value={form.tags} onChange={e => setForm({ ...form, tags: e.target.value })} />
      <div className="actions"><button type="button" onClick={suggest} className="btn ghost"><Sparkles size={16}/>AI Suggest</button><button className="btn primary">Publish Question</button></div>
    </form>
    {ai && <div className="ai-box"><h3>AI Suggested Answer</h3><p>{ai.answer}</p><h3>Summary</h3><p>{ai.summary}</p></div>}
  </section></Shell>;
}

function QuestionDetails() {
  const { id } = useParams();
  const [q, setQ] = useState(null);
  const [answers, setAnswers] = useState([]);
  const [body, setBody] = useState("");
  async function load() {
    api.get(`/questions/${id}`).then(r => setQ(r.data));
    api.get(`/questions/${id}/answers`).then(r => setAnswers(r.data));
  }
  useEffect(() => { load(); }, [id]);
  async function post(e) {
    e.preventDefault();
    await api.post(`/questions/${id}/answers`, { body });
    setBody("");
    load();
  }
  if (!q) return <Shell><div className="empty">Loading</div></Shell>;
  return <Shell><section className="detail">
    <h1>{q.title}</h1>
    <div className="content-block">{q.body}</div>
    <div className="meta">{q.tags?.map(t => <span key={t.id}>{t.name}</span>)}<small>{q.sentiment} sentiment</small></div>
    <h2>{answers.length} Answers</h2>
    {answers.map(a => <div className="answer" key={a.id}><p>{a.body}</p><small>answered by {a.author?.name}</small></div>)}
    <form onSubmit={post} className="form wide"><textarea value={body} onChange={e => setBody(e.target.value)} rows="6" placeholder="Write your answer" required/><button className="btn primary">Post Answer</button></form>
  </section></Shell>;
}

function AiPage() {
  const [text, setText] = useState("");
  const [result, setResult] = useState(null);
  async function run() {
    const { data } = await api.post("/ai/answer", { title: text, body: text, tags: [] });
    setResult(data);
  }
  return <Shell><section className="editor">
    <h1>AI Answer Assistant</h1>
    <textarea rows="8" value={text} onChange={e => setText(e.target.value)} placeholder="Paste your question or draft answer"/>
    <button onClick={run} className="btn primary"><Bot size={16}/>Generate Help</button>
    {result && <div className="ai-box"><h3>Suggested Answer</h3><p>{result.answer}</p><h3>Predicted Tags</h3><div className="tag-cloud">{result.tags.map(t => <span key={t}>{t}</span>)}</div></div>}
  </section></Shell>;
}

function BlogPage() {
  const categories = ["Everything", "Productivity", "AI/ML", "Open Source", "Business Hub", "Company", "Releases", "Podcast", "Newsletter"];
  const [active, setActive] = useState("Everything");
  const [posts, setPosts] = useState([]);
  useEffect(() => { api.get("/blog", { params: { category: active } }).then(r => setPosts(r.data)); }, [active]);
  return <Shell><div className="blog-layout">
    <aside className="blog-rail">{categories.map(c => <button key={c} onClick={() => setActive(c)} className={active === c ? "active" : ""}><FolderOpen size={18}/>{c}</button>)}</aside>
    <section className="blog-feed">
      <div className="page-head"><div><h1>The DoConnect Blog</h1><p>Community articles, engineering notes, and AI learning posts.</p></div><Link className="btn primary" to="/blog/new">Write Blog</Link></div>
      {posts.map(post => <Link className="blog-card" to={`/blog/${post.id}`} key={post.id}>
        <div className="blog-text"><strong><CalendarDays size={16}/>{new Date(post.createdAt).toLocaleDateString()}</strong><h2>{post.title}</h2><p>{post.summary}</p><b>{post.author?.name}</b><span><MessageSquare size={16}/>{post.commentCount} comments</span></div>
        {post.imageUrl && <img src={post.imageUrl} alt=""/>}
      </Link>)}
    </section>
  </div></Shell>;
}

function BlogEditor() {
  const [form, setForm] = useState({ title: "", summary: "", content: "", category: "AI/ML", imageUrl: "" });
  const navigate = useNavigate();
  async function submit(e) {
    e.preventDefault();
    const { data } = await api.post("/blog", form);
    navigate(`/blog/${data.id}`);
  }
  return <Shell><section className="editor"><h1>Write Blog</h1><form onSubmit={submit} className="form wide">
    {Object.keys(form).map(key => key === "content" ? <textarea key={key} rows="10" placeholder={key} value={form[key]} onChange={e => setForm({ ...form, [key]: e.target.value })}/> : <input key={key} placeholder={key} value={form[key]} onChange={e => setForm({ ...form, [key]: e.target.value })}/>)}
    <button className="btn primary">Publish Blog</button>
  </form></section></Shell>;
}

function BlogDetails() {
  const { id } = useParams();
  const [post, setPost] = useState(null);
  const [comments, setComments] = useState([]);
  const [body, setBody] = useState("");
  async function load() {
    api.get(`/blog/${id}`).then(r => setPost(r.data));
    api.get(`/blog/${id}/comments`).then(r => setComments(r.data));
  }
  useEffect(() => { load(); }, [id]);
  async function submit(e) {
    e.preventDefault();
    await api.post(`/blog/${id}/comments`, { body });
    setBody("");
    load();
  }
  if (!post) return <Shell><div className="empty">Loading</div></Shell>;
  return <Shell><article className="article"><h1>{post.title}</h1><p>{post.summary}</p>{post.imageUrl && <img src={post.imageUrl}/>}<div className="content-block">{post.content}</div><h2>Comments</h2>{comments.map(c => <div className="answer" key={c.id}>{c.body}</div>)}<form className="form wide" onSubmit={submit}><textarea rows="4" value={body} onChange={e => setBody(e.target.value)} placeholder="Add a comment"/><button className="btn primary">Comment</button></form></article></Shell>;
}

function ChatPage() {
  const [rooms, setRooms] = useState([]);
  const [active, setActive] = useState(null);
  const [messages, setMessages] = useState([]);
  const [body, setBody] = useState("");
  useEffect(() => { api.get("/chat/rooms").then(r => { setRooms(r.data); setActive(r.data[0]); }); }, []);
  useEffect(() => { if (active) api.get(`/chat/rooms/${active.id}/messages`).then(r => setMessages(r.data)); }, [active]);
  async function send(e) {
    e.preventDefault();
    await api.post("/chat/messages", { roomId: active.id, body });
    setBody("");
    const { data } = await api.get(`/chat/rooms/${active.id}/messages`);
    setMessages(data);
  }
  return <Shell><div className="chat"><aside>{rooms.map(r => <button key={r.id} onClick={() => setActive(r)} className={active?.id === r.id ? "active" : ""}>{r.name}</button>)}</aside><section><h1>{active?.name || "Chat"}</h1><div className="messages">{messages.map(m => <div className="message" key={m.id}><b>{m.sender?.name}</b><p>{m.body}</p></div>)}</div>{active && <form onSubmit={send} className="chat-form"><input value={body} onChange={e => setBody(e.target.value)} placeholder="Type message"/><button className="btn primary">Send</button></form>}</section></div></Shell>;
}

function AnalyticsPage() {
  const [data, setData] = useState(null);
  useEffect(() => { api.get("/admin/analytics").then(r => setData(r.data)).catch(() => setData({ error: "Admin or moderator access required" })); }, []);
  return <Shell><section><h1>Analytics Dashboard</h1>{data?.error ? <p className="error">{data.error}</p> : <div className="stats">{data && Object.entries(data).filter(([k]) => k !== "tags").map(([k, v]) => <div key={k}><b>{v}</b><span>{k}</span></div>)}</div>}</section></Shell>;
}

function App() {
  return <BrowserRouter><AuthProvider><Routes>
    <Route path="/" element={<HomePage/>}/>
    <Route path="/login" element={<Login/>}/>
    <Route path="/register" element={<Login mode="register"/>}/>
    <Route path="/ask" element={<Protected><AskPage/></Protected>}/>
    <Route path="/questions/:id" element={<QuestionDetails/>}/>
    <Route path="/ai" element={<AiPage/>}/>
    <Route path="/blog" element={<BlogPage/>}/>
    <Route path="/blog/new" element={<Protected><BlogEditor/></Protected>}/>
    <Route path="/blog/:id" element={<BlogDetails/>}/>
    <Route path="/chat" element={<Protected><ChatPage/></Protected>}/>
    <Route path="/analytics" element={<Protected roles={["ADMIN", "MODERATOR"]}><AnalyticsPage/></Protected>}/>
  </Routes></AuthProvider></BrowserRouter>;
}

createRoot(document.getElementById("root")).render(<App/>);
