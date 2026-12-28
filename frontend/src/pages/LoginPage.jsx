import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { Field } from '../components/ui'
import AuthLayout from '../components/AuthLayout'

// Matches the backend seed data. Remove this block when APP_SEED_DEMO=false.
const DEMO = [
  ['Patient', 'patient@medicore.demo'],
  ['Doctor', 'doctor@medicore.demo'],
  ['Admin', 'admin@medicore.demo'],
]

export default function LoginPage() {
  const { login } = useAuth()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    setError('')
    try {
      await login(form.email, form.password)
    } catch (err) {
      setError(err.message)
      setBusy(false)
    }
  }

  return (
    <AuthLayout title="Welcome back" subtitle="Sign in to your portal">
      <form onSubmit={submit} className="stack">
        {error && <div className="alert">{error}</div>}
        <Field label="Email">
          <input type="email" required value={form.email} autoComplete="username"
            onChange={(e) => setForm({ ...form, email: e.target.value })} />
        </Field>
        <Field label="Password">
          <input type="password" required value={form.password} autoComplete="current-password"
            onChange={(e) => setForm({ ...form, password: e.target.value })} />
        </Field>
        <button className="btn primary block" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'}</button>
      </form>
      <div className="demo">
        <span>Try a demo account</span>
        {DEMO.map(([label, email]) => (
          <button type="button" key={label} className="btn" onClick={() => setForm({ email, password: 'Demo@1234' })}>
            {label}
          </button>
        ))}
      </div>
      <p className="muted center">New patient? <Link to="/register">Create an account</Link></p>
    </AuthLayout>
  )
}
