import { useState } from 'react'
import { NavLink, Navigate, Route, Routes, useLocation } from 'react-router-dom'
import { LogOut, Menu, Plus } from 'lucide-react'
import { useAuth } from '../context/AuthContext'
import { Avatar } from './ui'
import TopBar from './TopBar'

/** Shared layout for all portals. pages: [{ path, label, icon, element }] */
export default function AppShell({ portal, pages }) {
  const { user, logout } = useAuth()
  const [open, setOpen] = useState(false)
  const base = `/${user.role.toLowerCase()}`
  const location = useLocation()

  return (
    <div className="shell" data-role={user.role}>
      <aside className={`sidebar ${open ? 'open' : ''}`}>
        <div className="brand"><span className="logo"><Plus size={18} strokeWidth={3.5} /></span>MediCore</div>
        <p className="portal-name">{portal}</p>
        <nav>
          {pages.map(({ path, label, icon: Icon }) => (
            <NavLink key={path} to={path ? `${base}/${path}` : base} end onClick={() => setOpen(false)}>
              <Icon size={18} /> {label}
            </NavLink>
          ))}
        </nav>
        <div className="me">
          <Avatar name={user.name} />
          <div><strong>{user.name}</strong><span>{user.email}</span></div>
          <button type="button" className="icon-btn" onClick={logout} aria-label="Sign out" title="Sign out">
            <LogOut size={18} />
          </button>
        </div>
      </aside>
      {open && <div className="scrim" onClick={() => setOpen(false)} />}
      <div className="content">
        <button type="button" className="menu-btn" onClick={() => setOpen(true)}><Menu size={18} /> Menu</button>
        <TopBar />
        <main key={location.pathname}>
          <Routes>
            {pages.map((p) => <Route key={p.path} path={p.path} element={p.element} />)}
            <Route path="*" element={<Navigate to={base} replace />} />
          </Routes>
        </main>
      </div>
    </div>
  )
}
