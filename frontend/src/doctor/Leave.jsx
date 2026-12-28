import { useState } from 'react'
import { api } from '../services/api'
import { useApi } from '../utils/useApi'
import { useAction } from '../context/ToastContext'
import { Badge, Card, Field, Loader, PageHeader, Stat, Table } from '../components/ui'
import { fmtDate, isoDate } from '../utils/format'

const BLANK = { startDate: '', endDate: '', reason: '' }

export default function Leave() {
  const leaves = useApi('/doctor/leaves')
  const balance = useApi('/doctor/leaves/balance')
  const run = useAction()
  const [form, setForm] = useState(BLANK)
  const refresh = () => { leaves.reload(); balance.reload() }

  const submit = async (e) => {
    e.preventDefault()
    if (await run(() => api.post('/doctor/leaves', form), 'Leave request sent')) {
      setForm(BLANK)
      refresh()
    }
  }

  const cancel = async (id) => {
    await run(() => api.post(`/doctor/leaves/${id}/cancel`), 'Request cancelled')
    refresh()
  }

  const b = balance.data
  return (
    <>
      <PageHeader title="Leave" subtitle={b && `Up to ${b.maxConsecutive} days per request.`} />
      {b && (
        <div className="stats">
          <Stat label={`Days left in ${b.year}`} value={`${b.remaining} / ${b.allowance}`} />
          <Stat label="Approved" value={b.approved} />
          <Stat label="Awaiting approval" value={b.pending} />
        </div>
      )}
      <Card title="Request leave">
        <form className="inline-form" onSubmit={submit}>
          <Field label="From">
            <input type="date" required min={isoDate()} value={form.startDate}
              onChange={(e) => setForm({ ...form, startDate: e.target.value })} />
          </Field>
          <Field label="To">
            <input type="date" required min={form.startDate || isoDate()} value={form.endDate}
              onChange={(e) => setForm({ ...form, endDate: e.target.value })} />
          </Field>
          <Field label="Reason">
            <input required maxLength={250} value={form.reason}
              onChange={(e) => setForm({ ...form, reason: e.target.value })} />
          </Field>
          <button className="btn primary">Submit</button>
        </form>
      </Card>
      <Card title="My requests">
        <Loader query={leaves} empty="No leave requests yet.">
          {(list) => (
            <Table columns={['Dates', 'Days', 'Reason', 'Status', '']}>
              {list.map((l) => (
                <tr key={l.id}>
                  <td><strong>{fmtDate(l.startDate)}</strong><span>to {fmtDate(l.endDate)}</span></td>
                  <td>{l.days}</td>
                  <td>{l.reason}{l.adminNote && <span>Admin: {l.adminNote}</span>}</td>
                  <td><Badge value={l.status} /></td>
                  <td className="row-actions">
                    {l.status === 'PENDING' && <button type="button" className="btn danger sm" onClick={() => cancel(l.id)}>Cancel</button>}
                  </td>
                </tr>
              ))}
            </Table>
          )}
        </Loader>
      </Card>
    </>
  )
}
