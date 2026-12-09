import { useEffect, useState } from 'react'
import { get, post, put, patch, login, logout, hasSession, savedUser } from '../services/api'
import { Icon, Modal, Toast } from '../components/ui'
import '../App.css'
import { Dashboard } from '../features/dashboard/Dashboard'
import { POS } from '../features/pos/POS'
import { Products } from '../features/catalog/Products'
import { Categories } from '../features/catalog/Categories'
import { Inventory } from '../features/inventory/Inventory'
import { Entries } from '../features/entries/Entries'
import { Sales } from '../features/sales/Sales'
import { Cash } from '../features/cash/Cash'
import { Reports } from '../features/reports/Reports'
import { Users } from '../features/users/Users'
import { Containers } from '../features/containers/Containers'

const money = value => new Intl.NumberFormat('es-MX', { style: 'currency', currency: 'MXN' }).format(Number(value || 0))
const dateLabel = value => value ? new Date(value).toLocaleString('es-MX', { dateStyle: 'medium', timeStyle: 'short' }) : '—'
const today = () => new Date().toISOString().slice(0, 10)
const startMonth = () => `${today().slice(0, 8)}01`
const errText = error => error?.message || 'Ocurrió un error al procesar la solicitud.'

const navGroups = [
  { title: 'OPERACIÓN', items: [{ id: 'overview', label: 'Resumen', icon: 'grid' }, { id: 'pos', label: 'Punto de venta', icon: 'cart' }, { id: 'sales', label: 'Ventas', icon: 'receipt' }, { id: 'cash', label: 'Caja', icon: 'cash' }] },
  { title: 'ADMINISTRACIÓN', items: [{ id: 'products', label: 'Productos', icon: 'box' }, { id: 'categories', label: 'Categorías', icon: 'grid' }, { id: 'inventory', label: 'Inventario', icon: 'bars' }, { id: 'entries', label: 'Entradas', icon: 'arrow' }, { id: 'reports', label: 'Reportes', icon: 'chart' }, { id: 'containers', label: 'Envases', icon: 'bottle' }, { id: 'users', label: 'Usuarios', icon: 'users' }] },
]

function Login({ onLogin }) {
  const [form, setForm] = useState({ username: '', password: '' }), [busy, setBusy] = useState(false), [error, setError] = useState('')
  async function submit(e) { e.preventDefault(); setBusy(true); setError(''); try { await onLogin(form) } catch (err) { setError(errText(err)) } finally { setBusy(false) } }
  return <main className="login-screen"><div className="login-art"><div className="login-brand"><span className="brand-symbol">P</span><span>punto<small>de venta</small></span></div><div className="login-art-copy"><h1>Cada venta,<br/>en su lugar.</h1><p>Administra ventas, productos e inventario.</p></div><div className="art-orb orb-one"/><div className="art-orb orb-two"/></div><form className="login-form" onSubmit={submit}><span className="eyebrow">PUNTO DE VENTA</span><h2>Inicia sesión</h2>{error && <div id="login-error" className="form-error" role="alert" aria-live="assertive">{error}</div>}<label>Usuario<input autoComplete="username" aria-invalid={Boolean(error)} aria-describedby={error ? 'login-error' : undefined} value={form.username} onChange={e=>setForm({...form,username:e.target.value})} required placeholder="Nombre de usuario"/></label><label>Contraseña<input autoComplete="current-password" type="password" aria-invalid={Boolean(error)} aria-describedby={error ? 'login-error' : undefined} value={form.password} onChange={e=>setForm({...form,password:e.target.value})} required placeholder="••••••••"/></label><button className="button button-primary button-full" disabled={busy}>{busy ? 'Validando…' : 'Entrar'} <Icon name="arrow" size={18}/></button></form></main>
}

function App() {
  const [authenticated, setAuthenticated] = useState(hasSession()), [user, setUser] = useState(savedUser()), [page, setPage] = useState('overview'), [sidebar, setSidebar] = useState(false)
  const [toast, setToast] = useState(null)
  const notify = (message, type='success') => { setToast({message,type}); window.setTimeout(()=>setToast(null),4200) }
  useEffect(()=>{ const fn=()=>{setAuthenticated(false);setUser(null)}; window.addEventListener('pv:logout',fn); return ()=>window.removeEventListener('pv:logout',fn) },[])
  async function enter(credentials) { const profile = await login(credentials); setUser(profile); setAuthenticated(true); setPage('overview') }
  async function exit() { try { await logout() } finally { setAuthenticated(false); setUser(null) } }
  if (!authenticated) return <Login onLogin={enter}/> 
  const admin = user?.rol === 'ADMINISTRADOR'
  const pages = admin ? navGroups : [{ title: 'OPERACIÓN', items: [...navGroups[0].items.filter(item => item.id !== 'sales'), { id: 'sales', label: 'Mis ventas', icon: 'receipt' }, { id: 'containers', label: 'Envases', icon: 'bottle' }] }]
  const title = [...pages.flatMap(g=>g.items)].find(i=>i.id===page)?.label || 'Resumen'
  const pick = (id) => { setPage(id); setSidebar(false) }
  return <div className="app-shell"><aside className={`sidebar ${sidebar?'sidebar-open':''}`}><div className="brand"><span className="brand-symbol">P</span><span className="brand-name">punto<small>de venta</small></span></div><nav>{pages.map(group=><div className="nav-group" key={group.title}><span className="nav-label">{group.title}</span>{group.items.map(item=><button key={item.id} className={`nav-item ${page===item.id?'active':''}`} onClick={()=>pick(item.id)}><Icon name={item.icon}/><span>{item.label}</span></button>)}</div>)}</nav><div className="sidebar-bottom"><button className="profile" onClick={exit}><span className="avatar">{(user?.nombre||'U').slice(0,1).toUpperCase()}</span><span className="profile-info"><b>{user?.nombre||user?.username||'Usuario'}</b><small>{user?.rol==='ADMINISTRADOR'?'Administrador':'Empleado'}</small></span><Icon name="logout" size={18}/></button></div></aside><div className="main-wrap"><header className="topbar"><button className="mobile-menu icon-button" onClick={()=>setSidebar(!sidebar)}><Icon name="menu"/></button><div className="breadcrumb"><strong>{title}</strong></div><div className="top-actions"><span className="top-date">{new Date().toLocaleDateString('es-MX',{weekday:'short',day:'numeric',month:'short'})}</span><span className="top-avatar">{(user?.nombre||'U').slice(0,1).toUpperCase()}</span></div></header><main className="content"><Page page={page} user={user} notify={notify} onNavigate={pick}/><footer className="footer"><span>© {new Date().getFullYear()} Punto de venta</span></footer></main></div><Toast message={toast?.message} type={toast?.type} onClose={()=>setToast(null)}/></div>
}

function Page({page,user,notify,onNavigate}) {
 switch(page) {
  case 'pos': return <POS user={user} notify={notify}/>
  case 'products': return <Products notify={notify}/>
  case 'categories': return <Categories notify={notify}/>
  case 'inventory': return <Inventory notify={notify}/>
  case 'entries': return <Entries user={user} notify={notify}/>
  case 'sales': return <Sales notify={notify} user={user}/>
  case 'cash': return <Cash notify={notify} user={user}/>
  case 'reports': return <Reports notify={notify}/>
  case 'users': return <Users notify={notify}/>
  case 'containers': return <Containers notify={notify} user={user}/>
  default: return <Dashboard onNavigate={onNavigate} user={user}/>
 }
}


export default App



