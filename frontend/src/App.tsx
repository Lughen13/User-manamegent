import { useEffect, useState } from 'react';
import { BrowserRouter, Link, NavLink, Route, Routes, useParams } from 'react-router-dom';
import { ArrowLeft, ArrowRight, Compass, Home, LogIn, LogOut, Menu, MessageCircle, Moon, Search, Sun, X, ArrowBigUp } from 'lucide-react';
import { auth, initAuth, request } from './services';
import type { Community, Post, Comment } from './services';

type Page<T> = { content: T[]; totalElements: number; totalPages: number; number: number; size: number };
type Summary = Post & { score: number; commentCount: number };
type Remote<T> = { data: T | null; loading: boolean; error: string };

function useRemote<T>(url: string | null): Remote<T> {
  const [state, setState] = useState<Remote<T>>({ data: null, loading: true, error: '' });
  useEffect(() => {
    let active = true;
    if (!url) { setState({ data: null, loading: false, error: '' }); return () => { active = false; }; }
    setState({ data: null, loading: true, error: '' });
    request<T>(url).then(data => {
      if (active) setState({ data, loading: false, error: '' });
    }).catch(e => {
      if (active) setState({ data: null, loading: false, error: String(e.message || e) });
    });
    return () => { active = false; };
  }, [url]);
  return state;
}

function Notice({ children, error = false }: { children: React.ReactNode; error?: boolean }) {
  return <div className={error ? 'notice error' : 'notice'}>{children}</div>;
}

function formatDate(value?: string) {
  if (!value) return '—';
  const d = new Date(value);
  return Number.isNaN(d.getTime()) ? '—' : d.toLocaleDateString('it-IT');
}

function CommunityCard({ c }: { c: Community }) {
  return <Link className="community-card" to={`/communities/${c.id}`}>
    <span className="avatar">{c.name?.charAt(0).toUpperCase() || '?'}</span>
    <div><strong>t/{c.name}</strong><p>{c.description || 'Scopri questa community.'}</p>
      <span className="explore">Apri community <ArrowRight size={15} /></span></div>
  </Link>;
}

function CommunityList({ items, search }: { items: Community[]; search: string }) {
  const filtered = items.filter(c => `${c.name} ${c.description || ''}`.toLowerCase().includes(search.toLowerCase()));
  return <section><div className="section-title"><div><span className="overline">ESPLORA</span><h2>Community di Teddit</h2></div><span className="count">{filtered.length} community</span></div>
    {filtered.length ? <div className="cards">{filtered.map(c => <CommunityCard key={c.id} c={c} />)}</div> : <Notice>Nessuna community trovata.</Notice>}
  </section>;
}

function PostCard({ post, communities, summary }: { post: Post; communities: Community[]; summary?: Summary }) {
  const c = communities.find(x => x.id === post.communityId);
  return <article className="post" style={{ marginBottom: 16 }}>
    <div className="post-meta"><span className="mini-avatar">t</span>
      <Link to={`/communities/${post.communityId}`}>t/{c?.name || `Community ${post.communityId}`}</Link>
      <span>·</span><span>{formatDate(post.createdAt)}</span><span>· Utente #{post.userId}</span>
    </div>
    <h2><Link to={`/posts/${post.id}`}>{post.title}</Link></h2>
    <p>{post.content}</p>
    <div className="post-actions">
      {summary && <><ArrowBigUp size={19} /><span>{summary.score} punti</span><span>·</span><MessageCircle size={19} /><span>{summary.commentCount} commenti</span><span>·</span></>}
      <Link className="subtle-link" to={`/posts/${post.id}`}>Apri discussione <ArrowRight size={15} /></Link>
    </div>
  </article>;
}

function Pager({ data, page, setPage }: { data: Page<unknown>; page: number; setPage: (page: number) => void }) {
  if (data.totalPages <= 1) return null;
  return <nav aria-label="Paginazione" style={{ display: 'flex', alignItems: 'center', gap: 14, margin: '24px 0' }}>
    <button type="button" className="btn light" disabled={page <= 0} onClick={() => setPage(Math.max(0, page - 1))}><ArrowLeft size={16} /> Indietro</button>
    <span>Pagina {data.number + 1} di {data.totalPages}</span>
    <button type="button" className="btn coral" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Avanti <ArrowRight size={16} /></button>
  </nav>;
}

function Feed({ communities, communityId }: { communities: Community[]; communityId?: number }) {
  const [page, setPage] = useState(0);
  const general = communityId === undefined;
  // Il backend offre summaries per il feed generale; quello di community usa ancora Post.
  const url = general ? `/posts/summaries?page=${page}&size=10` : `/communities/${communityId}/posts?page=${page}&size=10`;
  const { data, loading, error } = useRemote<Page<Post | Summary>>(url);
  return <section>
    <div className="section-title"><div><span className="overline">ULTIME DISCUSSIONI</span><h2>{general ? 'Feed dei post' : 'Post della community'}</h2></div><span className="count">{data?.totalElements ?? '—'} post</span></div>
    {loading && <Notice>Caricamento post...</Notice>}
    {error && <Notice error>{error}</Notice>}
    {!loading && !error && data?.content.length === 0 && <Notice>Non ci sono ancora post in questa sezione.</Notice>}
    {data?.content.map(post => <PostCard key={post.id} post={post} communities={communities} summary={'score' in post ? post as Summary : undefined} />)}
    {data && <Pager data={data} page={page} setPage={setPage} />}
  </section>;
}

function HomePage({ communities, search }: { communities: Community[]; search: string }) {
  return <>
    <section className="hero"><span className="hero-label">UNO SPAZIO PER OGNI PASSIONE</span>
      <h1>Le idee migliori nascono <em>insieme.</em></h1>
      <p>Scopri community, condividi idee e trova persone con i tuoi stessi interessi.</p>
      <Link className="cta" to="/communities">Esplora le community <ArrowRight size={18} /></Link>
      <div className="hero-art" aria-hidden="true"><div className="orb one" /><div className="orb two" /><div className="orb three" /></div>
    </section>
    <Feed communities={communities} />
    <CommunityList items={communities} search={search} />
  </>;
}

function CommunityPage({ communities }: { communities: Community[] }) {
  const { id } = useParams<{ id: string }>();
  const valid = !!id && /^\d+$/.test(id) && Number(id) > 0;
  const { data, loading, error } = useRemote<Community>(valid ? `/communities/${id}` : null);
  if (!valid) return <Notice error>ID community non valido.</Notice>;
  if (loading) return <Notice>Caricamento community...</Notice>;
  if (error || !data) return <Notice error>{error || 'Community non trovata.'} <Link to="/communities">Torna alle community</Link></Notice>;
  return <>
    <Link className="back" to="/communities"><ArrowLeft size={16} /> Tutte le community</Link>
    <section className="community-banner"><div className="banner-pattern" />
      <div className="community-heading"><span className="avatar big">{data.name.charAt(0).toUpperCase()}</span>
        <div><span className="overline">COMMUNITY</span><h1>t/{data.name}</h1><p>{data.description || 'Una community Teddit.'}</p></div>
      </div>
    </section>
    <div className="stats"><div><strong>#{data.id}</strong><span>ID community</span></div><div><strong>{formatDate(data.createdAt)}</strong><span>Creata il</span></div></div>
    <Feed key={data.id} communities={communities} communityId={data.id} />
  </>;
}

function PostPage() {
  const { id } = useParams<{ id: string }>();
  const valid = !!id && /^\d+$/.test(id) && Number(id) > 0;
  const post = useRemote<Post>(valid ? `/posts/${id}` : null);
  const comments = useRemote<Comment[]>(valid ? `/posts/${id}/comments` : null);
  if (!valid) return <Notice error>ID post non valido.</Notice>;
  if (post.loading) return <Notice>Caricamento post...</Notice>;
  if (post.error || !post.data) return <Notice error>{post.error || 'Post non trovato.'} <Link to="/">Torna alla home</Link></Notice>;
  const data = post.data;
  return <>
    <Link className="back" to="/"><ArrowLeft size={16} /> Home</Link>
    <article className="post"><div className="post-meta"><span className="mini-avatar">t</span>
      <Link to={`/communities/${data.communityId}`}>Community #{data.communityId}</Link><span>·</span><span>{formatDate(data.createdAt)}</span></div>
      <h1>{data.title}</h1><p>{data.content}</p>
      <div className="post-actions"><MessageCircle size={19} /><span>{comments.data?.length ?? '—'} commenti</span></div>
    </article>
    <div className="section-title"><div><span className="overline">CONVERSAZIONE</span><h2>Commenti</h2></div></div>
    {comments.loading ? <Notice>Caricamento commenti...</Notice> : comments.error ? <Notice error>{comments.error}</Notice> : comments.data?.length ? comments.data.map(c =>
      <div className="comment" key={c.id}><div className="comment-meta"><span className="mini-avatar">u</span> Utente #{c.userId}</div><p>{c.content}</p></div>
    ) : <Notice>Nessun commento per questo post.</Notice>}
    <Notice>Per pubblicare o votare occorre ancora collegare il JWT Keycloak all'utente Teddit, senza ID fissi.</Notice>
  </>;
}

function Layout() {
  const communities = useRemote<Community[]>('/communities');
  const [search, setSearch] = useState('');
  const [dark, setDark] = useState(false);
  const [menu, setMenu] = useState(false);
  const [signedIn, setSignedIn] = useState(false);
  useEffect(() => { initAuth().then(() => setSignedIn(Boolean(auth.authenticated))); }, []);
  useEffect(() => { document.documentElement.dataset.theme = dark ? 'dark' : 'light'; }, [dark]);
  const list = communities.data || [];
  return <div className="app">
    <header className="header"><button type="button" className="icon mobile" onClick={() => setMenu(v => !v)} aria-label="Apri menu">{menu ? <X /> : <Menu />}</button>
      <Link className="logo" to="/"><span className="logo-mark">t</span>teddit<span className="accent">.</span></Link>
      <div className="search"><Search size={19} /><input aria-label="Cerca community" placeholder="Cerca community..." value={search} onChange={e => setSearch(e.target.value)} /></div>
      <div className="header-actions"><button type="button" className="icon" onClick={() => setDark(v => !v)} aria-label="Cambia tema">{dark ? <Sun /> : <Moon />}</button>
        {signedIn ? <button type="button" className="btn light" onClick={() => auth.logout({ redirectUri: location.origin })}><LogOut size={17} /> Esci</button> : <button type="button" className="btn coral" onClick={() => auth.login({ redirectUri: location.href })}><LogIn size={17} /> Accedi</button>}
      </div>
    </header>
    <div className="layout"><aside className={`sidebar ${menu ? 'open' : ''}`}><span className="nav-title">MENU</span>
      <NavLink to="/" end onClick={() => setMenu(false)}><Home size={20} /> Home</NavLink>
      <NavLink to="/communities" onClick={() => setMenu(false)}><Compass size={20} /> Esplora community</NavLink>
      <div className="line" /><span className="nav-title">COMMUNITY</span>
      {list.map(c => <Link key={c.id} to={`/communities/${c.id}`} onClick={() => setMenu(false)}><span className="nav-avatar">{c.name.charAt(0).toUpperCase()}</span> t/{c.name}</Link>)}
    </aside>
    <main className="content">{communities.error && <Notice error>{communities.error}</Notice>}
      <Routes>
        <Route path="/" element={<HomePage communities={list} search={search} />} />
        <Route path="/communities" element={<CommunityList items={list} search={search} />} />
        <Route path="/communities/:id" element={<CommunityPage communities={list} />} />
        <Route path="/posts/:id" element={<PostPage />} />
        <Route path="*" element={<Notice error>Pagina non trovata. <Link to="/">Torna alla home</Link></Notice>} />
      </Routes>
    </main>
    <aside className="rightbar"><div className="side-panel"><span className="overline">BENVENUTO</span><h3>La tua community ti aspetta.</h3><p>Scopri nuovi interessi e partecipa alle conversazioni.</p><Link className="btn coral full" to="/communities">Scopri community <ArrowRight size={16} /></Link></div></aside>
    </div>
  </div>;
}

export default function App() { return <BrowserRouter><Layout /></BrowserRouter>; }
