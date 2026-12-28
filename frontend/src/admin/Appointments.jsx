import { useState } from 'react'
import { api } from '../services/api'
import { useApi } from '../utils/useApi'
import SlotPicker from '../components/SlotPicker'
import { useAction } from '../context/ToastContext'
import { Badge, Card, Empty, Field, Loader, Modal, PageHeader, Table, Tabs } from '../components/ui'
import { fmtDate, fmtTime, isUpcoming, isoDate } from '../utils/format'

const FILTERS = {
  Upcoming: isUpcoming,
  'Needs rescheduling': (a) => a.needsReschedule,
  All: () => true,
}

export default function Appointments() {
  const query = useApi('/admin/appointments')
  const run = useAction()
  const [tab, setTab] = useState('Upcoming')
  const [moving, setMoving] = useState(null)

  const cancel = async (a) => {
    const note = window.prompt(`Cancel ${a.patientName}'s appointment? Reason:`, '')
    if (note === null) return
    await run(() => api.post(`/admin/appointments/${a.id}/cancel`, { note }), 'Appointment cancelled')
    query.reload()
  }

  return (
    <>
      <PageHeader title="Appointments" subtitle="Move or cancel bookings across the hospital.">
        <Tabs options={Object.keys(FILTERS)} value={tab} onChange={setTab} />
      </PageHeader>
      <Card>
        <Loader query={query}>
          {(all) => {
            const list = all.filter(FILTERS[tab])
            if (!list.length) return <Empty text="Nothing here." />
            return (
              <Table columns={['When', 'Patient', 'Doctor', 'Status', '']}>
                {(tab === 'All' ? list : [...list].reverse()).map((a) => (
                  <tr key={a.id}>
                    <td><strong>{fmtDate(a.date)}</strong><span>{fmtTime(a.time)}</span></td>
                    <td><strong>{a.patientName}</strong><span>{a.reason}</span></td>
                    <td>{a.doctorName}<span>{a.department}</span></td>
                    <td><Badge value={a.status} />{a.needsReschedule && <span className="warn">Doctor unavailable</span>}</td>
                    <td className="row-actions">
                      {a.status === 'BOOKED' && (
                        <>
                          <button type="button" className="btn sm" onClick={() => setMoving(a)}>Reschedule</button>
                          <button type="button" className="btn danger sm" onClick={() => cancel(a)}>Cancel</button>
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
      {moving && <RescheduleModal appointment={moving} onClose={() => setMoving(null)} onSaved={query.reload} />}
    </>
  )
}

function RescheduleModal({ appointment, onClose, onSaved }) {
  const run = useAction()
  const [slot, setSlot] = useState({ date: appointment.date < isoDate() ? isoDate(1) : appointment.date, time: '' })
  const [note, setNote] = useState('')

  const submit = async (e) => {
    e.preventDefault()
    if (await run(() => api.post(`/admin/appointments/${appointment.id}/reschedule`, { ...slot, note }), 'Appointment rescheduled')) {
      onSaved()
      onClose()
    }
  }

  return (
    <Modal title={`Reschedule · ${appointment.patientName}`} onClose={onClose}>
      <form className="stack" onSubmit={submit}>
        <p className="muted">With {appointment.doctorName}, currently {fmtDate(appointment.date)} at {fmtTime(appointment.time)}.</p>
        <SlotPicker doctorId={appointment.doctorId} {...slot} onChange={setSlot} />
        <Field label="Note to patient (optional)">
          <input value={note} maxLength={250} onChange={(e) => setNote(e.target.value)} />
        </Field>
        <button className="btn primary block" disabled={!slot.time}>Move appointment</button>
      </form>
    </Modal>
  )
}
