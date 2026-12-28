import { CalendarCheck, ClipboardList, Plus, ShieldCheck } from 'lucide-react'

export default function AuthLayout({ title, subtitle, children }) {
  return (
    <div className="auth">
      <section className="auth-hero">
        <div className="brand"><span className="logo"><Plus size={18} strokeWidth={3.5} /></span>MediCore</div>
        <h1>One hospital,<br />one connected workflow.</h1>
        <ul>
          <li><CalendarCheck size={20} /> Book a doctor in under a minute</li>
          <li><ClipboardList size={20} /> Prescriptions and history in one place</li>
          <li><ShieldCheck size={20} /> Separate, secure portals for every role</li>
        </ul>
      </section>
      <section className="auth-panel">
        <div className="auth-box">
          <h2>{title}</h2>
          <p className="muted">{subtitle}</p>
          {children}
        </div>
      </section>
    </div>
  )
}
