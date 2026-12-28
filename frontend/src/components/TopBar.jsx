import { useEffect, useState } from 'react'
import { Bell, Moon, Sun } from 'lucide-react'
import { api } from '../services/api'

export default function TopBar() {
  const [items, setItems] = useState([])
  const [open, setOpen] = useState(false)
  const [theme, setTheme] = useState(() => localStorage.getItem('theme') || 'light')
  const unread = items.filter((n) => !n.seen).length

  useEffect(() => {
    document.documentElement.dataset.theme = theme
    localStorage.setItem('theme', theme)
  }, [theme])

  useEffect(() => {
    const load = () => api.get('/notifications').then(setItems).catch(() => {})
    load()
    const timer = setInterval(load, 15000)
    return () => clearInterval(timer)
  }, [])

  const toggle = () => {
    if (open) setItems((list) => list.map((n) => ({ ...n, seen: true })))
    else if (unread) api.post('/notifications/read').catch(() => {})
    setOpen(!open)
  }

  return (
    <div className="topbar">
      <button type="button" className="round" aria-label="Toggle theme" onClick={() => setTheme(theme === 'light' ? 'dark' : 'light')}>
        {theme === 'light' ? <Moon size={18} /> : <Sun size={18} />}
      </button>
      <button type="button" className="round" aria-label={`Notifications, ${unread} unread`} onClick={toggle}>
        <Bell size={18} />{unread > 0 && <span className="count">{unread}</span>}
      </button>
      {open && (
        <div className="tray">
          {items.length === 0 && <p>No notifications yet</p>}
          {items.map((n) => (
            <p key={n.id} className={n.seen ? '' : 'new'}>
              {n.message}<small>{new Date(n.createdAt).toLocaleString()}</small>
            </p>
          ))}
        </div>
      )}
    </div>
  )
}
