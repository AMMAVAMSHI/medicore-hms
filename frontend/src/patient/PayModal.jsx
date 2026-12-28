import { useState } from 'react'
import { api } from '../services/api'
import { useAction } from '../context/ToastContext'
import { Modal } from '../components/ui'
import { money } from '../utils/format'

const METHODS = [['UPI', 'UPI'], ['CARD', 'Card'], ['CASH', 'Cash at desk']]

export default function PayModal({ paymentId, amount, onClose, onPaid }) {
  const run = useAction()
  const [method, setMethod] = useState('UPI')

  const pay = async () => {
    if (await run(() => api.post(`/patient/payments/${paymentId}/pay`, { method }), 'Payment recorded')) {
      onPaid()
      onClose()
    }
  }

  return (
    <Modal title={`Pay ${money(amount)}`} onClose={onClose}>
      <div className="stack">
        <p className="note">Demo gateway: no money moves and no card details are collected.</p>
        <div className="slots">
          {METHODS.map(([value, label]) => (
            <button type="button" key={value} className={value === method ? 'active' : ''}
              onClick={() => setMethod(value)}>{label}</button>
          ))}
        </div>
        <button type="button" className="btn primary block" onClick={pay}>Pay now</button>
      </div>
    </Modal>
  )
}
