import { useEffect, useRef } from 'react'
import { Inbox, X } from 'lucide-react'
import { initials } from '../utils/format'

export const PageHeader = ({ title, subtitle, children }) => (
  <header className="page-header">
    <div>
      <h1>{title}</h1>
      {subtitle && <p>{subtitle}</p>}
    </div>
    {children && <div className="actions">{children}</div>}
  </header>
)

export const Card = ({ title, action, children, className = '' }) => (
  <section className={`card ${className}`}>
    {title && (
      <div className="card-head">
        <h2>{title}</h2>
        {action}
      </div>
    )}
    {children}
  </section>
)

export const Stat = ({ label, value, icon: Icon }) => (
  <div className="stat">
    {Icon && <span className="stat-icon"><Icon size={20} /></span>}
    <div>
      <strong>{value}</strong>
      <span>{label}</span>
    </div>
  </div>
)

export const Badge = ({ value }) => (
  <span className={`badge badge-${value.toLowerCase()}`}>{value.replace('_', ' ').toLowerCase()}</span>
)

export const Avatar = ({ name }) => <span className="avatar" aria-hidden="true">{initials(name)}</span>

export const Field = ({ label, children }) => (
  <label className="field">
    <span>{label}</span>
    {children}
  </label>
)

export const Tabs = ({ options, value, onChange }) => (
  <div className="tabs">
    {options.map((o) => (
      <button key={o} type="button" className={o === value ? 'active' : ''} onClick={() => onChange(o)}>{o}</button>
    ))}
  </div>
)

export const Spinner = () => <div className="spinner" role="status" aria-label="Loading" />

export const Empty = ({ text }) => (
  <div className="empty"><Inbox size={28} /><p>{text}</p></div>
)

/** Renders loading, error and empty states so pages only describe the happy path. */
export function Loader({ query, empty, children }) {
  if (query.loading) return <Spinner />
  if (query.error) return <div className="alert">{query.error}</div>
  if (!query.data) return null
  if (empty && query.data.length === 0) return <Empty text={empty} />
  return children(query.data)
}

export const Table = ({ columns, children }) => (
  <div className="table-wrap">
    <table>
      <thead><tr>{columns.map((c) => <th key={c}>{c}</th>)}</tr></thead>
      <tbody>{children}</tbody>
    </table>
  </div>
)

export function Modal({ title, onClose, children, wide }) {
  const ref = useRef(null)
  // The native dialog gives focus trapping and Escape handling.
  useEffect(() => { ref.current.showModal() }, [])
  return (
    <dialog ref={ref} className={`modal ${wide ? 'modal-wide' : ''}`} onClose={onClose}>
      <div className="card-head">
        <h2>{title}</h2>
        <button type="button" className="icon-btn" onClick={onClose} aria-label="Close"><X size={18} /></button>
      </div>
      {children}
    </dialog>
  )
}
