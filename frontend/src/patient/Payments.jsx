import { useState } from 'react'
import { useApi } from '../utils/useApi'
import { Badge, Card, Loader, PageHeader, Table } from '../components/ui'
import { fmtDate, money } from '../utils/format'
import PayModal from './PayModal'

export default function Payments() {
  const query = useApi('/patient/payments')
  const [paying, setPaying] = useState(null)
  return (
    <>
      <PageHeader title="Payments" subtitle="Bills and receipts for your visits." />
      <Card>
        <Loader query={query} empty="No payments yet.">
          {(list) => (
            <Table columns={['Visit date', 'Doctor', 'Amount', 'Status', 'Reference', '']}>
              {list.map((p) => (
                <tr key={p.id}>
                  <td>{fmtDate(p.date)}</td>
                  <td>{p.doctorName}</td>
                  <td><strong>{money(p.amount)}</strong></td>
                  <td><Badge value={p.status} /></td>
                  <td>{p.reference ? <>{p.reference}<span>{p.method}</span></> : '—'}</td>
                  <td className="row-actions">
                    {p.status === 'PENDING' && <button type="button" className="btn primary sm" onClick={() => setPaying(p)}>Pay</button>}
                  </td>
                </tr>
              ))}
            </Table>
          )}
        </Loader>
      </Card>
      {paying && <PayModal paymentId={paying.id} amount={paying.amount} onClose={() => setPaying(null)} onPaid={query.reload} />}
    </>
  )
}
