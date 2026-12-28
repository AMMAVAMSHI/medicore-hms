import { useState } from 'react'
import { Link } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'
import { Field } from '../components/ui'
import AuthLayout from '../components/AuthLayout'

const FIELDS = [
  ['name', 'Full name', 'text', { required: true }],
  ['email', 'Email', 'email', { required: true }],
  ['phone', 'Phone', 'tel', {}],
  ['password', 'Password (8+ characters)', 'password', { required: true, minLength: 8, autoComplete: 'new-password' }],
]

export default function RegisterPage() {
  const { register } = useAuth()
  const [form, setForm] = useState({ name: '', email: '', phone: '', password: '' })
  const [error, setError] = useState('')

  const submit = async (e) => {
    e.preventDefault()
    setError('')
    await register(form).catch((err) => setError(err.message))
  }

  return (
    <AuthLayout title="Create your account" subtitle="Patient registration">
      <form onSubmit={submit} className="stack">
        {error && <div className="alert">{error}</div>}
        {FIELDS.map(([key, label, type, props]) => (
          <Field label={label} key={key}>
            <input type={type} value={form[key]} {...props}
              onChange={(e) => setForm({ ...form, [key]: e.target.value })} />
          </Field>
        ))}
        <button className="btn primary block">Register</button>
      </form>
      <p className="muted center">Already registered? <Link to="/login">Sign in</Link></p>
    </AuthLayout>
  )
}
