import { useState } from 'react'
import { Plus, Trash2 } from 'lucide-react'
import { api } from '../services/api'
import { useApi } from '../utils/useApi'
import { useAction } from '../context/ToastContext'
import { Field, Loader, Modal } from '../components/ui'

const BLANK = { name: '', dosage: '', frequency: '', duration: '', instructions: '' }
const COLUMNS = [['name', 'Medicine'], ['dosage', 'Dosage'], ['frequency', 'Frequency'], ['duration', 'Duration'], ['instructions', 'Instructions']]

export default function PrescriptionForm({ appointment, onClose, onSaved }) {
  // Load any existing prescription first so editing never starts from a blank form.
  const existing = useApi(`/doctor/patients/${appointment.patientId}/prescriptions`)
  return (
    <Modal title={`Prescription · ${appointment.patientName}`} onClose={onClose} wide>
      <Loader query={existing}>
        {(list) => (
          <Editor appointment={appointment} initial={list.find((p) => p.appointmentId === appointment.id)}
            onClose={onClose} onSaved={onSaved} />
        )}
      </Loader>
    </Modal>
  )
}

function Editor({ appointment, initial, onClose, onSaved }) {
  const run = useAction()
  const [diagnosis, setDiagnosis] = useState(initial?.diagnosis ?? '')
  const [notes, setNotes] = useState(initial?.notes ?? '')
  const [followUpDate, setFollowUp] = useState(initial?.followUpDate ?? '')
  const [medicines, setMedicines] = useState(initial?.medicines ?? [BLANK])

  const edit = (index, key, value) =>
    setMedicines(medicines.map((m, i) => (i === index ? { ...m, [key]: value } : m)))

  const submit = async (e) => {
    e.preventDefault()
    const body = { diagnosis, notes, followUpDate: followUpDate || null, medicines }
    if (await run(() => api.post(`/doctor/appointments/${appointment.id}/prescription`, body), 'Prescription saved')) {
      onSaved()
      onClose()
    }
  }

  return (
    <form className="stack" onSubmit={submit}>
      <Field label="Diagnosis">
        <input required maxLength={500} value={diagnosis} onChange={(e) => setDiagnosis(e.target.value)} />
      </Field>
      {medicines.map((m, i) => (
        <div className="med-row" key={i}>
          {COLUMNS.map(([key, label]) => (
            <input key={key} aria-label={label} placeholder={label} required={key !== 'instructions'}
              value={m[key] ?? ''} onChange={(e) => edit(i, key, e.target.value)} />
          ))}
          <button type="button" className="icon-btn" aria-label="Remove medicine" disabled={medicines.length === 1}
            onClick={() => setMedicines(medicines.filter((_, j) => j !== i))}><Trash2 size={16} /></button>
        </div>
      ))}
      <button type="button" className="btn sm start" onClick={() => setMedicines([...medicines, BLANK])}>
        <Plus size={14} /> Add medicine
      </button>
      <Field label="Advice and notes">
        <textarea rows={3} maxLength={2000} value={notes} onChange={(e) => setNotes(e.target.value)} />
      </Field>
      <Field label="Follow-up date (optional)">
        <input type="date" value={followUpDate} min={appointment.date} onChange={(e) => setFollowUp(e.target.value)} />
      </Field>
      <button className="btn primary block">Save and complete visit</button>
    </form>
  )
}
