import { Printer } from 'lucide-react'
import { useApi } from '../utils/useApi'
import PrescriptionCard from '../components/PrescriptionCard'
import { Loader, PageHeader } from '../components/ui'

export default function Prescriptions() {
  const query = useApi('/patient/prescriptions')
  return (
    <>
      <PageHeader title="Prescriptions" subtitle="Everything your doctors have prescribed.">
        <button type="button" className="btn" onClick={() => window.print()}><Printer size={16} /> Print</button>
      </PageHeader>
      <Loader query={query} empty="No prescriptions yet.">
        {(list) => list.map((rx) => <PrescriptionCard key={rx.id} rx={rx} />)}
      </Loader>
    </>
  )
}
