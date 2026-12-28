import { useState } from 'react'
import { api } from '../services/api'
import { useApi } from '../utils/useApi'
import { useAction } from '../context/ToastContext'
import { Avatar, Badge, Card, Field, Loader, Modal, PageHeader, Table } from '../components/ui'
import { money } from '../utils/format'

const BLANK = { name: '', email: '', password: '', phone: '', departmentId: '', specialization: '', experienceYears: 0, fee: 500, bio: '' }

export default function Doctors() {
  const query = useApi('/admin/doctors')
  const departments = useApi('/departments')
  const run = useAction()
  const [editing, setEditing] = useState(null)

  const toggle = async (d) => {
    if (d.active && !window.confirm(`Deactivate ${d.name}? They will not be able to sign in or be booked.`)) return
    await run(() => api.patch(`/admin/doctors/${d.id}/active?value=${!d.active}`), d.active ? 'Doctor deactivated' : 'Doctor reactivated')
    query.reload()
  }

  return (
    <>
      <PageHeader title="Doctors" subtitle="Add, edit or deactivate doctors.">
        <button type="button" className="btn primary" onClick={() => setEditing(BLANK)}>Add doctor</button>
      </PageHeader>
      <Card>
        <Loader query={query} empty="No doctors yet.">
          {(list) => (
            <Table columns={['Doctor', 'Department', 'Experience', 'Fee', 'Status', '']}>
              {list.map((d) => (
                <tr key={d.id}>
                  <td><div className="row"><Avatar name={d.name} /><div><strong>{d.name}</strong><span>{d.email}</span></div></div></td>
                  <td>{d.department}<span>{d.specialization}</span></td>
                  <td>{d.experienceYears} yrs</td>
                  <td>{money(d.fee)}</td>
                  <td><Badge value={d.active ? 'ACTIVE' : 'INACTIVE'} /></td>
                  <td className="row-actions">
                    <button type="button" className="btn sm" onClick={() => setEditing(d)}>Edit</button>
                    <button type="button" className={`btn sm ${d.active ? 'danger' : ''}`} onClick={() => toggle(d)}>
                      {d.active ? 'Deactivate' : 'Activate'}
                    </button>
                  </td>
                </tr>
              ))}
            </Table>
          )}
        </Loader>
      </Card>
      {editing && <DoctorForm doctor={editing} departments={departments.data ?? []}
        onClose={() => setEditing(null)} onSaved={query.reload} />}
    </>
  )
}

function DoctorForm({ doctor, departments, onClose, onSaved }) {
  const run = useAction()
  const [form, setForm] = useState({ ...BLANK, ...doctor, password: '' })

  const input = (key, label, props = {}) => (
    <Field label={label}>
      <input value={form[key] ?? ''} {...props} onChange={(e) => setForm({ ...form, [key]: e.target.value })} />
    </Field>
  )

  const submit = async (e) => {
    e.preventDefault()
    const ok = await run(() => doctor.id ? api.put(`/admin/doctors/${doctor.id}`, form) : api.post('/admin/doctors', form), 'Doctor saved')
    if (ok) {
      onSaved()
      onClose()
    }
  }

  return (
    <Modal title={doctor.id ? 'Edit doctor' : 'Add doctor'} onClose={onClose} wide>
      <form className="form-grid" onSubmit={submit}>
        {input('name', 'Full name', { required: true })}
        {input('email', 'Email', { type: 'email', required: true })}
        {input('password', doctor.id ? 'New password (optional)' : 'Temporary password', { type: 'password', minLength: 8, required: !doctor.id, autoComplete: 'new-password' })}
        {input('phone', 'Phone', { type: 'tel' })}
        <Field label="Department">
          <select required value={form.departmentId} onChange={(e) => setForm({ ...form, departmentId: e.target.value })}>
            <option value="">Choose…</option>
            {departments.map((d) => <option key={d.id} value={d.id}>{d.name}</option>)}
          </select>
        </Field>
        {input('specialization', 'Specialization', { required: true })}
        {input('experienceYears', 'Years of experience', { type: 'number', min: 0, required: true })}
        {input('fee', 'Consultation fee (₹)', { type: 'number', min: 0, required: true })}
        <div className="span-2">{input('bio', 'Short bio', { maxLength: 1000 })}</div>
        <button className="btn primary block span-2">Save doctor</button>
      </form>
    </Modal>
  )
}
