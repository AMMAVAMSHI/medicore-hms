import { useState } from 'react'
import { api } from '../services/api'
import { useAction } from '../context/ToastContext'
import { Badge, Table } from '../components/ui'
import { fmtDate, fmtTime, isoDate } from '../utils/format'
import PatientHistory from './PatientHistory'
import PrescriptionForm from './PrescriptionForm'

export default function AppointmentTable({ list, onChange }) {
  const run = useAction()
  const [history, setHistory] = useState(null)
  const [writing, setWriting] = useState(null)

  const noShow = async (a) => {
    await run(() => api.post(`/doctor/appointments/${a.id}/no-show`), 'Marked as no-show')
    onChange()
  }

  return (
    <>
      <Table columns={['When', 'Patient', 'Visit', 'Status', '']}>
        {list.map((a) => {
          const canPrescribe = a.date <= isoDate() && ['BOOKED', 'COMPLETED'].includes(a.status)
          return (
            <tr key={a.id}>
              <td><strong>{fmtTime(a.time)}</strong><span>{fmtDate(a.date)}</span></td>
              <td><strong>{a.patientName}</strong></td>
              <td>{a.treatment}<span>{a.reason}</span></td>
              <td><Badge value={a.status} /></td>
              <td className="row-actions">
                <button type="button" className="btn sm" onClick={() => setHistory(a)}>History</button>
                {canPrescribe && (
                  <button type="button" className="btn primary sm" onClick={() => setWriting(a)}>
                    {a.hasPrescription ? 'Edit Rx' : 'Prescribe'}
                  </button>
                )}
                {a.status === 'BOOKED' && a.date <= isoDate() && (
                  <button type="button" className="btn danger sm" onClick={() => noShow(a)}>No-show</button>
                )}
              </td>
            </tr>
          )
        })}
      </Table>
      {history && <PatientHistory patient={history} onClose={() => setHistory(null)} />}
      {writing && <PrescriptionForm appointment={writing} onClose={() => setWriting(null)} onSaved={onChange} />}
    </>
  )
}
