import { useState } from 'react'
import { api } from '../services/api'
import { useApi } from '../utils/useApi'
import { useAction } from '../context/ToastContext'
import { Badge, Card, Empty, Loader, PageHeader, Table, Tabs } from '../components/ui'
import { fmtDate, fmtTime, isUpcoming, money } from '../utils/format'
import PayModal from './PayModal'

export default function Appointments() {
  const query = useApi('/patient/appointments')
  const run = useAction()
  const [tab, setTab] = useState('Upcoming')
  const [paying, setPaying] = useState(null)

  const cancel = async (a) => {
    if (!window.confirm(`Cancel your appointment with ${a.doctorName} on ${fmtDate(a.date)}?`)) return
    await run(() => api.post(`/patient/appointments/${a.id}/cancel`), 'Appointment cancelled')
    query.reload()
  }

  return (
    <>
      <PageHeader title="Appointments">
        <Tabs options={['Upcoming', 'Past']} value={tab} onChange={setTab} />
      </PageHeader>
      <Card>
        <Loader query={query}>
          {(all) => {
            const list = all.filter((a) => isUpcoming(a) === (tab === 'Upcoming'))
            if (!list.length) return <Empty text={`No ${tab.toLowerCase()} appointments.`} />
            return (
              <Table columns={['When', 'Doctor', 'Visit', 'Status', 'Payment', '']}>
                {(tab === 'Upcoming' ? [...list].reverse() : list).map((a) => (
                  <tr key={a.id}>
                    <td><strong>{fmtDate(a.date)}</strong><span>{fmtTime(a.time)}</span></td>
                    <td><strong>{a.doctorName}</strong><span>{a.department}</span></td>
                    <td>{a.treatment}{a.note && <span>{a.note}</span>}
                      {a.needsReschedule && <span className="warn">Doctor unavailable. The hospital will reschedule.</span>}</td>
                    <td><Badge value={a.status} /></td>
                    <td>{money(a.fee)} <Badge value={a.paymentStatus} /></td>
                    <td className="row-actions">
                      {a.paymentStatus === 'PENDING' && <button type="button" className="btn primary sm" onClick={() => setPaying(a)}>Pay</button>}
                      {tab === 'Upcoming' && <button type="button" className="btn danger sm" onClick={() => cancel(a)}>Cancel</button>}
                    </td>
                  </tr>
                ))}
              </Table>
            )
          }}
        </Loader>
      </Card>
      {paying && <PayModal paymentId={paying.paymentId} amount={paying.fee} onClose={() => setPaying(null)} onPaid={query.reload} />}
    </>
  )
}
