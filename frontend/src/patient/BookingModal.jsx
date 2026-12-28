import { useState } from 'react'
import { api } from '../services/api'
import SlotPicker from '../components/SlotPicker'
import { useAction } from '../context/ToastContext'
import { Field, Modal } from '../components/ui'
import { isoDate, money } from '../utils/format'

export default function BookingModal({ doctor, treatment, doctors, treatments, onClose, onBooked }) {
  const run = useAction()
  const departmentId = doctor?.departmentId ?? treatment.departmentId
  const eligible = doctors.filter((d) => d.departmentId === departmentId)

  const [doctorId, setDoctorId] = useState(doctor?.id ?? eligible[0]?.id ?? '')
  const [treatmentId, setTreatmentId] = useState(treatment?.id ?? '')
  const [slot, setSlot] = useState({ date: isoDate(1), time: '' })
  const [reason, setReason] = useState('')
  const [busy, setBusy] = useState(false)

  const selected = treatments.find((t) => t.id === Number(treatmentId))
  const price = selected?.price ?? eligible.find((d) => d.id === Number(doctorId))?.fee

  const submit = async (e) => {
    e.preventDefault()
    setBusy(true)
    const ok = await run(() => api.post('/patient/appointments', {
      doctorId: Number(doctorId),
      treatmentId: treatmentId ? Number(treatmentId) : null,
      ...slot,
      reason,
    }), 'Appointment booked')
    if (ok) onBooked()
    else setBusy(false)
  }

  return (
    <Modal title="Book appointment" onClose={onClose}>
      <form className="stack" onSubmit={submit}>
        <Field label="Doctor">
          <select value={doctorId} required
            onChange={(e) => { setDoctorId(e.target.value); setSlot({ ...slot, time: '' }) }}>
            {eligible.map((d) => <option key={d.id} value={d.id}>{d.name} — {d.specialization}</option>)}
          </select>
        </Field>
        <Field label="Visit type">
          <select value={treatmentId} onChange={(e) => setTreatmentId(e.target.value)}>
            <option value="">Consultation</option>
            {treatments.filter((t) => t.departmentId === departmentId)
              .map((t) => <option key={t.id} value={t.id}>{t.name}</option>)}
          </select>
        </Field>
        {doctorId && <SlotPicker doctorId={doctorId} {...slot} onChange={setSlot} />}
        <Field label="Reason for visit (optional)">
          <input value={reason} maxLength={250} onChange={(e) => setReason(e.target.value)} />
        </Field>
        <button className="btn primary block" disabled={!slot.time || busy}>
          Confirm booking · {money(price)}
        </button>
      </form>
    </Modal>
  )
}
