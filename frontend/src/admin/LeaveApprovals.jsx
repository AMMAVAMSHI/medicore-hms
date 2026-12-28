import { useState } from 'react'
import { api } from '../services/api'
import { useApi } from '../utils/useApi'
import { useAction } from '../context/ToastContext'
import { Badge, Card, Empty, Loader, PageHeader, Table, Tabs } from '../components/ui'
import { fmtDate } from '../utils/format'

export default function LeaveApprovals() {
  const query = useApi('/admin/leaves')
  const run = useAction()
  const [tab, setTab] = useState('Pending')

  const decide = async (leave, approve) => {
    const note = window.prompt(approve ? 'Note for the doctor (optional)' : 'Reason for rejection', '')
    if (note === null) return
    await run(() => api.post(`/admin/leaves/${leave.id}/decision`, { approve, note }),
      approve ? 'Leave approved' : 'Leave rejected')
    query.reload()
  }

  return (
    <>
      <PageHeader title="Leave approvals" subtitle="Annual allowance and department cover limits are enforced on approval.">
        <Tabs options={['Pending', 'All']} value={tab} onChange={setTab} />
      </PageHeader>
      <Card>
        <Loader query={query}>
          {(all) => {
            const list = tab === 'All' ? all : all.filter((l) => l.status === 'PENDING')
            if (!list.length) return <Empty text="No requests waiting." />
            return (
              <Table columns={['Doctor', 'Dates', 'Days', 'Reason', 'Booked patients', 'Status', '']}>
                {list.map((l) => (
                  <tr key={l.id}>
                    <td><strong>{l.doctorName}</strong><span>{l.department}</span></td>
                    <td><strong>{fmtDate(l.startDate)}</strong><span>to {fmtDate(l.endDate)}</span></td>
                    <td>{l.days}</td>
                    <td>{l.reason}</td>
                    <td>{l.affectedAppointments > 0 ? <span className="warn">{l.affectedAppointments} to move</span> : 'None'}</td>
                    <td><Badge value={l.status} /></td>
                    <td className="row-actions">
                      {l.status === 'PENDING' && (
                        <>
                          <button type="button" className="btn primary sm" onClick={() => decide(l, true)}>Approve</button>
                          <button type="button" className="btn danger sm" onClick={() => decide(l, false)}>Reject</button>
                        </>
                      )}
                    </td>
                  </tr>
                ))}
              </Table>
            )
          }}
        </Loader>
      </Card>
    </>
  )
}
