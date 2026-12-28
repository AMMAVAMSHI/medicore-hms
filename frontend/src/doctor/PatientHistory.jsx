import { useApi } from '../utils/useApi'
import PrescriptionCard from '../components/PrescriptionCard'
import { Badge, Loader, Modal } from '../components/ui'
import { fmtDate, fmtTime } from '../utils/format'

export default function PatientHistory({ patient, onClose }) {
  const visits = useApi(`/doctor/patients/${patient.patientId}/history`)
  const prescriptions = useApi(`/doctor/patients/${patient.patientId}/prescriptions`)
  return (
    <Modal title={`History · ${patient.patientName}`} onClose={onClose} wide>
      <h3>Visits</h3>
      <Loader query={visits} empty="No visits.">
        {(list) => (
          <ul className="list">
            {list.map((a) => (
              <li key={a.id}>
                <div><strong>{fmtDate(a.date)} · {fmtTime(a.time)}</strong><span>{a.doctorName} · {a.department} · {a.reason || a.treatment}</span></div>
                <Badge value={a.status} />
              </li>
            ))}
          </ul>
        )}
      </Loader>
      <h3>Prescriptions</h3>
      <Loader query={prescriptions} empty="No prescriptions on record.">
        {(list) => list.map((rx) => <PrescriptionCard key={rx.id} rx={rx} />)}
      </Loader>
    </Modal>
  )
}
