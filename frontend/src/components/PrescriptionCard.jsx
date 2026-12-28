import { fmtDate } from '../utils/format'
import { Card, Table } from './ui'

export default function PrescriptionCard({ rx, action }) {
  return (
    <Card title={rx.diagnosis} action={action} className="rx">
      <p className="muted">{fmtDate(rx.date)} · {rx.doctorName} · {rx.department} · for {rx.patientName}</p>
      <Table columns={['Medicine', 'Dosage', 'Frequency', 'Duration', 'Instructions']}>
        {rx.medicines.map((m, i) => (
          <tr key={i}>
            <td><strong>{m.name}</strong></td><td>{m.dosage}</td><td>{m.frequency}</td>
            <td>{m.duration}</td><td>{m.instructions || '—'}</td>
          </tr>
        ))}
      </Table>
      {rx.notes && <p className="note">{rx.notes}</p>}
      {rx.followUpDate && <p className="muted">Follow up on {fmtDate(rx.followUpDate)}</p>}
    </Card>
  )
}
